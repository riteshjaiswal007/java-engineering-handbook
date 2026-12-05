package leetcode.multithreading;

import java.util.concurrent.locks.ReentrantLock;

public class TryLockDemo {

    private static final ReentrantLock lock =
            new ReentrantLock();


    //fairness lock
    //ReentrantLock lock = new ReentrantLock(true);

    public static void main(String[] args) {

        Thread t1 = new Thread(() -> {

            lock.lock();

            try {
                System.out.println("Thread-1 acquired lock");

                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

            } finally {
                lock.unlock();
            }

        });

        Thread t2 = new Thread(() -> {

            try {

                // Try to acquire without waiting.
                if (lock.tryLock()) {

                    try {
                        System.out.println(
                            "Thread-2 acquired lock"
                        );
                    } finally {
                        lock.unlock();
                    }

                } else {

                    System.out.println(
                        "Thread-2 could not acquire lock"
                    );
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        t1.start();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        t2.start();
    }
}
