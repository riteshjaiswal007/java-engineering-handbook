package leetcode.multithreading;

import java.util.concurrent.CyclicBarrier;

public class CyclicBarrierExample {

    public static void main(String[] args) {

        CyclicBarrier barrier = new CyclicBarrier(3,
            () -> System.out.println("All players completed round 1"));

        for (int i = 1; i <= 3; i++) {
            int playerId = i;

            new Thread(() -> {
                try {
                    System.out.println(
                        "Player " + playerId + " started round 1");

                    Thread.sleep(playerId * 1000);

                    System.out.println(
                        "Player " + playerId + " reached barrier");

                    barrier.await();

                    System.out.println(
                        "Player " + playerId + " started round 2");

                    // Round 2 work

                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
}