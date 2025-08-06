package performance;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates GC behavior and JVM warm-up effects
 * Run with different GC options:
 * - java performance.GCAndWarmupDemo
 * - java -XX:+UseZGC performance.GCAndWarmupDemo
 * - java -XX:+UseShenandoahGC performance.GCAndWarmupDemo
 * - java -XX:+UseG1GC performance.GCAndWarmupDemo
 */
public class GCAndWarmupDemo {
    
    private static final int WARMUP_ITERATIONS = 5000;
    
    public static void main(String[] args) {
        System.out.println("=== GC and JVM Warm-up Demo ===\n");
        
        printJVMInfo();
        printGCInfo();
        
        // Demonstrate JVM warm-up effect
        demonstrateWarmupEffect();
        
        // Demonstrate GC behavior
        demonstrateGCBehavior();
        
        // Show final memory state
        printMemoryUsage();
    }
    
    private static void printJVMInfo() {
        System.out.println("JVM Information:");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("JVM Name: " + System.getProperty("java.vm.name"));
        System.out.println("JVM Version: " + System.getProperty("java.vm.version"));
        
        // Check if running with specific GCs
        List<String> vmArgs = ManagementFactory.getRuntimeMXBean().getInputArguments();
        for (String arg : vmArgs) {
            if (arg.contains("GC") || arg.contains("Gc")) {
                System.out.println("GC Option: " + arg);
            }
        }
        System.out.println();
    }
    
    private static void printGCInfo() {
        System.out.println("Garbage Collectors:");
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("- " + gcBean.getName());
        }
        System.out.println();
    }
    
    private static void demonstrateWarmupEffect() {
        System.out.println("=== JVM Warm-up Effect Demo ===");
        
        // Cold execution (first run - not optimized by JIT)
        long coldStart = System.nanoTime();
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            computeIntensive(100);
        }
        long coldTime = System.nanoTime() - coldStart;
        
        System.out.println("Cold execution time: " + (coldTime / 1_000_000) + " ms");
        
        // Warm-up the JIT compiler
        System.out.println("Warming up JIT compiler...");
        for (int i = 0; i < WARMUP_ITERATIONS * 2; i++) {
            computeIntensive(100);
        }
        
        // Hot execution (JIT optimized)
        long hotStart = System.nanoTime();
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            computeIntensive(100);
        }
        long hotTime = System.nanoTime() - hotStart;
        
        System.out.println("Hot execution time: " + (hotTime / 1_000_000) + " ms");
        System.out.println("Performance improvement: " + 
            String.format("%.2f", ((double) coldTime / hotTime)) + "x faster");
        System.out.println();
        
        System.out.println("💡 TIP: This is why serverless functions suffer from cold starts!");
        System.out.println("💡 TIP: Consider GraalVM Native Image for instant startup\n");
    }
    
    private static double computeIntensive(int n) {
        double result = 0;
        for (int i = 0; i < n; i++) {
            result += Math.sqrt(i) * Math.sin(i) + Math.cos(i);
        }
        return result;
    }
    
    private static void demonstrateGCBehavior() {
        System.out.println("=== GC Behavior Demo ===");
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        // Capture initial GC stats
        long initialCollections = getTotalGCCollections();
        long initialGCTime = getTotalGCTime();
        
        System.out.println("Creating memory pressure to trigger GC...");
        
        // Create memory pressure
        List<byte[]> memoryEater = new ArrayList<>();
        
        try {
            for (int i = 0; i < 1000; i++) {
                // Allocate 1MB chunks
                memoryEater.add(new byte[1024 * 1024]);
                
                if (i % 100 == 0) {
                    MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
                    long used = heapUsage.getUsed() / (1024 * 1024); // MB
                    long max = heapUsage.getMax() / (1024 * 1024);   // MB
                    System.out.printf("Iteration %d: Heap usage: %d MB / %d MB (%.1f%%)\n", 
                        i, used, max, (double) used / max * 100);
                }
                
                // Occasionally remove some objects to create garbage
                if (i % 200 == 0 && !memoryEater.isEmpty()) {
                    memoryEater.subList(0, Math.min(50, memoryEater.size())).clear();
                }
            }
        } catch (OutOfMemoryError e) {
            System.out.println("OutOfMemoryError caught - this is expected");
        }
        
        // Force GC
        System.gc();
        
        // Wait a bit for GC to complete
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Show GC statistics
        long finalCollections = getTotalGCCollections();
        long finalGCTime = getTotalGCTime();
        
        System.out.println("\nGC Statistics:");
        System.out.println("Total GC Collections: " + (finalCollections - initialCollections));
        System.out.println("Total GC Time: " + (finalGCTime - initialGCTime) + " ms");
        
        // Clear memory
        memoryEater.clear();
        System.gc();
        
        System.out.println("\n💡 TIP: Use -XX:+UseZGC or -XX:+UseShenandoahGC for low-latency");
        System.out.println("💡 TIP: Monitor GC with: java -XX:+PrintGC -XX:+PrintGCDetails");
    }
    
    private static long getTotalGCCollections() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long collections = gcBean.getCollectionCount();
            if (collections > 0) {
                total += collections;
            }
        }
        return total;
    }
    
    private static long getTotalGCTime() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long time = gcBean.getCollectionTime();
            if (time > 0) {
                total += time;
            }
        }
        return total;
    }
    
    private static void printMemoryUsage() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        
        System.out.println("\n=== Final Memory Usage ===");
        System.out.printf("Heap: %d MB used / %d MB max\n", 
            heapUsage.getUsed() / (1024 * 1024),
            heapUsage.getMax() / (1024 * 1024));
        System.out.printf("Non-Heap: %d MB used / %d MB max\n", 
            nonHeapUsage.getUsed() / (1024 * 1024),
            nonHeapUsage.getMax() / (1024 * 1024));
    }
}
