# Secret Java Examples - Modern Java Best Practices and Hidden Gotchas

This project contains comprehensive examples of modern Java programming techniques, performance optimizations, security best practices, and common gotchas that every Java developer should know.

## 📁 Project Structure

```
src/
├── security/           # Security & Secrets Handling
├── performance/        # Performance & GC Examples  
├── language/          # Modern Language Features
├── testing/           # Testing & Debugging
├── microservices/     # Microservices & Docker
├── concurrency/       # Modern Concurrency
└── gotchas/           # Common Mistakes & Gotchas
```

## 🚀 Quick Start

### Prerequisites
- Java 17+ (some features require Java 21+)
- Command line access

### Running Examples

1. **Compile all examples:**
   ```bash
   ./compile.sh
   ```

2. **Run individual examples:**
   ```bash
   ./run.sh security.SecureSecretsHandling
   ./run.sh performance.GCAndWarmupDemo
   ./run.sh language.ModernLanguageFeatures
   ./run.sh testing.DebuggingDemo
   ./run.sh microservices.MicroservicesDemo
   ./run.sh concurrency.ModernConcurrencyDemo
   ./run.sh gotchas.JavaGotchasDemo
   ```

3. **Run all examples:**
   ```bash
   ./run-all.sh
   ```

## 📋 Example Categories

### 🔒 1. Security & Secrets Handling
**File:** `security/SecureSecretsHandling.java`

- ✅ **Avoid System.getenv() for secrets** - Environment variables are visible in process lists
- ✅ **Use SecureRandom properly** - `SecureRandom.getInstanceStrong()` for cryptographic operations
- ✅ **Secure password handling** - Use `char[]` arrays and clear them after use
- ✅ **File-based secrets** - Read secrets from Kubernetes secrets or secure files

**Key Learning:** Never store secrets in environment variables or log them!

### ⚙️ 2. Performance & GC
**File:** `performance/GCAndWarmupDemo.java`

- ✅ **JVM Warm-up Effects** - Demonstrates JIT compilation optimization
- ✅ **GC Behavior** - Shows different garbage collectors in action
- ✅ **Memory Monitoring** - Track heap and non-heap memory usage
- ✅ **GC Tuning** - Examples of ZGC, Shenandoah, and G1GC

**Run with different GCs:**
```bash
java -XX:+UseZGC performance.GCAndWarmupDemo
java -XX:+UseShenandoahGC performance.GCAndWarmupDemo
java -XX:+UseG1GC performance.GCAndWarmupDemo
```

### 💡 3. Modern Language Features
**File:** `language/ModernLanguageFeatures.java`

- ✅ **var keyword (Java 10+)** - When to use and when not to use
- ✅ **Switch Expressions (Java 14+)** - Modern switch syntax with arrow operators
- ✅ **Text Blocks (Java 15+)** - Multi-line strings without concatenation
- ✅ **Pattern Matching (Java 16+)** - instanceof with automatic casting
- ✅ **Records (Java 14+)** - Immutable data carriers with automatic methods

**Requires:** Java 14+ for full functionality

### 🧪 4. Testing & Debugging  
**File:** `testing/DebuggingDemo.java`

- ✅ **JVM Flight Recorder (JFR)** - Built-in profiling tool
- ✅ **Thread Monitoring** - Track thread states and detect deadlocks
- ✅ **Memory Analysis** - Monitor heap and memory pools
- ✅ **jcmd Commands** - Powerful diagnostic commands

**Run with JFR:**
```bash
java -XX:StartFlightRecording=filename=recording.jfr,duration=60s testing.DebuggingDemo
```

### 🐳 5. Microservices & Docker
**File:** `microservices/MicroservicesDemo.java`

- ✅ **Container Memory Settings** - Proper JVM memory configuration
- ✅ **Service Discovery** - Avoid localhost, use service names  
- ✅ **File Encoding** - Always set UTF-8 in containers
- ✅ **Health Checks** - Implement proper liveness/readiness probes
- ✅ **Environment Configuration** - Externalize configuration

**Docker Best Practices:**
```bash
java -Xmx512m -Dfile.encoding=UTF-8 -XX:+UseContainerSupport microservices.MicroservicesDemo
```

### 🔁 6. Modern Concurrency
**File:** `concurrency/ModernConcurrencyDemo.java`

- ✅ **CompletableFuture** - Modern async programming
- ✅ **Virtual Threads (Java 21)** - Lightweight threads for I/O-bound tasks
- ✅ **Structured Concurrency** - Proper task lifecycle management
- ✅ **Atomic Operations** - Thread-safe operations without synchronization
- ✅ **Thread-Safe Collections** - ConcurrentHashMap, BlockingQueue

**Java 21 Features:**
```bash
java --enable-preview concurrency.ModernConcurrencyDemo  # If using preview features
```

