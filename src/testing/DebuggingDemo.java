package testing;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Demonstrates JVM debugging and monitoring techniques
 * Run with JFR: java -XX:StartFlightRecording=filename=recording.jfr,duration=60s testing.DebuggingDemo
 * Run with: java testing.DebuggingDemo
 */
public class DebuggingDemo {
    
    public static void main(String[] args) {
        System.out.println("=== JVM Debugging & Monitoring Demo ===\n");
        
        printJVMInfo();
        demonstrateThreadMonitoring();
        demonstrateDeadlockDetection();
        demonstrateMemoryMonitoring();
        demonstratePerformanceProfiling();
        
        System.out.println("\n=== JVM Tools Commands ===");
        printJVMToolsCommands();
    }
    
    private static void printJVMInfo() {
        System.out.println("1. JVM Information:");
        
        var runtimeBean = ManagementFactory.getRuntimeMXBean();
        System.out.println("JVM Name: " + runtimeBean.getVmName());
        System.out.println("JVM Version: " + runtimeBean.getVmVersion());
        System.out.println("Process ID: " + runtimeBean.getPid());
        System.out.println("Uptime: " + runtimeBean.getUptime() + " ms");
        
        // JVM arguments
        System.out.println("\nJVM Arguments:");
        var inputArgs = runtimeBean.getInputArguments();
        if (inputArgs.isEmpty()) {
            System.out.println("  (none)");
        } else {
            inputArgs.forEach(arg -> System.out.println("  " + arg));
        }
        
        // System properties relevant to debugging
        System.out.println("\nDebugging-relevant System Properties:");
        String[] debugProps = {
            "java.version", "java.vm.name", "os.name", "os.arch",
            "file.encoding", "user.timezone"
        };
        
        for (String prop : debugProps) {
            System.out.println("  " + prop + " = " + System.getProperty(prop));
        }
        System.out.println();
    }
    
    private static void demonstrateThreadMonitoring() {
        System.out.println("2. Thread Monitoring:");
        
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        
        System.out.println("Current thread count: " + threadBean.getThreadCount());
        System.out.println("Peak thread count: " + threadBean.getPeakThreadCount());
        System.out.println("Daemon thread count: " + threadBean.getDaemonThreadCount());
        
        // Get information about current thread
        long currentThreadId = Thread.currentThread().threadId();
        var threadInfo = threadBean.getThreadInfo(currentThreadId);
        
        System.out.println("\\nCurrent Thread Info:");
        System.out.println("  Thread ID: " + threadInfo.getThreadId());
        System.out.println("  Thread Name: " + threadInfo.getThreadName());
        System.out.println("  Thread State: " + threadInfo.getThreadState());
        
        // Create some background threads for demonstration
        System.out.println("\\nCreating background threads...");
        
        CompletableFuture<Void> task1 = CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(2000); // Simulate work
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        CompletableFuture<Void> task2 = CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(1500); // Simulate work
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        System.out.println("Thread count after creating tasks: " + threadBean.getThreadCount());
        
        // Wait for tasks to complete
        CompletableFuture.allOf(task1, task2).join();
        
        System.out.println("Thread count after tasks complete: " + threadBean.getThreadCount());
        System.out.println();
    }
    
    private static void demonstrateDeadlockDetection() {
        System.out.println("3. Deadlock Detection:");
        
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        
        if (threadBean.isSynchronizerUsageSupported()) {
            System.out.println("✅ Synchronizer usage monitoring is supported");
        }
        
        // Check for deadlocks
        long[] deadlockedThreads = threadBean.findDeadlockedThreads();
        if (deadlockedThreads == null) {
            System.out.println("✅ No deadlocked threads detected");
        } else {
            System.out.println("❌ DEADLOCK DETECTED! Threads: ");
            for (long threadId : deadlockedThreads) {
                var threadInfo = threadBean.getThreadInfo(threadId);
                System.out.println("  - " + threadInfo.getThreadName() + " (ID: " + threadId + ")");
            }
        }
        
        // Simulate potential deadlock scenario (commented out for safety)
        System.out.println("\\n💡 To simulate deadlock, uncomment simulateDeadlock() method");
        // simulateDeadlock(); // Uncomment to see deadlock detection in action
        
        System.out.println();
    }
    
    private static void demonstrateMemoryMonitoring() {
        System.out.println("4. Memory Monitoring:");
        
        var memoryBean = ManagementFactory.getMemoryMXBean();
        var heapUsage = memoryBean.getHeapMemoryUsage();
        var nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        
        System.out.println("Heap Memory:");
        System.out.println("  Used: " + formatBytes(heapUsage.getUsed()));
        System.out.println("  Committed: " + formatBytes(heapUsage.getCommitted()));
        System.out.println("  Max: " + formatBytes(heapUsage.getMax()));
        
        System.out.println("Non-Heap Memory (Metaspace, etc.):");
        System.out.println("  Used: " + formatBytes(nonHeapUsage.getUsed()));
        System.out.println("  Committed: " + formatBytes(nonHeapUsage.getCommitted()));
        System.out.println("  Max: " + formatBytes(nonHeapUsage.getMax()));
        
        // Memory pools
        System.out.println("\\nMemory Pools:");
        var memoryPools = ManagementFactory.getMemoryPoolMXBeans();
        for (var pool : memoryPools) {
            var usage = pool.getUsage();
            System.out.printf("  %s: %s used\\n", 
                pool.getName(), formatBytes(usage.getUsed()));
        }
        
        System.out.println();
    }
    
