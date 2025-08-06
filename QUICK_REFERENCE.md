# Java Secrets Quick Reference

## 🔥 Hidden Performance Tips

### GC Selection (Java 17+)
```bash
# Ultra-low latency (< 10ms pauses)
java -XX:+UseZGC MyApp

# Low latency (< 100ms pauses)  
java -XX:+UseShenandoahGC MyApp

# Balanced performance
java -XX:+UseG1GC -XX:MaxGCPauseMillis=200 MyApp
```

### Container Memory Magic
```bash
# Auto-detect container limits (Java 11+)
java -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 MyApp

# Manual memory limits
java -Xmx512m -XX:+UseContainerSupport MyApp
```

## 🛡️ Security Gotchas

### ❌ NEVER DO THIS
```java
// Secrets visible in process list!
String secret = System.getenv("SECRET_KEY");

// Stays in memory until GC
String password = "mypassword";

// Not cryptographically secure
Random rand = new Random();
```

### ✅ DO THIS INSTEAD
```java
// Read from secure files
byte[] secret = Files.readAllBytes(Paths.get("/var/secrets/key"));

// Clear after use
char[] password = console.readPassword();
Arrays.fill(password, '\0');

// Crypto-secure
SecureRandom secure = SecureRandom.getInstanceStrong();
```

## ⚡ Modern Concurrency Cheat Sheet

### CompletableFuture Patterns
```java
// Parallel execution
CompletableFuture.allOf(task1, task2, task3).join();

// Sequential chaining
CompletableFuture.supplyAsync(this::fetchUser)
    .thenCompose(this::fetchOrders)
    .thenAccept(this::processResult);

// Error handling
future.exceptionally(ex -> defaultValue);
```

### Virtual Threads (Java 21)
```java
// Millions of lightweight threads
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < 1_000_000; i++) {
        executor.submit(() -> doIOWork());
    }
}
```

## 🐛 Common Gotchas

### String Operations
```java
// ❌ replaceAll uses regex!
"file.txt".replaceAll(".", "-");  // "--------"

// ✅ replace for literals
"file.txt".replace(".", "-");     // "file-txt"
```

### Autoboxing NPE
```java
Map<String, Integer> map = new HashMap<>();
map.put("key", null);

// ❌ NPE when unboxing null
int value = map.get("key");  // NullPointerException!

// ✅ Safe approaches
Integer value = map.get("key");
int safeValue = map.getOrDefault("key", 0);
```

### Floating Point Precision
```java
// ❌ Precision issues
double result = 0.1 + 0.2;  // 0.30000000000000004
boolean equal = (result == 0.3);  // false!

// ✅ Use epsilon or BigDecimal
boolean equal = Math.abs(result - 0.3) < 1e-10;
BigDecimal precise = new BigDecimal("0.1").add(new BigDecimal("0.2"));
```

## 🔍 Debug Commands

### Essential jcmd Commands
```bash
# List available commands
jcmd <pid> help

# Thread dump
jcmd <pid> Thread.print

# Heap dump
jcmd <pid> GC.run_finalization

# Start flight recording
jcmd <pid> JFR.start duration=60s filename=app.jfr

# Native memory tracking
java -XX:NativeMemoryTracking=summary MyApp
jcmd <pid> VM.native_memory summary
```

### Quick Debugging
```bash
# Find Java processes
jps -l

# GC monitoring
jstat -gc -t <pid> 1s

# Thread monitoring
jstack <pid>

# Memory analysis
jmap -dump:format=b,file=heap.hprof <pid>
```

## 🏭 Production Monitoring

### JFR in Production (Minimal Overhead)
```bash
# Continuous recording
java -XX:StartFlightRecording=disk=true,maxsize=1GB,dumponexit=true MyApp

# On-demand recording
jcmd <pid> JFR.start duration=30s filename=prod-issue.jfr
```

### Key Metrics to Monitor
- **Heap Usage**: < 80% of max heap
- **GC Pause Times**: < 100ms for most apps
- **Thread Count**: Stable, not growing
- **CPU Usage**: < 70% sustained
- **Response Time**: P95 < target SLA

## 🐳 Docker/K8s Best Practices

### Dockerfile Optimization
```dockerfile
FROM openjdk:21-jre-slim

# Essential JVM flags
ENV JAVA_OPTS="-Xmx512m -Dfile.encoding=UTF-8 -XX:+UseContainerSupport"

# For debugging in production
ENV JAVA_OPTS="$JAVA_OPTS -XX:+FlightRecorder"

COPY app.jar /app.jar
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app.jar"]
```

### Health Checks
```java
@GetMapping("/health/liveness")
public ResponseEntity<String> liveness() {
    return ResponseEntity.ok("UP");  // Simple check
}

@GetMapping("/health/readiness")  
public ResponseEntity<String> readiness() {
    // Check database, cache, external services
    return healthChecker.isReady() ? 
        ResponseEntity.ok("UP") : 
        ResponseEntity.status(503).body("DOWN");
}
```

## 📊 Performance Patterns

### Memory Optimization
```java
// ✅ Use appropriate data structures
Map<String, Object> small = Map.of("key", "value");  // Immutable, efficient
Map<String, Object> large = new HashMap<>();         // Mutable, resizable

// ✅ String operations
StringBuilder sb = new StringBuilder();  // For multiple concatenations
String result = String.format("Hello %s", name);  // For formatting

// ✅ Stream operations  
list.parallelStream()     // For CPU-intensive operations
    .filter(expensive)    // Only when beneficial
    .collect(toList());
```

### Database Connections
```java
// ✅ Use connection pooling
@Bean
public DataSource dataSource() {
    HikariConfig config = new HikariConfig();
    config.setMaximumPoolSize(20);
    config.setLeakDetectionThreshold(60000);
    return new HikariDataSource(config);
}
```

## 🚨 Security Checklist

- [ ] No secrets in logs or environment variables
- [ ] Use HTTPS for all external communication
- [ ] Validate all inputs (SQL injection, XSS)
- [ ] Keep dependencies updated
- [ ] Use static analysis tools (SpotBugs, SonarQube)
- [ ] Implement proper authentication/authorization
- [ ] Use SecureRandom for crypto operations
- [ ] Enable security manager in production (if applicable)

---

**💡 Remember: Profile first, optimize second, measure always!**
