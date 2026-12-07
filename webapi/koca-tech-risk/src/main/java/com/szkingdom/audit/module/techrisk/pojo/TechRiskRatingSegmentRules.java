/*
 * <p>文件名称: TechRiskRatingSegmentRules.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import java.util.ArrayList;
import java.util.List;

/** 科技风险评级分段规则。 */
public final class TechRiskRatingSegmentRules {

    private TechRiskRatingSegmentRules() {
    }

    public static boolean hasOverlap(List<TechRiskRatingSegment> segments) {
        if (hasInvalidRange(segments)) {
            return true;
        }
        for (int leftIndex = 0; leftIndex < segments.size(); leftIndex++) {
            for (int rightIndex = leftIndex + 1; rightIndex < segments.size(); rightIndex++) {
                if (overlap(segments.get(leftIndex), segments.get(rightIndex))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean hasInvalidRange(List<TechRiskRatingSegment> segments) {
        if (segments == null || segments.isEmpty()) {
            return true;
        }
        for (TechRiskRatingSegment segment : segments) {
            if (segment == null) {
                return true;
            }
            if ((segment.getLowerScore() == null && segment.isLowerInclusive())
                || (segment.getUpperScore() == null && segment.isUpperInclusive())) {
                return true;
            }
            if (segment.getLowerScore() == null || segment.getUpperScore() == null) {
                continue;
            }
            int compared = segment.getLowerScore().compareTo(segment.getUpperScore());
            if (compared > 0 || (compared == 0
                && !(segment.isLowerInclusive() && segment.isUpperInclusive()))) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasGap(List<TechRiskRatingSegment> segments) {
        if (hasInvalidRange(segments)) {
            return true;
        }
        List<TechRiskRatingSegment> sorted = new ArrayList<>(segments);
        sorted.sort(TechRiskRatingSegmentRules::compareLowerBound);
        for (int index = 1; index < sorted.size(); index++) {
            TechRiskRatingSegment left = sorted.get(index - 1);
            TechRiskRatingSegment right = sorted.get(index);
            int compared = compareUpperToLower(left, right);
            if (compared < 0 || (compared == 0
                && !left.isUpperInclusive() && !right.isLowerInclusive())) {
                return true;
            }
        }
        return false;
    }

    public static String validationMessage(List<TechRiskRatingSegment> segments) {
        if (segments == null || segments.isEmpty()) {
            return "评级分段不能为空";
        }
        for (TechRiskRatingSegment segment : segments) {
            String gradeName = segment == null || segment.getGradeName() == null
                ? "未命名" : segment.getGradeName();
            if (segment == null) {
                return "分段 " + gradeName + "：分段不能为空";
            }
            // 空值是正式边界：lowerScore=null 为 -∞，upperScore=null 为 +∞。
            // 无穷不可被包含，避免出现数学上不存在的“包含无穷端点”。
            if (segment.getLowerScore() == null && segment.isLowerInclusive()) {
                return "分段 " + gradeName + "：负无穷边界必须选择不包含";
            }
            if (segment.getUpperScore() == null && segment.isUpperInclusive()) {
                return "分段 " + gradeName + "：正无穷边界必须选择不包含";
            }
            if (segment.getLowerScore() == null || segment.getUpperScore() == null) {
                continue;
            }
            int compared = segment.getLowerScore().compareTo(segment.getUpperScore());
            if (compared > 0) {
                return "分段 " + gradeName + "：得分下限不能大于得分上限";
            }
            if (compared == 0 && !(segment.isLowerInclusive()
                && segment.isUpperInclusive())) {
                return "分段 " + gradeName + "：相同上下限时必须同时包含边界";
            }
        }
        List<TechRiskRatingSegment> sorted = new ArrayList<>(segments);
        sorted.sort(TechRiskRatingSegmentRules::compareLowerBound);
        for (int index = 0; index < sorted.size(); index++) {
            TechRiskRatingSegment current = sorted.get(index);
            if (current.getLowerScore() == null && index != 0) {
                return "分段 " + current.getGradeName() + "：负无穷只能作为最低档的得分下限";
            }
            if (current.getUpperScore() == null && index != sorted.size() - 1) {
                return "分段 " + current.getGradeName() + "：正无穷只能作为最高档的得分上限";
            }
        }
        for (int index = 1; index < sorted.size(); index++) {
            TechRiskRatingSegment previous = sorted.get(index - 1);
            TechRiskRatingSegment current = sorted.get(index);
            int compared = compareUpperToLower(previous, current);
            if (compared > 0 || (compared == 0 && previous.isUpperInclusive()
                && current.isLowerInclusive())) {
                return "分段 " + previous.getGradeName() + " 与 " + current.getGradeName()
                    + " 的得分区间重叠，请调整边界包含方式";
            }
            if (compared < 0 || (compared == 0 && !previous.isUpperInclusive()
                && !current.isLowerInclusive())) {
                return "分段 " + previous.getGradeName() + " 与 " + current.getGradeName()
                    + " 的得分区间不连续，请调整上下限";
            }
        }
        return null;
    }

    private static boolean overlap(TechRiskRatingSegment first, TechRiskRatingSegment second) {
        TechRiskRatingSegment left = compareLowerBound(first, second) <= 0
            ? first : second;
        TechRiskRatingSegment right = left == first ? second : first;
        int compared = compareUpperToLower(left, right);
        return compared > 0 || (compared == 0 && left.isUpperInclusive() && right.isLowerInclusive());
    }

    /** 将空下限视为 -∞，保证含无穷边界的区间同样参与排序和校验。 */
    private static int compareLowerBound(TechRiskRatingSegment left, TechRiskRatingSegment right) {
        if (left.getLowerScore() == null) {
            return right.getLowerScore() == null ? 0 : -1;
        }
        return right.getLowerScore() == null ? 1
            : left.getLowerScore().compareTo(right.getLowerScore());
    }

    /** 比较上一个区间的上限（空为 +∞）与下一个区间的下限（空为 -∞）。 */
    private static int compareUpperToLower(TechRiskRatingSegment left,
        TechRiskRatingSegment right) {
        if (left.getUpperScore() == null) {
            return 1;
        }
        return right.getLowerScore() == null ? 1
            : left.getUpperScore().compareTo(right.getLowerScore());
    }

}