    private static void demonstratePerformanceProfiling() {
        System.out.println("5. Performance Profiling:");
        
        // CPU time measurement
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        
        if (threadBean.isCurrentThreadCpuTimeSupported()) {
            long startCpuTime = threadBean.getCurrentThreadCpuTime();
            long startUserTime = threadBean.getCurrentThreadUserTime();
            
            // Simulate some CPU-intensive work
            performCpuIntensiveTask();
            
            long endCpuTime = threadBean.getCurrentThreadCpuTime();
            long endUserTime = threadBean.getCurrentThreadUserTime();
            
            long cpuTime = endCpuTime - startCpuTime;
            long userTime = endUserTime - startUserTime;
            long systemTime = cpuTime - userTime;
            
            System.out.println("CPU Time Analysis:");
            System.out.println("  Total CPU time: " + TimeUnit.NANOSECONDS.toMillis(cpuTime) + " ms");
            System.out.println("  User time: " + TimeUnit.NANOSECONDS.toMillis(userTime) + " ms");
            System.out.println("  System time: " + TimeUnit.NANOSECONDS.toMillis(systemTime) + " ms");
        } else {
            System.out.println("CPU time monitoring not supported on this JVM");
        }
        
        System.out.println();
    }
    
    private static void performCpuIntensiveTask() {
        double result = 0;
        for (int i = 0; i < 1_000_000; i++) {
            result += Math.sqrt(i) * Math.sin(i);
        }
        // Prevent optimization
        System.out.printf("Computed result: %.2f\\n", result);
    }
    
    private static String formatBytes(long bytes) {
        if (bytes == -1) return "undefined";
        
        String[] units = {"B", "KB", "MB", "GB"};
        int unit = 0;
        double size = bytes;
        
        while (size >= 1024 && unit < units.length - 1) {
            size /= 1024;
            unit++;
        }
        
        return String.format("%.2f %s", size, units[unit]);
    }
    
    private static void printJVMToolsCommands() {
        System.out.println("💡 Useful JVM Diagnostic Commands:");
        System.out.println("(Replace <pid> with actual process ID: " + 
            ManagementFactory.getRuntimeMXBean().getPid() + ")\\n");
        
        System.out.println("jcmd Commands:");
        System.out.println("  jcmd <pid> help                          # List available commands");
        System.out.println("  jcmd <pid> VM.version                    # JVM version info");
        System.out.println("  jcmd <pid> VM.system_properties          # System properties");
        System.out.println("  jcmd <pid> VM.flags                      # JVM flags");
        System.out.println("  jcmd <pid> Thread.print                  # Thread dump");
        System.out.println("  jcmd <pid> GC.run                        # Force garbage collection");
        System.out.println("  jcmd <pid> VM.native_memory summary      # Native memory usage");
        System.out.println("  jcmd <pid> JFR.start duration=60s filename=app.jfr  # Start flight recording");
        
        System.out.println("\\nOther Tools:");
        System.out.println("  jps                                      # List Java processes");
        System.out.println("  jstack <pid>                             # Thread dump");
        System.out.println("  jmap -dump:format=b,file=heap.hprof <pid>  # Heap dump");
        System.out.println("  jstat -gc <pid> 1s                       # GC statistics every second");
        System.out.println("  jhsdb jmap --heap --pid <pid>           # Heap analysis");
        
        System.out.println("\\nJFR (Java Flight Recorder):");
        System.out.println("  -XX:StartFlightRecording=filename=recording.jfr,duration=60s");
        System.out.println("  -XX:FlightRecorderOptions=stackdepth=1024");
        
        System.out.println("\\n💡 TIP: Use JFR instead of external profilers - it's built-in and very lightweight!");
    }
    
    // Deadlock simulation (commented out for safety)
    /*
    private static void simulateDeadlock() {
        Object lock1 = new Object();
        Object lock2 = new Object();
        
        Thread t1 = new Thread(() -> {
            synchronized (lock1) {
                System.out.println("Thread 1: Holding lock 1...");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                synchronized (lock2) {
                    System.out.println("Thread 1: Holding lock 1 & 2...");
                }
            }
        });
        
        Thread t2 = new Thread(() -> {
            synchronized (lock2) {
                System.out.println("Thread 2: Holding lock 2...");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                synchronized (lock1) {
                    System.out.println("Thread 2: Holding lock 1 & 2...");
                }
            }
        });
        
        t1.start();
        t2.start();
        
        try {
            Thread.sleep(1000); // Let deadlock occur
            
            // Check for deadlock
            ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
            long[] deadlockedThreads = threadBean.findDeadlockedThreads();
            if (deadlockedThreads != null) {
                System.out.println("❌ DEADLOCK DETECTED!");
                for (long threadId : deadlockedThreads) {
                    ThreadInfo threadInfo = threadBean.getThreadInfo(threadId);
                    System.out.println("Deadlocked thread: " + threadInfo.getThreadName());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    */
}
