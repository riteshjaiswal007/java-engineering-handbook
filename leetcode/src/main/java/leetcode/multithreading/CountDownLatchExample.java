package leetcode.multithreading;

import java.util.concurrent.CountDownLatch;

public class CountDownLatchExample {

    public static void main(String[] args)
            throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(3);

        for (int i = 1; i <= 3; i++) {
            int serviceId = i;

            new Thread(() -> {
                System.out.println(
                    "Service " + serviceId + " started");

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                System.out.println(
                    "Service " + serviceId + " completed");

                latch.countDown();

            }).start();
        }

        System.out.println("Main thread waiting...");

        latch.await();

        System.out.println("All services initialized!");
    }
}