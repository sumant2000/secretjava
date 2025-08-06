package concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Demonstrates modern Java concurrency features including Virtual Threads (Java 21)
 * Run with Java 21: java concurrency.ModernConcurrencyDemo
 * Run with older Java: Some features will be unavailable
 */
public class ModernConcurrencyDemo {
    
    private static final int NUM_TASKS = 1000;
    
    public static void main(String[] args) {
        System.out.println("=== Modern Java Concurrency Demo ===\n");
        
        demonstrateCompletableFuture();
        demonstrateVirtualThreads();
        demonstrateStructuredConcurrency();
        demonstrateAtomicOperations();
        demonstrateThreadSafeCollections();
        
        System.out.println("\\n=== Concurrency Best Practices ===");
        printConcurrencyTips();
    }
    
    private static void demonstrateCompletableFuture() {
        System.out.println("1. CompletableFuture - Modern Async Programming:");
        
        long startTime = System.currentTimeMillis();
        
        // Create multiple async tasks
        CompletableFuture<String> task1 = CompletableFuture.supplyAsync(() -> {
            simulateWork("Database query", 200);
            return "User data retrieved";
        });
        
        CompletableFuture<String> task2 = CompletableFuture.supplyAsync(() -> {
            simulateWork("External API call", 300);
            return "Weather data retrieved";
        });
        
        CompletableFuture<String> task3 = CompletableFuture.supplyAsync(() -> {
            simulateWork("Cache lookup", 100);
            return "Cache data retrieved";
        });
        
        // Combine all results
        CompletableFuture<String> combinedResult = task1
                .thenCombine(task2, (result1, result2) -> result1 + ", " + result2)
                .thenCombine(task3, (combined, result3) -> combined + ", " + result3);
        
        // Handle completion
        combinedResult
                .thenAccept(result -> {
                    long elapsed = System.currentTimeMillis() - startTime;
                    System.out.println("✅ Combined result: " + result);
                    System.out.println("   Total time: " + elapsed + "ms (parallel execution)");
                })
                .exceptionally(throwable -> {
                    System.err.println("❌ Error: " + throwable.getMessage());
                    return null;
                })
                .join(); // Wait for completion
        
        // Demonstrate chaining and error handling
        demonstrateCompletableFutureChaining();
        
        System.out.println();
    }
    
    private static void demonstrateCompletableFutureChaining() {
        System.out.println("\\nCompletableFuture Chaining Example:");
        
        CompletableFuture.supplyAsync(() -> {
            System.out.println("  Step 1: Fetching user ID...");
            return "user123";
        })
        .thenCompose(userId -> {
            System.out.println("  Step 2: Fetching user profile for " + userId + "...");
            return CompletableFuture.supplyAsync(() -> "Profile{name='John', email='john@example.com'}");
        })
        .thenCompose(profile -> {
            System.out.println("  Step 3: Fetching user preferences...");
            return CompletableFuture.supplyAsync(() -> profile + ", Preferences{theme='dark', lang='en'}");
        })
        .thenAccept(fullProfile -> {
            System.out.println("  ✅ Final result: " + fullProfile);
        })
        .exceptionally(ex -> {
            System.err.println("  ❌ Pipeline failed: " + ex.getMessage());
            return null;
        })
        .join();
    }
    
