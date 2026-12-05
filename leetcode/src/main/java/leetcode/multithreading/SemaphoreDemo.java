package leetcode.multithreading;

import java.util.concurrent.Semaphore;

public class SemaphoreDemo {

    public static void main(String[] args) {

        // Allow maximum 3 threads
        Semaphore semaphore = new Semaphore(3);

        for (int i = 1; i <= 5; i++) {

            int id = i;

            new Thread(() -> {
                boolean acquired = false;

                try {
                    semaphore.acquire();
                    acquired = true;

                    System.out.println(
                        "Thread " + id + " accessing resource");

                    Thread.sleep(2000);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                } finally {
                    if (acquired) {
                        semaphore.release();
                    }
                }
            }).start();
        }
    }
}