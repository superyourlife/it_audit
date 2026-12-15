package com.szkingdom.module.sync.remote;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.support.SyncAlert;
import com.szkingdom.module.sync.support.SyncJson;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 证联网调用互联网同步接口的客户端（经 nginx）。用 JDK 自带的 HttpClient，不走服务发现和网关，
 * 不受业务 RestTemplate、Feign 配置影响。
 */
public class InternetSyncClient {

    /** 传输层：把签好名的请求送到互联网，返回状态码和响应体。默认走 HTTPS，测试时可换成进程内调用。 */
    public interface Transport {
        Response post(String action, String[] signature, byte[] body) throws Exception;

        record Response(int status, byte[] body) {
        }
    }

    private final SyncProperties props;
    private final SyncSigner signer;
    private final Transport transport;
    private final AtomicInteger consecutiveFailures = new AtomicInteger();

    public InternetSyncClient(SyncProperties props, SyncSigner signer) {
        this(props, signer, httpTransport(props));
    }

    public InternetSyncClient(SyncProperties props, SyncSigner signer, Transport transport) {
        this.props = props;
        this.signer = signer;
        this.transport = transport;
    }

    public <T> T call(String action, Object request, Class<T> responseType) {
        byte[] body = SyncJson.write(request);
        String[] sig = signer.sign(action, body);
        try {
            Transport.Response resp = transport.post(action, sig, body);
            if (resp.status() != 200) {
                String text = new String(resp.body(), StandardCharsets.UTF_8);
                throw new SyncRemoteException("互联网接口 " + action + " 返回 " + resp.status() + "：" + abbreviate(text));
            }
            T result = SyncJson.read(resp.body(), responseType);
            consecutiveFailures.set(0);
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SyncRemoteException("调用互联网接口 " + action + " 被中断", e);
        } catch (SyncRemoteException e) {
            onFailure(action, e.getMessage());
            throw e;
        } catch (Exception e) {
            onFailure(action, e.toString());
            throw new SyncRemoteException("调用互联网接口 " + action + " 失败：" + e, e);
        }
    }

    private void onFailure(String action, String message) {
        int n = consecutiveFailures.incrementAndGet();
        if (n >= props.getAlert().getHttpFailureThreshold()) {
            SyncAlert.raise("HTTP", "调用互联网同步接口连续失败 {} 次，最近一次 {}：{}", n, action, message);
        }
    }

    private static String abbreviate(String text) {
        return text.length() > 500 ? text.substring(0, 500) + "..." : text;
    }

    /** 经 nginx 的 HTTPS 传输。 */
    static Transport httpTransport(SyncProperties props) {
        String url = props.getRemoteBaseUrl() == null ? "" : props.getRemoteBaseUrl().trim();
        if (url.isEmpty()) {
            throw new IllegalStateException("sync.remote-base-url 未配置（证联网访问互联网同步接口的地址）");
        }
        String baseUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        HttpClient.Builder builder = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(props.getHttp().getConnectTimeoutMs()))
            .version(HttpClient.Version.HTTP_1_1);
        SSLContext ssl = sslContext(props.getHttp());
        if (ssl != null) {
            builder.sslContext(ssl);
        }
        HttpClient http = builder.build();
        Duration readTimeout = Duration.ofMillis(props.getHttp().getReadTimeoutMs());
        return (action, sig, body) -> {
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/" + action))
                .timeout(readTimeout)
                .header("Content-Type", "application/json;charset=UTF-8")
                .header(SyncSigner.HEADER_TIMESTAMP, sig[0])
                .header(SyncSigner.HEADER_NONCE, sig[1])
                .header(SyncSigner.HEADER_SIGNATURE, sig[2])
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();
            HttpResponse<byte[]> resp = http.send(req, HttpResponse.BodyHandlers.ofByteArray());
            return new Transport.Response(resp.statusCode(), resp.body());
        };
    }

    private static SSLContext sslContext(SyncProperties.Http http) {
        String path = http.getTrustStore();
        if (path == null || path.isBlank()) {
            return null;
        }
        try (InputStream in = Files.newInputStream(Path.of(path.trim()))) {
            KeyStore ks = KeyStore.getInstance(http.getTrustStoreType());
            String pwd = http.getTrustStorePassword();
            ks.load(in, pwd == null || pwd.isEmpty() ? null : pwd.toCharArray());
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ks);
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, tmf.getTrustManagers(), null);
            return ctx;
        } catch (Exception e) {
            throw new IllegalStateException("加载 sync.http.trust-store 失败：" + e.getMessage(), e);
        }
    }
}
