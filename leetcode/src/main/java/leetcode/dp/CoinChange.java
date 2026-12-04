package leetcode.dp;

public class CoinChange {
  /*You are given an integer array coins representing coins of different
  denominations and   an integer amount representing a total amount of money.

  Return the fewest number of coins that you need to make up that amount.
  If that amount of money cannot be made up by any combination of the coins,
          return -1.*/
  int coinChange(int[] coins, int amount) {

    // Check edge case
    if (amount < 1) return 0;

    // Create DP array
    int[] minCoinsDP = new int[amount + 1];

    for (int i = 1; i <= amount; i++) {

      minCoinsDP[i] = Integer.MAX_VALUE;

      // Try each coin
      for (int coin : coins) {
        if (coin <= i && minCoinsDP[i - coin] != Integer.MAX_VALUE)
          minCoinsDP[i] = Math.min(minCoinsDP[i], 1 + minCoinsDP[i - coin]);
      }
    }

    return minCoinsDP[amount] == Integer.MAX_VALUE ? -1 : minCoinsDP[amount];
  }

}