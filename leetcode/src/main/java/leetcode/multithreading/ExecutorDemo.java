package leetcode.multithreading;

import java.util.concurrent.*;

public class ExecutorDemo {

    public static void main(String[] args) throws Exception {

        System.out.println("\n===== 1. FIXED THREAD POOL =====");
        fixedThreadPoolDemo();

        System.out.println("\n===== 2. CACHED THREAD POOL =====");
        cachedThreadPoolDemo();

        System.out.println("\n===== 3. SINGLE THREAD EXECUTOR =====");
        singleThreadExecutorDemo();

        System.out.println("\n===== 4. SCHEDULED THREAD POOL =====");
        scheduledThreadPoolDemo();

        System.out.println("\n===== 5. WORK STEALING POOL =====");
        workStealingPoolDemo();

        System.out.println("\n===== 6. CUSTOM THREAD POOL =====");
        customThreadPoolDemo();

        // Requires Java 21+
        System.out.println("\n===== 7. VIRTUAL THREAD EXECUTOR =====");
        virtualThreadDemo();
    }

    // 1. FixedThreadPool
    private static void fixedThreadPoolDemo() throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        try {
            for (int i = 1; i <= 5; i++) {
                int taskId = i;

                executor.submit(() -> executeTask(taskId));
            }
        } finally {
            shutdown(executor);
        }
    }

    // 2. CachedThreadPool
    private static void cachedThreadPoolDemo() throws Exception {

        ExecutorService executor =
                Executors.newCachedThreadPool();

        try {
            for (int i = 1; i <= 5; i++) {
                int taskId = i;

                executor.submit(() -> executeTask(taskId));
            }
        } finally {
            shutdown(executor);
        }
    }

    // 3. SingleThreadExecutor
    private static void singleThreadExecutorDemo() throws Exception {

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {
            for (int i = 1; i <= 5; i++) {
                int taskId = i;

                executor.submit(() -> executeTask(taskId));
            }
        } finally {
            shutdown(executor);
        }
    }

    // 4. ScheduledThreadPool
    private static void scheduledThreadPoolDemo() throws Exception {

        ScheduledExecutorService executor =
                Executors.newScheduledThreadPool(2);

        try {
            // Execute after 2 seconds
            ScheduledFuture<?> future = executor.schedule(
                    () -> System.out.println(
                            "Delayed task executed by: "
                                    + Thread.currentThread().getName()),
                    2,
                    TimeUnit.SECONDS
            );

            future.get();

            // Execute periodically
            ScheduledFuture<?> periodic = executor.scheduleAtFixedRate(
                    () -> System.out.println(
                            "Periodic task: "
                                    + Thread.currentThread().getName()),
                    0,
                    1,
                    TimeUnit.SECONDS
            );

            try {
                Thread.sleep(3500);
            } finally {
                periodic.cancel(false);
            }

        } finally {
            shutdown(executor);
        }
    }

    // 5. WorkStealingPool
    private static void workStealingPoolDemo() throws Exception {

        ExecutorService executor =
                Executors.newWorkStealingPool(4);

        try {
            for (int i = 1; i <= 8; i++) {
                int taskId = i;

                executor.submit(() -> executeTask(taskId));
            }
        } finally {
            shutdown(executor);
        }
    }

    // 6. Custom ThreadPoolExecutor
    private static void customThreadPoolDemo() throws Exception {

        ThreadPoolExecutor executor =
                new ThreadPoolExecutor(
                        2,                         // Core pool size
                        3,                         // Maximum pool size
                        60,                        // Keep alive time
                        TimeUnit.SECONDS,
                        new ArrayBlockingQueue<>(2), // Queue capacity
                        new ThreadPoolExecutor.CallerRunsPolicy()
                );

        try {
            for (int i = 1; i <= 8; i++) {
                int taskId = i;

                executor.execute(() -> executeTask(taskId));
            }

            System.out.println("Pool size: " + executor.getPoolSize());
            System.out.println("Active threads: " + executor.getActiveCount());
            System.out.println("Queue size: " + executor.getQueue().size());

        } finally {
            shutdown(executor);
        }
    }

    // 7. Virtual Thread Executor (Java 21+)
    private static void virtualThreadDemo() throws Exception {

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            for (int i = 1; i <= 5; i++) {
                int taskId = i;

                executor.submit(() -> executeTask(taskId));
            }
        }
    }

    // Common task
    private static void executeTask(int taskId) {

        System.out.println(
                "Task " + taskId
                        + " | Thread: "
                        + Thread.currentThread()
        );

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Graceful shutdown
    private static void shutdown(ExecutorService executor)
            throws InterruptedException {

        executor.shutdown();

        if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    }
}