    private static void demonstrateVirtualThreads() {
        System.out.println("2. Virtual Threads (Java 21):");
        
        try {
            // Check if Virtual Threads are available
            Class.forName("java.lang.Thread$Builder");
            
            System.out.println("✅ Virtual Threads are available!");
            
            // Use reflection to create virtual thread executor (for compatibility)
            ExecutorService virtualExecutor = createVirtualThreadExecutor();
            
            if (virtualExecutor != null) {
                long startTime = System.currentTimeMillis();
                AtomicInteger completedTasks = new AtomicInteger(0);
                
                // Submit many lightweight tasks
                CompletableFuture<?>[] futures = new CompletableFuture[NUM_TASKS];
                
                for (int i = 0; i < NUM_TASKS; i++) {
                    final int taskId = i;
                    futures[i] = CompletableFuture.runAsync(() -> {
                        // Simulate I/O-bound work (perfect for virtual threads)
                        try {
                            Thread.sleep(10); // Short sleep
                            completedTasks.incrementAndGet();
                            if (taskId % 200 == 0) {
                                System.out.println("  Completed " + completedTasks.get() + " tasks...");
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }, virtualExecutor);
                }
                
                // Wait for all tasks to complete
                CompletableFuture.allOf(futures).join();
                
                long elapsed = System.currentTimeMillis() - startTime;
                System.out.println("  ✅ Completed " + NUM_TASKS + " virtual thread tasks in " + elapsed + "ms");
                
                virtualExecutor.shutdown();
            } else {
                System.out.println("  ❌ Could not create virtual thread executor");
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Virtual Threads not available (requires Java 21+)");
            System.out.println("   Current Java version: " + System.getProperty("java.version"));
            
            // Fallback to regular thread pool
            demonstrateRegularThreadPool();
        }
        
        System.out.println();
    }
    
    @SuppressWarnings("unchecked")
    private static ExecutorService createVirtualThreadExecutor() {
        try {
            // Use reflection for compatibility with older Java versions
            Class<?> executorsClass = Class.forName("java.util.concurrent.Executors");
            var method = executorsClass.getMethod("newVirtualThreadPerTaskExecutor");
            return (ExecutorService) method.invoke(null);
        } catch (Exception e) {
            return null;
        }
    }
    
    private static void demonstrateRegularThreadPool() {
        System.out.println("  Using regular thread pool as fallback:");
        
        ExecutorService executor = Executors.newFixedThreadPool(50);
        long startTime = System.currentTimeMillis();
        AtomicInteger completedTasks = new AtomicInteger(0);
        
        CompletableFuture<?>[] futures = new CompletableFuture[NUM_TASKS];
        
        for (int i = 0; i < NUM_TASKS; i++) {
            final int taskId = i;
            futures[i] = CompletableFuture.runAsync(() -> {
                try {
                    Thread.sleep(10);
                    completedTasks.incrementAndGet();
                    if (taskId % 200 == 0) {
                        System.out.println("    Completed " + completedTasks.get() + " tasks...");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, executor);
        }
        
        CompletableFuture.allOf(futures).join();
        
        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("    ✅ Completed " + NUM_TASKS + " regular thread tasks in " + elapsed + "ms");
        
        executor.shutdown();
    }
    
    private static void demonstrateStructuredConcurrency() {
        System.out.println("3. Structured Concurrency Concepts:");
        
        // While structured concurrency is still in preview, we can demonstrate the concepts
        System.out.println("Structured Concurrency ensures:");
        System.out.println("  - Child tasks don't outlive parent");
        System.out.println("  - Proper error propagation");
        System.out.println("  - Resource cleanup");
        
        // Simulate structured concurrency with CompletableFuture
        System.out.println("\\nSimulating structured concurrency pattern:");
        
        try {
            CompletableFuture<String> parentTask = CompletableFuture.supplyAsync(() -> {
                System.out.println("  Parent task started");
                
                // Start child tasks
                CompletableFuture<String> child1 = CompletableFuture.supplyAsync(() -> {
                    simulateWork("Child task 1", 100);
                    return "Child 1 result";
                });
                
                CompletableFuture<String> child2 = CompletableFuture.supplyAsync(() -> {
                    simulateWork("Child task 2", 150);
                    return "Child 2 result";
                });
                
                // Wait for all children to complete
                String result1 = child1.join();
                String result2 = child2.join();
                
                System.out.println("  Parent task completed");
                return "Parent result: [" + result1 + ", " + result2 + "]";
            });
            
            String result = parentTask.get(5, TimeUnit.SECONDS);
            System.out.println("  ✅ " + result);
            
        } catch (TimeoutException e) {
            System.out.println("  ❌ Task timed out");
        } catch (Exception e) {
            System.out.println("  ❌ Task failed: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void demonstrateAtomicOperations() {
        System.out.println("4. Atomic Operations:");
        
        AtomicInteger counter = new AtomicInteger(0);
        AtomicLong sum = new AtomicLong(0);
        
        // Simulate concurrent updates
        int numThreads = 10;
        int operationsPerThread = 1000;
        
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CompletableFuture<?>[] futures = new CompletableFuture[numThreads];
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < numThreads; i++) {
            futures[i] = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    // Atomic increment
                    counter.incrementAndGet();
                    
                    // Atomic add
                    sum.addAndGet(j);
                    
                    // Compare and swap
                    counter.compareAndSet(500, 1000); // Occasionally succeeds
                }
            }, executor);
        }
        
        CompletableFuture.allOf(futures).join();
        
        long elapsed = System.currentTimeMillis() - startTime;
        
        System.out.println("  Counter final value: " + counter.get());
        System.out.println("  Expected counter: " + (numThreads * operationsPerThread));
        System.out.println("  Sum final value: " + sum.get());
        System.out.println("  Operations completed in: " + elapsed + "ms");
        
        boolean counterCorrect = counter.get() >= (numThreads * operationsPerThread);
        System.out.println("  ✅ Atomic operations are " + (counterCorrect ? "thread-safe" : "NOT thread-safe"));
        
        executor.shutdown();
        System.out.println();
    }
    
    private static void demonstrateThreadSafeCollections() {
        System.out.println("5. Thread-Safe Collections:");
        
        // ConcurrentHashMap
        ConcurrentHashMap<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        
        // BlockingQueue
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(100);
        
        // Demonstrate concurrent map operations
        ExecutorService executor = Executors.newFixedThreadPool(5);
        
        // Producer tasks
        for (int i = 0; i < 3; i++) {
            final int producerId = i;
            executor.submit(() -> {
                for (int j = 0; j < 10; j++) {
                    String key = "key_" + producerId + "_" + j;
                    concurrentMap.put(key, j);
                    
                    try {
                        queue.put("message_" + producerId + "_" + j);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                System.out.println("  Producer " + producerId + " finished");
            });
        }
        
        // Consumer tasks
        for (int i = 0; i < 2; i++) {
            final int consumerId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 15; j++) {
                        String message = queue.take(); // Blocks until available
                        System.out.println("  Consumer " + consumerId + " received: " + message);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("  Consumer " + consumerId + " finished");
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("  ConcurrentMap size: " + concurrentMap.size());
        System.out.println("  Queue remaining: " + queue.size());
        System.out.println();
    }
    
    private static void simulateWork(String taskName, int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(taskName + " was interrupted");
        }
    }
    
    private static void printConcurrencyTips() {
        System.out.println("💡 Modern Java Concurrency Tips:");
        System.out.println();
        
        System.out.println("✅ DO:");
        System.out.println("  - Use CompletableFuture for async programming");
        System.out.println("  - Use Virtual Threads (Java 21+) for I/O-bound tasks");
        System.out.println("  - Use atomic classes for simple thread-safe operations");
        System.out.println("  - Use concurrent collections (ConcurrentHashMap, BlockingQueue)");
        System.out.println("  - Prefer immutable objects when possible");
        System.out.println("  - Use try-with-resources for ExecutorService");
        
        System.out.println("\\n❌ AVOID:");
        System.out.println("  - Raw Thread creation (use ExecutorService)");
        System.out.println("  - synchronized blocks when atomic classes suffice");
        System.out.println("  - Thread.sleep() in production code");
        System.out.println("  - Shared mutable state without proper synchronization");
        System.out.println("  - Blocking operations on virtual threads");
        
        System.out.println("\\n🚀 Performance Tips:");
        System.out.println("  - Virtual Threads: Perfect for I/O-bound workloads");
        System.out.println("  - Platform Threads: Better for CPU-intensive tasks");
        System.out.println("  - Use ForkJoinPool for recursive divide-and-conquer");
        System.out.println("  - Monitor thread pool metrics in production");
        System.out.println("  - Consider reactive frameworks (Reactor, RxJava) for complex flows");
    }
}
