package com.szkingdom.audit.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        int[] nums = {1, 2, 4, 3, 9, 11, 12, 13, 14, 10};
        List<Integer> result = longestIncreasingSubsequence(nums);
        System.out.println(result); // 输出: [1, 4, 5, 12, 13, 14, 15]
    }

    public static List<Integer> longestIncreasingSubsequence(int[] nums) {
        if (nums == null || nums.length == 0) {
            return new ArrayList<>();
        }

        int n = nums.length;
        int[] dp = new int[n];      // 存储以每个位置结尾的最长递增子序列长度
        int[] prev = new int[n];    // 记录前驱索引用于回溯路径
        Arrays.fill(dp, 1);         // 初始每个位置自身长度为1
        Arrays.fill(prev, -1);      // 初始无前驱
        int maxLength = 1;          // 记录全局最大长度
        int endIndex = 0;           // 记录最长子序列的末尾索引

        // 动态规划填表
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                // 严格递增条件：nums[j] < nums[i]，且能延长子序列
                if (nums[j] < nums[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1;
                    prev[i] = j; // 记录前驱位置
                    // 更新全局最大值
                    if (dp[i] > maxLength) {
                        maxLength = dp[i];
                        endIndex = i;
                    }
                }
            }
        }

        // 回溯构造最长递增子序列
        List<Integer> lis = new ArrayList<>();
        int current = endIndex;
        while (current != -1) {
            lis.add(0, nums[current]); // 逆序插入，保证正序
            current = prev[current];
        }

        return lis;
    }
}
