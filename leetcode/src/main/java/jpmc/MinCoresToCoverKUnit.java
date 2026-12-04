package jpmc;

import java.util.*;

public class MinCoresToCoverKUnit {

    public static int minCores(int[][] intervals, int k) {

        if (k <= 0) return 0;

        Arrays.sort(intervals,
            Comparator.comparingInt(a -> a[0]));

        int n = intervals.length;

        // Maximum possible union coverage.
        int[] maxCoverage = new int[n];

        for (int i = 0; i < n; i++) {
            maxCoverage[i] = intervals[i][1]
                           - intervals[i][0];
        }

        // Check whether one interval is sufficient.
        for (int value : maxCoverage) {
            if (value >= k) return 1;
        }

        // DP: dp[i][count]
        int[][] dp = new int[n][n + 1];

        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }

        int answer = Integer.MAX_VALUE;

        for (int i = 0; i < n; i++) {

            int start = intervals[i][0];
            int end = intervals[i][1];

            dp[i][1] = end - start;

            for (int j = 0; j < i; j++) {

                int prevEnd = intervals[j][1];

                if (prevEnd >= end) {
                    continue;
                }

                int gain = end - Math.max(start, prevEnd);

                for (int count = 2; count <= n; count++) {

                    if (dp[j][count - 1] == -1) {
                        continue;
                    }

                    dp[i][count] = Math.max(
                        dp[i][count],
                        dp[j][count - 1] + gain
                    );
                }
            }

            for (int count = 1; count <= n; count++) {
                if (dp[i][count] >= k) {
                    answer = Math.min(answer, count);
                }
            }
        }

        return answer == Integer.MAX_VALUE ? -1 : answer;
    }

    public static void main(String[] args) {

        int[][] intervals = {
            {1, 4},
            {2, 5},
            {3, 8},
            {6, 9}
        };

        System.out.println(minCores(intervals, 7));
    }
}