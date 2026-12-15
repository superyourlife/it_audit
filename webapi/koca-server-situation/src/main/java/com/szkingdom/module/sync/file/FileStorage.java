package com.szkingdom.module.sync.file;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.meta.SyncTable;
import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.util.encoders.Hex;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 附件的本地读写，两边共用。附件信息在 koca_file_info，一个文件按 file_code 唯一。
 *
 * <p>文件位置按信息行推断：storage_path 目录下的 storage_name（PATH_NAME），或 storage_path 本身就是文件（PATH）。
 * 接收方按同样的布局落盘；两边存储根目录不同时用 sync.file.path-mappings 做前缀替换。
 * 写入位置必须在 koca_file_storage_config_info 配置的根目录或 sync.file.allowed-roots 之下，防止写到任意路径。</p>
 */
public class FileStorage {

    public static final String LAYOUT_PATH_NAME = "PATH_NAME";
    public static final String LAYOUT_PATH = "PATH";

    /** koca_file_info 不在同步清单里，这里按主键 file_code 读写。 */
    public static final SyncTable FILE_INFO = SyncTable.mirror("KOCA_FILE_INFO", "FILE_CODE").build();
    private static final String COL_PATH = "STORAGE_PATH";
    private static final String COL_NAME = "STORAGE_NAME";
    private static final String PART_SUFFIX = ".sync-part";

    /** 本地文件位置。 */
    public record Located(Path path, String layout) {
    }

    private final RowStore store;
    private final JdbcTemplate jdbc;
    private final SyncProperties.File cfg;

    public FileStorage(RowStore store, JdbcTemplate jdbc, SyncProperties.File cfg) {
        this.store = store;
        this.jdbc = jdbc;
        this.cfg = cfg;
    }

    public SyncProperties.File config() {
        return cfg;
    }

    public Map<String, String> info(String code) {
        String key = PkKey.of(List.of(code));
        return store.fetch(FILE_INFO, List.of(key)).get(key);
    }

    /** 本地有信息行的 file_code。 */
    public Set<String> knownCodes(Collection<String> codes) {
        List<String> keys = codes.stream().map(c -> PkKey.of(List.of(c))).toList();
        Set<String> found = new java.util.HashSet<>();
        for (String k : store.existing(FILE_INFO, keys)) {
            found.add(PkKey.parse(k).get(0));
        }
        return found;
    }

    /** 本地信息行和文件都在的 file_code 之外的（即缺的）。 */
    public List<String> missing(Collection<String> codes) {
        List<String> missing = new ArrayList<>();
        for (String code : codes) {
            Map<String, String> info = info(code);
            if (info == null || locate(info) == null) {
                missing.add(code);
            }
        }
        return missing;
    }

    /** 找本地文件，找不到返回 null。 */
    public Located locate(Map<String, String> info) {
        String sp = info.get(COL_PATH);
        String sn = info.get(COL_NAME);
        if (sp == null || sp.isBlank()) {
            return null;
        }
        if (sn != null && !sn.isBlank()) {
            Path p = Path.of(sp, sn);
            if (Files.isRegularFile(p)) {
                return new Located(p, LAYOUT_PATH_NAME);
            }
        }
        Path p = Path.of(sp);
        return Files.isRegularFile(p) ? new Located(p, LAYOUT_PATH) : null;
    }

    /** 对方的信息行换成本地的：storage_path 按映射替换前缀。 */
    public Map<String, String> localInfo(Map<String, String> remoteInfo) {
        Map<String, String> info = new LinkedHashMap<>(remoteInfo);
        String sp = info.get(COL_PATH);
        if (sp != null) {
            for (String mapping : cfg.getPathMappings()) {
                int eq = mapping.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String from = mapping.substring(0, eq).trim();
                String to = mapping.substring(eq + 1).trim();
                if (!from.isEmpty() && sp.startsWith(from)) {
                    info.put(COL_PATH, to + sp.substring(from.length()));
                    break;
                }
            }
        }
        return info;
    }

