package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.jdbc.ValueCodec;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.state.SyncStateStore.Cursor;
import com.szkingdom.module.sync.support.SyncTimes;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 按（时间, 主键）游标分页读取的通用流程，增量行和删除日志都用它。
 *
 * <ul>
 *   <li>每次从“游标时间 − 回看秒数”开始读，补上事务晚提交、时间比游标早的数据（重复读到的行合并结果为“无变化”）</li>
 *   <li>回看部分最多读 lookbackMaxPages 页，超过直接跳到游标，数据量大时不会原地打转</li>
 *   <li>游标不超过数据源的数据库当前时间：对方时钟偏快写入的“未来时间”不会把游标推过头</li>
 *   <li>每处理完一页就保存游标，中途失败下次从断点继续</li>
 * </ul>
 */
final class CursorWalker {

    /** 一页数据。 */
    record Batch<T>(List<T> items, boolean more) {
    }

    /** 数据源：给出起点（afterPk 为空表示时间 >= afterTime），返回一页。 */
    interface Source<T> {
        Batch<T> next(String afterTime, String afterPk);
    }

    private CursorWalker() {
    }

    /**
     * @return 处理的条数
     */
    static <T> int walk(SyncStateStore state, String cursorKey, int lookbackSeconds, int lookbackMaxPages, int maxPages,
                        String sourceNow, Source<T> source, Function<T, String> timeOf, Function<T, String> pkOf,
                        Consumer<List<T>> handler) {
        Cursor saved = state.getCursor(cursorKey);
        String afterTime = saved == null ? null : SyncTimes.minusSeconds(saved.time(), lookbackSeconds);
        String afterPk = null;
        boolean inLookback = saved != null;
        int lookbackPages = 0;
        Cursor current = saved;
        int processed = 0;
        for (int page = 0; page < maxPages; page++) {
            Batch<T> batch = source.next(afterTime, afterPk);
            if (batch.items().isEmpty()) {
                break;
            }
            handler.accept(batch.items());
            processed += batch.items().size();
            T last = batch.items().get(batch.items().size() - 1);
            Cursor lastPos = new Cursor(timeOf.apply(last), pkOf.apply(last));
            afterTime = lastPos.time();
            afterPk = lastPos.pk();
            if (inLookback) {
                lookbackPages++;
                if (compare(lastPos, saved) >= 0) {
                    inLookback = false;
                } else if (lookbackPages >= lookbackMaxPages && batch.more()) {
                    afterTime = saved.time();
                    afterPk = saved.pk();
                    inLookback = false;
                }
            }
            if (!inLookback) {
                Cursor candidate = cap(lastPos, sourceNow);
                if (current == null || compare(candidate, current) > 0) {
                    current = candidate;
                    state.putCursor(cursorKey, current.time(), current.pk());
                }
            }
            if (!batch.more()) {
                break;
            }
        }
        return processed;
    }

    /** 游标不超过数据源当前时间。 */
    static Cursor cap(Cursor pos, String sourceNow) {
        if (sourceNow != null && SyncTimes.compare(pos.time(), sourceNow) > 0) {
            return new Cursor(sourceNow, null);
        }
        return pos;
    }

    /** 先比时间再比主键；主键为空表示“这一时刻之前”。 */
    static int compare(Cursor a, Cursor b) {
        int c = SyncTimes.compare(a.time(), b.time());
        if (c != 0) {
            return c;
        }
        return ValueCodec.comparePk(a.pk(), b.pk());
    }
}
