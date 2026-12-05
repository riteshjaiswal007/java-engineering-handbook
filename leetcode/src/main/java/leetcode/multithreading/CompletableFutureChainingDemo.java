package leetcode.multithreading;

import java.util.concurrent.*;
import java.util.List;

public class CompletableFutureChainingDemo {

    // Custom thread pool: avoids using the common ForkJoinPool
    // for our application-specific blocking tasks.
    private static final ExecutorService executor =
            Executors.newFixedThreadPool(5);

    // -------------------- MODEL CLASSES --------------------

    static class Order {
        private final int orderId;
        private final int customerId;
        private final double amount;

        Order(int orderId, int customerId, double amount) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.amount = amount;
        }

        public int getOrderId() {
            return orderId;
        }

        public int getCustomerId() {
            return customerId;
        }

        public double getAmount() {
            return amount;
        }

        @Override
        public String toString() {
            return "Order{id=" + orderId +
                    ", customerId=" + customerId +
                    ", amount=" + amount + "}";
        }
    }

    static class Customer {
        private final int customerId;
        private final String name;

        Customer(int customerId, String name) {
            this.customerId = customerId;
            this.name = name;
        }

        @Override
        public String toString() {
            return "Customer{id=" + customerId +
                    ", name='" + name + "'}";
        }
    }

    static class Inventory {
        private final int orderId;
        private final boolean available;

        Inventory(int orderId, boolean available) {
            this.orderId = orderId;
            this.available = available;
        }

        @Override
        public String toString() {
            return "Inventory{orderId=" + orderId +
                    ", available=" + available + "}";
        }
    }

    static class Payment {
        private final int orderId;
        private final String status;

        Payment(int orderId, String status) {
            this.orderId = orderId;
            this.status = status;
        }

        @Override
        public String toString() {
            return "Payment{orderId=" + orderId +
                    ", status='" + status + "'}";
        }
    }

    // -------------------- SIMULATED SERVICES --------------------

    static Order getOrder(int orderId) {
        sleep(1000);
        System.out.println("Fetching order...");
        return new Order(orderId, 101, 5000);
    }

    static Customer getCustomer(int customerId) {
        sleep(1000);
        System.out.println("Fetching customer...");
        return new Customer(customerId, "Rahul");
    }

    static Inventory checkInventory(int orderId) {
        sleep(1000);
        System.out.println("Checking inventory...");
        return new Inventory(orderId, true);
    }

    static Payment processPayment(int orderId) {
        sleep(1000);
        System.out.println("Processing payment...");
        return new Payment(orderId, "SUCCESS");
    }

    static String generateInvoice(Order order) {
        sleep(500);
        return "Invoice generated for order " + order.getOrderId();
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    // -------------------- 1. THEN APPLY --------------------

    static void thenApplyDemo() {

        System.out.println("\n--- thenApply Demo ---");

        CompletableFuture<String> future =
                CompletableFuture
                        .supplyAsync(() -> "Order Created", executor)

                        // Receives the previous result and transforms it.
                        .thenApply(result -> result.toUpperCase())

                        // Transforms the String into another String.
                        .thenApply(result -> result + " SUCCESS");

        System.out.println("Result: " + future.join());
    }

    // -------------------- 2. THEN ACCEPT --------------------

    static void thenAcceptDemo() {

        System.out.println("\n--- thenAccept Demo ---");

        CompletableFuture<Void> future =
                CompletableFuture
                        .supplyAsync(() -> "Order Created", executor)

                        // Consumes the previous result.
                        // Does not return a new business result.
                        .thenAccept(result ->
                                System.out.println("Received: " + result));

        future.join();
    }

    // -------------------- 3. THEN RUN --------------------

    static void thenRunDemo() {

        System.out.println("\n--- thenRun Demo ---");

        CompletableFuture<Void> future =
                CompletableFuture
                        .supplyAsync(() -> {
                            System.out.println("Creating order...");
                            return "ORDER-101";
                        }, executor)

                        // Does not receive the previous result.
                        // Executes only after successful completion.
                        .thenRun(() ->
                                System.out.println("Order processing completed"));

        future.join();
    }

    // -------------------- 4. THEN COMPOSE --------------------

    static void thenComposeDemo() {

        System.out.println("\n--- thenCompose Demo ---");

        CompletableFuture<String> future =
                CompletableFuture

                        // Step 1: Fetch order asynchronously.
                        .supplyAsync(() -> getOrder(101), executor)

                        // Step 2: Fetch customer using the order's customer ID.
                        // This is dependent on the previous result.
                        .thenCompose(order ->
                                CompletableFuture.supplyAsync(
                                        () -> getCustomer(order.customerId),
                                        executor
                                )
                        )

                        // Step 3: Transform the customer result.
                        .thenApply(customer ->
                                "Customer details: " + customer);

        System.out.println(future.join());
    }

    // -------------------- 5. THEN COMBINE --------------------

    static void thenCombineDemo() {

        System.out.println("\n--- thenCombine Demo ---");

        // These two operations are independent.
        CompletableFuture<Inventory> inventoryFuture =
                CompletableFuture.supplyAsync(
                        () -> checkInventory(101), executor);

        CompletableFuture<Payment> paymentFuture =
                CompletableFuture.supplyAsync(
                        () -> processPayment(101), executor);

        // Waits for both futures and combines their results.
        CompletableFuture<String> resultFuture =
                inventoryFuture.thenCombine(
                        paymentFuture,
                        (inventory, payment) ->
                                "Inventory: " + inventory +
                                "\nPayment: " + payment
                );

        System.out.println(resultFuture.join());
    }

    // -------------------- 6. ALL OF --------------------

    static void allOfDemo() {

        System.out.println("\n--- allOf Demo ---");

        CompletableFuture<Customer> customerFuture =
                CompletableFuture.supplyAsync(
                        () -> getCustomer(101), executor);

        CompletableFuture<Inventory> inventoryFuture =
                CompletableFuture.supplyAsync(
                        () -> checkInventory(101), executor);

        CompletableFuture<Payment> paymentFuture =
                CompletableFuture.supplyAsync(
                        () -> processPayment(101), executor);

        // allOf waits for all supplied futures to complete.
        // Its own result type is CompletableFuture<Void>.
        CompletableFuture<Void> allFuture =
                CompletableFuture.allOf(
                        customerFuture,
                        inventoryFuture,
                        paymentFuture
                );

        // Once all are complete, retrieve each typed result.
        CompletableFuture<String> resultFuture =
                allFuture.thenApply(ignored -> {
                    Customer customer = customerFuture.join();
                    Inventory inventory = inventoryFuture.join();
                    Payment payment = paymentFuture.join();

                    return customer + "\n" +
                            inventory + "\n" +
                            payment;
                });

        System.out.println(resultFuture.join());
    }

    // -------------------- 7. EXCEPTIONALLY --------------------

    static void exceptionallyDemo() {

        System.out.println("\n--- exceptionally Demo ---");

        CompletableFuture<Object> future =
                CompletableFuture
                        .supplyAsync(() -> {
                            // Simulate a service failure.
                            throw new RuntimeException("Payment service unavailable");
                        }, executor)

                        // Recovers from an exception and provides fallback value.
                        .exceptionally(ex -> {
                            System.out.println("Error: " + ex.getMessage());
                            return "PAYMENT_PENDING";
                        });

        System.out.println("Result: " + future.join());
    }

    // -------------------- 8. HANDLE --------------------

    static void handleDemo() {

        System.out.println("\n--- handle Demo ---");

        CompletableFuture<String> future =
                CompletableFuture
                        .supplyAsync(() -> {
                            if (true) {
                                throw new RuntimeException("Order service failed");
                            }
                            return "ORDER_CREATED";
                        }, executor)

                        // Receives both result and exception.
                        // Can transform either success or failure into a result.
                        .handle((result, exception) -> {
                            if (exception != null) {
                                return "DEFAULT_ORDER";
                            }
                            return result;
                        });

        System.out.println("Result: " + future.join());
    }

    // -------------------- 9. WHEN COMPLETE --------------------

    static void whenCompleteDemo() {

        System.out.println("\n--- whenComplete Demo ---");

        CompletableFuture<String> future =
                CompletableFuture
                        .supplyAsync(() -> "ORDER_CREATED", executor)

                        // Observes completion for logging/monitoring.
                        // Does not normally recover from an existing exception.
                        .whenComplete((result, exception) -> {
                            if (exception != null) {
                                System.out.println("Failed: " + exception);
                            } else {
                                System.out.println("Completed: " + result);
                            }
                        });

        System.out.println("Final result: " + future.join());
    }

    // -------------------- 10. THEN APPLY ASYNC --------------------

    static void thenApplyAsyncDemo() {

        System.out.println("\n--- thenApplyAsync Demo ---");

        CompletableFuture<String> future =
                CompletableFuture
                        .supplyAsync(() -> {
                            System.out.println(
                                    "First stage: " +
                                    Thread.currentThread().getName());
                            return "ORDER";
                        }, executor)

                        // Schedules the next stage asynchronously
                        // using the supplied executor.
                        .thenApplyAsync(result -> {
                            System.out.println(
                                    "Second stage: " +
                                    Thread.currentThread().getName());
                            return result + "_CREATED";
                        }, executor);

        System.out.println("Result: " + future.join());
    }

    // -------------------- 11. COMPLETE ORDER WORKFLOW --------------------

    static void completeOrderWorkflow() {

        System.out.println("\n--- Complete Order Workflow ---");

        // Step 1: Fetch order.
        CompletableFuture<Order> orderFuture =
                CompletableFuture.supplyAsync(
                        () -> getOrder(101), executor);

        // Step 2: Customer lookup depends on the order.
        CompletableFuture<Customer> customerFuture =
                orderFuture.thenCompose(order ->
                        CompletableFuture.supplyAsync(
                                () -> getCustomer(order.customerId),
                                executor
                        )
                );

        // Step 3: Inventory and payment are independent
        // once we know the order.
        CompletableFuture<Inventory> inventoryFuture =
                orderFuture.thenCompose(order ->
                        CompletableFuture.supplyAsync(
                                () -> checkInventory(order.orderId),
                                executor
                        )
                );

        CompletableFuture<Payment> paymentFuture =
                orderFuture.thenCompose(order ->
                        CompletableFuture.supplyAsync(
                                () -> processPayment(order.orderId),
                                executor
                        )
                );

        // Step 4: Wait for all dependent operations.
        CompletableFuture<String> finalResult =
                orderFuture.thenCombine(
                        customerFuture,
                        (order, customer) ->
                                "Order: " + order + "\nCustomer: " + customer
                ).thenCombine(
                        inventoryFuture,
                        (result, inventory) ->
                                result + "\n" + inventory
                ).thenCombine(
                        paymentFuture,
                        (result, payment) ->
                                result + "\n" + payment
                ).thenApplyAsync(
                        result -> result + "\n" +
                                "Invoice generated successfully",
                        executor
                );

        // Main thread waits only when it needs the final result.
        System.out.println(finalResult.join());
    }

    // -------------------- MAIN METHOD --------------------

    public static void main(String[] args) {

        try {
            thenApplyDemo();
            thenAcceptDemo();
            thenRunDemo();
            thenComposeDemo();
            thenCombineDemo();
            allOfDemo();
            exceptionallyDemo();
            handleDemo();
            whenCompleteDemo();
            thenApplyAsyncDemo();

            // End-to-end practical example.
            completeOrderWorkflow();

        } finally {
            // Always shut down the custom executor.
            executor.shutdown();
        }
    }
}
