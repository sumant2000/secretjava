# 🎯 Complete List of Java Example Programs

This project contains **7 comprehensive Java programs** covering modern Java secrets, performance tips, and hidden gotchas. Each program has its own main method and can be run independently.

## 📋 All Programs

### 1. 🔒 Security & Secrets Handling
**File:** `src/security/SecureSecretsHandling.java`
**Run:** `./run.sh security.SecureSecretsHandling`

**What it demonstrates:**
- ❌ Why environment variables are bad for secrets
- ✅ File-based secrets (Kubernetes pattern)
- ✅ SecureRandom vs Random for crypto
- ✅ Secure password handling with char arrays
- ✅ Memory cleanup after secret use

**Key Learning:** Never store secrets in environment variables!

---

### 2. ⚙️ Performance & GC
**File:** `src/performance/GCAndWarmupDemo.java`
**Run:** `./run.sh performance.GCAndWarmupDemo`

**What it demonstrates:**
- 🔥 JVM warm-up effects (cold vs hot execution)
- 📊 Memory pressure and GC triggering
- 📈 GC statistics and monitoring
- 🎯 Different garbage collectors (ZGC, Shenandoah, G1)
- 💾 Heap and non-heap memory analysis

**Advanced usage:**
```bash
./run.sh performance.GCAndWarmupDemo -XX:+UseZGC
./run.sh performance.GCAndWarmupDemo -XX:+UseShenandoahGC
```

---

### 3. 💡 Modern Language Features
**File:** `src/language/ModernLanguageFeatures.java`
**Run:** `./run.sh language.ModernLanguageFeatures`

**What it demonstrates:**
- 🆕 `var` keyword (Java 10+) - when to use and avoid
- 🔄 Switch expressions (Java 14+) with arrow syntax
- 📝 Text blocks (Java 15+) for multi-line strings
- 🎯 Pattern matching with instanceof (Java 16+)
- 📦 Records (Java 14+) as data carriers

**Requires:** Java 14+ for full functionality

---

### 4. 🧪 Testing & Debugging
**File:** `src/testing/DebuggingDemo.java`
**Run:** `./run.sh testing.DebuggingDemo`

**What it demonstrates:**
- 🛠️ JVM Flight Recorder (JFR) usage
- 🧵 Thread monitoring and deadlock detection
- 💾 Memory pool analysis
- ⚡ CPU time measurement
- 📊 Performance profiling techniques

**Advanced usage:**
```bash
java -XX:StartFlightRecording=filename=recording.jfr,duration=60s testing.DebuggingDemo
```

---

### 5. 🐳 Microservices & Docker
**File:** `src/microservices/MicroservicesDemo.java`
**Run:** `./run.sh microservices.MicroservicesDemo`

**What it demonstrates:**
- 🌐 File encoding issues in containers
- 🔗 Service discovery (avoid localhost!)
- ❤️ Health check implementation
- 💾 Container memory configuration
- ⚙️ Environment-based configuration
- 🔍 Configuration validation

**Container best practices included!**

---

### 6. 🔁 Modern Concurrency
**File:** `src/concurrency/ModernConcurrencyDemo.java`
**Run:** `./run.sh concurrency.ModernConcurrencyDemo`

**What it demonstrates:**
- ⚡ CompletableFuture for async programming
- 🪶 Virtual Threads (Java 21) - lightweight threads
- 🏗️ Structured concurrency concepts
- ⚛️ Atomic operations for thread safety
- 🗂️ Thread-safe collections (ConcurrentHashMap, BlockingQueue)

**Note:** Virtual Threads require Java 21+

---

### 7. 💣 Common Gotchas & Mistakes
**File:** `src/gotchas/JavaGotchasDemo.java`
**Run:** `./run.sh gotchas.JavaGotchasDemo`

**What it demonstrates:**
- 🔄 String replace() vs replaceAll() trap
- 📦 Autoboxing NPE (null Integer → int)
- ⚖️ == vs equals() confusion
- 📦 Optional misuse patterns
- 🔢 Floating point precision issues
- 📅 Date/Time API gotchas
- 📚 Collection modification traps

**Critical for avoiding production bugs!**

---

## 🚀 Quick Start

1. **Compile everything:**
   ```bash
   ./compile.sh
   ```

2. **Run all examples:**
   ```bash
   ./run-all.sh
   ```

3. **Run specific example:**
   ```bash
   ./run.sh gotchas.JavaGotchasDemo
   ```

## 🎯 Learning Path Recommendations

### For Beginners
1. Start with `gotchas.JavaGotchasDemo` - Learn common mistakes
2. Then `language.ModernLanguageFeatures` - Modern Java syntax
3. Follow with `security.SecureSecretsHandling` - Security basics

### For Intermediate Developers  
1. `performance.GCAndWarmupDemo` - JVM performance tuning
2. `testing.DebuggingDemo` - Advanced debugging tools
3. `concurrency.ModernConcurrencyDemo` - Modern async programming

### For Microservices/DevOps
1. `microservices.MicroservicesDemo` - Container best practices
2. `performance.GCAndWarmupDemo` - Production monitoring
3. `testing.DebuggingDemo` - Troubleshooting in production

## 🔍 What Makes These Examples Special

### ✅ Real-World Focused
- Based on actual production issues and best practices
- Includes enterprise-grade patterns and solutions
- Covers Java 8 through Java 21 features

### ✅ Practical Demonstrations
- Each gotcha includes both wrong and right approaches
- Performance examples show measurable improvements
- Security examples demonstrate actual vulnerabilities

### ✅ Production Ready
- Includes monitoring and debugging techniques
- Shows container and microservices best practices
- Covers performance tuning for enterprise applications

### ✅ Modern Java
- Features from Java 10+ (var, switch expressions, text blocks)
- Virtual Threads and structured concurrency (Java 21)
- Latest GC algorithms (ZGC, Shenandoah)

## 📊 Expected Output Summary

When you run all examples, you'll see:

1. **Security Demo**: Proper secret handling, SecureRandom usage
2. **Performance Demo**: JIT warm-up effects, GC behavior analysis  
3. **Language Demo**: Modern syntax examples with practical use cases
4. **Debugging Demo**: JVM monitoring, thread analysis, memory tracking
5. **Microservices Demo**: Container configuration, service communication
6. **Concurrency Demo**: Async patterns, virtual threads (if available)
7. **Gotchas Demo**: Common mistakes with explanations and fixes

## 🛠️ System Requirements

- **Java 11+** (minimum) - Most examples work
- **Java 17+** (recommended) - All features except Virtual Threads
- **Java 21+** (optimal) - Full feature support including Virtual Threads

## 📚 Additional Resources

- `README.md` - Comprehensive documentation and advanced usage
- `QUICK_REFERENCE.md` - Cheat sheet for common patterns
- Individual program comments - Detailed explanations

---

**🎉 Happy Learning! Each program teaches essential Java secrets that can improve your code quality, performance, and security.**