### 💣 7. Common Gotchas & Mistakes
**File:** `gotchas/JavaGotchasDemo.java`

- ❌ **String replace() vs replaceAll()** - replaceAll() uses regex!
- ❌ **Autoboxing NPE** - Null Integer unboxed to int throws NPE
- ❌ **== vs equals()** - Reference vs content comparison
- ❌ **Optional misuse** - Never use get() without checking
- ❌ **Floating point precision** - 0.1 + 0.2 ≠ 0.3
- ❌ **Collection modification** - ConcurrentModificationException

## 🛠️ Advanced Usage

### JVM Diagnostic Commands
```bash
# Get process ID
jps

# Thread dump
jcmd <pid> Thread.print

# Heap dump  
jcmd <pid> GC.run_finalization

# Native memory tracking
java -XX:NativeMemoryTracking=summary MyClass
jcmd <pid> VM.native_memory summary

# Flight recording
jcmd <pid> JFR.start duration=60s filename=app.jfr
```

### GC Tuning Examples
```bash
# Low-latency GCs
java -XX:+UseZGC MyClass
java -XX:+UseShenandoahGC MyClass

# G1GC tuning
java -XX:+UseG1GC -XX:MaxGCPauseMillis=200 MyClass

# Parallel GC
java -XX:+UseParallelGC -XX:ParallelGCThreads=4 MyClass
```

### Container Optimization
```dockerfile
# Dockerfile example
FROM openjdk:21-jre-slim

# Set proper encoding and memory
ENV JAVA_OPTS="-Xmx512m -Dfile.encoding=UTF-8 -XX:+UseContainerSupport"

# Copy and run application
COPY target/app.jar /app.jar
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app.jar"]
```

## 📊 Performance Tips

### Memory Optimization
- Set explicit `-Xmx` in containers
- Use `-XX:+UseContainerSupport` (default in Java 11+)
- Consider `-XX:MaxRAMPercentage=75.0` for dynamic sizing
- Monitor with JFR or application metrics

### GC Selection Guide
- **ZGC/Shenandoah**: Low-latency microservices (< 10ms pauses)
- **G1GC**: Balanced performance for most applications  
- **Parallel GC**: High-throughput batch processing
- **Serial GC**: Single-core or very small heaps

### Concurrency Best Practices
- Use CompletableFuture for async operations
- Virtual Threads (Java 21+) for I/O-bound tasks
- Platform threads for CPU-intensive work
- Avoid raw Thread creation, use ExecutorService

## 🔍 Debugging Production Issues

### Memory Leaks
```bash
# Heap dump
jcmd <pid> GC.dump_heap /tmp/heap.hprof

# Analyze with Eclipse MAT or VisualVM
# Look for retained heap size
```

### High CPU Usage
```bash
# Thread dump
jcmd <pid> Thread.print > threads.txt

# Look for threads in RUNNABLE state
# Check for busy loops or inefficient algorithms
```

### GC Issues
```bash
# GC logging
java -Xlog:gc*:gc.log MyClass

# Monitor GC with jstat
jstat -gc -t <pid> 1s
```

## 🚨 Security Checklist

- [ ] Never log secrets, passwords, or API keys
- [ ] Use HTTPS for all external communications  
- [ ] Validate all inputs (SQL injection, XSS prevention)
- [ ] Keep dependencies updated (check with `mvn dependency:tree`)
- [ ] Use static analysis tools (SpotBugs, SonarQube)
- [ ] Implement proper authentication and authorization
- [ ] Use SecureRandom for cryptographic operations
- [ ] Store secrets in secure vaults, not environment variables

## 📚 Additional Resources

### Official Documentation
- [Java Documentation](https://docs.oracle.com/en/java/)
- [JVM Tuning Guide](https://docs.oracle.com/en/java/javase/17/gctuning/)
- [JFR Documentation](https://docs.oracle.com/javacomponents/jmc-5-4/jfr-runtime-guide/)

### Tools
- [VisualVM](https://visualvm.github.io/) - All-in-one profiling tool
- [Eclipse MAT](https://www.eclipse.org/mat/) - Memory analysis
- [JProfiler](https://www.ej-technologies.com/products/jprofiler/overview.html) - Commercial profiler
- [GraalVM](https://www.graalvm.org/) - High-performance JVM and AOT compilation

### Books
- "Effective Java" by Joshua Bloch
- "Java Performance" by Scott Oaks  
- "Java Concurrency in Practice" by Brian Goetz

## 🤝 Contributing

Feel free to submit issues or pull requests to improve these examples!

## 📄 License

This project is for educational purposes. Use the code examples responsibly in your projects.

---

**Happy Coding! 🚀**

*Remember: Profile first, optimize second, and always measure the impact of your changes.*