    /** 按本地信息行和布局算出落盘位置，并检查在允许的根目录下。 */
    public Path targetPath(Map<String, String> localInfo, String layout) {
        String sp = localInfo.get(COL_PATH);
        String sn = localInfo.get(COL_NAME);
        if (sp == null || sp.isBlank()) {
            throw new IllegalArgumentException("文件信息缺少 storage_path");
        }
        Path target = LAYOUT_PATH_NAME.equals(layout) ? Path.of(sp, sn) : Path.of(sp);
        target = target.toAbsolutePath().normalize();
        for (Path root : allowedRoots()) {
            if (target.startsWith(root)) {
                return target;
            }
        }
        throw new SecurityException("文件位置不在允许的存储根目录下：" + target);
    }

    private List<Path> allowedRoots() {
        List<Path> roots = new ArrayList<>();
        for (String r : jdbc.queryForList("SELECT STORAGE_ROOT_PATH FROM KOCA_FILE_STORAGE_CONFIG_INFO", String.class)) {
            if (r != null && !r.isBlank()) {
                roots.add(Path.of(r.trim()).toAbsolutePath().normalize());
            }
        }
        for (String r : cfg.getAllowedRoots()) {
            if (r != null && !r.isBlank()) {
                roots.add(Path.of(r.trim()).toAbsolutePath().normalize());
            }
        }
        return roots;
    }

    /** 读一段，返回实际读到的字节。 */
    public byte[] read(Path path, long offset, int length) {
        try (FileChannel ch = FileChannel.open(path, StandardOpenOption.READ)) {
            long size = ch.size();
            if (offset >= size) {
                return new byte[0];
            }
            int n = (int) Math.min(length, size - offset);
            ByteBuffer buf = ByteBuffer.allocate(n);
            while (buf.hasRemaining()) {
                if (ch.read(buf, offset + buf.position()) < 0) {
                    break;
                }
            }
            byte[] out = new byte[buf.position()];
            buf.flip();
            buf.get(out);
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException("读取文件失败：" + path, e);
        }
    }

    /** 写一个分片到临时文件；offset 为 0 时新建，否则必须接在已写内容后面。 */
    public void writePart(Path target, long offset, byte[] data) {
        Path part = partPath(target);
        try {
            Files.createDirectories(target.getParent());
            if (offset == 0) {
                Files.write(part, data, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
                return;
            }
            long size = Files.exists(part) ? Files.size(part) : -1;
            if (size != offset) {
                throw new IllegalStateException("分片位置不连续：已写 " + size + "，本次 " + offset);
            }
            Files.write(part, data, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("写入临时文件失败：" + part, e);
        }
    }

    /** 校验临时文件大小和 SM3，通过后换成正式文件。 */
    public void commitPart(Path target, long size, String sm3) {
        Path part = partPath(target);
        try {
            if (!Files.exists(part) || Files.size(part) != size) {
                throw new IllegalStateException("文件大小不一致");
            }
            if (!sm3(part).equalsIgnoreCase(sm3)) {
                Files.deleteIfExists(part);
                throw new IllegalStateException("文件 SM3 校验失败");
            }
            try {
                Files.move(part, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("保存文件失败：" + target, e);
        }
    }

    /** 文件信息行不存在时插入。 */
    public void registerInfo(Map<String, String> localInfo) {
        String code = localInfo.get("FILE_CODE");
        if (info(code) == null) {
            store.insert(FILE_INFO, localInfo);
        }
    }

    public static String sm3(Path path) {
        SM3Digest d = new SM3Digest();
        byte[] buf = new byte[64 * 1024];
        try (InputStream in = Files.newInputStream(path)) {
            int n;
            while ((n = in.read(buf)) > 0) {
                d.update(buf, 0, n);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("计算文件 SM3 失败：" + path, e);
        }
        byte[] out = new byte[d.getDigestSize()];
        d.doFinal(out, 0);
        return Hex.toHexString(out);
    }

    public static long size(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Path partPath(Path target) {
        return target.resolveSibling(target.getFileName().toString() + PART_SUFFIX);
    }
}
