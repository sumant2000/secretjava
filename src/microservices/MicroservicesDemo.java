package microservices;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Demonstrates microservices and containerization best practices
 * Run with: java -Dfile.encoding=UTF-8 microservices.MicroservicesDemo
 */
public class MicroservicesDemo {
    
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    
    public static void main(String[] args) {
        System.out.println("=== Microservices & Docker Best Practices Demo ===\n");
        
        demonstrateFileEncodingIssues();
        demonstrateServiceDiscovery();
        demonstrateHealthChecks();
        demonstrateContainerMemorySettings();
        demonstrateEnvironmentConfiguration();
        
        // Clean up
        HTTP_CLIENT.close();
    }
    
    private static void demonstrateFileEncodingIssues() {
        System.out.println("1. File Encoding Issues in Containers:");
        
        String defaultEncoding = System.getProperty("file.encoding");
        
        System.out.println("Current file.encoding: " + defaultEncoding);
        System.out.println("System default charset: " + java.nio.charset.Charset.defaultCharset());
        
        // Demonstrate encoding issues
        String jsonWithUnicode = """
                {
                  "message": "Hello 世界! 🌍",
                  "currency": "€",
                  "temperature": "25°C"
                }
                """;
        
        byte[] utf8Bytes = jsonWithUnicode.getBytes(StandardCharsets.UTF_8);
        byte[] defaultBytes = jsonWithUnicode.getBytes(); // Uses default charset
        
        System.out.println("\\nJSON with Unicode characters:");
        System.out.println(jsonWithUnicode);
        
        System.out.println("UTF-8 bytes length: " + utf8Bytes.length);
        System.out.println("Default charset bytes length: " + defaultBytes.length);
        
        if (utf8Bytes.length != defaultBytes.length) {
            System.out.println("❌ WARNING: Different byte lengths indicate encoding issues!");
        } else {
            System.out.println("✅ Encodings match");
        }
        
        System.out.println("\\n💡 SOLUTION: Always set -Dfile.encoding=UTF-8 in containers");
        System.out.println("💡 Docker example: ENV JAVA_OPTS=\"-Dfile.encoding=UTF-8\"");
        System.out.println();
    }
    
    private static void demonstrateServiceDiscovery() {
        System.out.println("2. Service Discovery & Communication:");
        
        // ❌ BAD: Using localhost in containers
        System.out.println("❌ BAD: localhost in containers");
        System.out.println("   String dbUrl = \"jdbc:postgresql://localhost:5432/mydb\";");
        System.out.println("   // localhost refers to the container itself!");
        
        // ✅ GOOD: Using service names
        System.out.println("\\n✅ GOOD: Service names in containers");
        System.out.println("   String dbUrl = \"jdbc:postgresql://db-service:5432/mydb\";");
        System.out.println("   String apiUrl = \"http://user-service:8080/api/users\";");
        
        // Demonstrate service communication patterns
        demonstrateServiceCommunication();
        
        System.out.println("\\n💡 TIP: Use environment variables for service endpoints");
        System.out.println("💡 TIP: Implement circuit breakers for resilience");
        System.out.println();
    }
    
    private static void demonstrateServiceCommunication() {
        System.out.println("\\nService Communication Example:");
        
        // Configuration from environment
        String userServiceUrl = System.getProperty("USER_SERVICE_URL", "http://user-service:8080");
        String orderServiceUrl = System.getProperty("ORDER_SERVICE_URL", "http://order-service:8080");
        
        System.out.println("User Service URL: " + userServiceUrl);
        System.out.println("Order Service URL: " + orderServiceUrl);
        
        // Simulate async service calls
        CompletableFuture<String> userDataFuture = fetchUserData("123");
        CompletableFuture<String> orderDataFuture = fetchOrderData("456");
        
        // Combine results
        CompletableFuture<String> combinedResult = userDataFuture
                .thenCombine(orderDataFuture, (userData, orderData) -> {
                    return String.format("""
                            {
                              "user": %s,
                              "orders": %s
                            }
                            """, userData, orderData);
                });
        
        try {
            String result = combinedResult.get();
            System.out.println("Combined service response:");
            System.out.println(result);
        } catch (Exception e) {
            System.err.println("Service communication failed: " + e.getMessage());
        }
    }
    
    private static CompletableFuture<String> fetchUserData(String userId) {
        return CompletableFuture.supplyAsync(() -> {
            // Simulate network delay
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            return String.format("""
                    {
                      "id": "%s",
                      "name": "John Doe",
                      "email": "john@example.com"
                    }
                    """, userId);
        });
    }
    
    private static CompletableFuture<String> fetchOrderData(String orderId) {
        return CompletableFuture.supplyAsync(() -> {
            // Simulate network delay
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            return String.format("""
                    [
                      {
                        "id": "%s",
                        "status": "completed",
                        "total": 99.99
                      }
                    ]
                    """, orderId);
        });
    }
    
    private static void demonstrateHealthChecks() {
        System.out.println("3. Health Check Implementation:");
        
        HealthChecker healthChecker = new HealthChecker();
        
        // Check application health
        HealthStatus appHealth = healthChecker.checkApplicationHealth();
        System.out.println("Application Health: " + appHealth);
        
        // Check external dependencies
        HealthStatus dbHealth = healthChecker.checkDatabaseHealth();
        System.out.println("Database Health: " + dbHealth);
        
        HealthStatus cacheHealth = healthChecker.checkCacheHealth();
        System.out.println("Cache Health: " + cacheHealth);
        
        // Overall health
        boolean isHealthy = appHealth == HealthStatus.UP && 
                           dbHealth == HealthStatus.UP && 
                           cacheHealth == HealthStatus.UP;
        
        System.out.println("Overall Status: " + (isHealthy ? "HEALTHY" : "UNHEALTHY"));
        
        System.out.println("\\n💡 TIP: Implement /health endpoint for Kubernetes liveness/readiness probes");
        System.out.println("💡 TIP: Use different health checks for liveness vs readiness");
        System.out.println();
    }
    
    private static void demonstrateContainerMemorySettings() {
        System.out.println("4. Container Memory Configuration:");
        
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        System.out.println("JVM Memory Settings:");
        System.out.println("  Max memory (-Xmx): " + formatBytes(maxMemory));
        System.out.println("  Total memory: " + formatBytes(totalMemory));
        System.out.println("  Used memory: " + formatBytes(usedMemory));
        System.out.println("  Free memory: " + formatBytes(freeMemory));
        
        // Check if running in container
        boolean inContainer = isRunningInContainer();
        System.out.println("\\nRunning in container: " + inContainer);
        
        if (maxMemory == Long.MAX_VALUE) {
            System.out.println("❌ WARNING: No memory limit set (-Xmx)");
            System.out.println("   JVM may try to use all available memory in container!");
        } else {
            System.out.println("✅ Memory limit is set");
        }
        
        System.out.println("\\n💡 BEST PRACTICES for containers:");
        System.out.println("   - Set explicit -Xmx (e.g., -Xmx512m)");
        System.out.println("   - Use -XX:+UseContainerSupport (enabled by default in Java 11+)");
        System.out.println("   - Consider -XX:MaxRAMPercentage=75.0 for dynamic sizing");
        System.out.println("   - Monitor memory usage in production");
        System.out.println();
    }
    
    private static boolean isRunningInContainer() {
        // Simple heuristics to detect container environment
        return System.getenv("KUBERNETES_SERVICE_HOST") != null ||
               System.getenv("DOCKER_CONTAINER") != null ||
               java.nio.file.Files.exists(java.nio.file.Paths.get("/.dockerenv"));
    }
    
    private static void demonstrateEnvironmentConfiguration() {
        System.out.println("5. Environment-based Configuration:");
        
        // Application configuration
        String environment = System.getProperty("app.environment", "development");
        String logLevel = System.getProperty("log.level", "INFO");
        int serverPort = Integer.parseInt(System.getProperty("server.port", "8080"));
        
        System.out.println("Configuration:");
        System.out.println("  Environment: " + environment);
        System.out.println("  Log Level: " + logLevel);
        System.out.println("  Server Port: " + serverPort);
        
        // Database configuration
        String dbHost = System.getProperty("db.host", "localhost");
        String dbPort = System.getProperty("db.port", "5432");
        String dbName = System.getProperty("db.name", "myapp");
        String dbUrl = String.format("jdbc:postgresql://%s:%s/%s", dbHost, dbPort, dbName);
        
        System.out.println("  Database URL: " + dbUrl);
        
        // Feature flags
        boolean featureXEnabled = Boolean.parseBoolean(System.getProperty("feature.x.enabled", "false"));
        boolean debugMode = Boolean.parseBoolean(System.getProperty("debug.mode", "false"));
        
        System.out.println("  Feature X: " + (featureXEnabled ? "ENABLED" : "DISABLED"));
        System.out.println("  Debug Mode: " + (debugMode ? "ON" : "OFF"));
        
        System.out.println("\\n💡 CONFIGURATION TIPS:");
        System.out.println("   - Use system properties: -Dkey=value");
        System.out.println("   - Use environment variables: System.getenv()");
        System.out.println("   - Provide sensible defaults");
        System.out.println("   - Validate configuration at startup");
        System.out.println("   - Use configuration frameworks like Spring Boot or MicroProfile Config");
        
        // Demonstrate configuration validation
        validateConfiguration(serverPort, dbHost);
    }
    
    private static void validateConfiguration(int serverPort, String dbHost) {
        System.out.println("\\nConfiguration Validation:");
        
        boolean valid = true;
        
        if (serverPort < 1 || serverPort > 65535) {
            System.out.println("❌ Invalid server port: " + serverPort);
            valid = false;
        }
        
        if (dbHost == null || dbHost.trim().isEmpty()) {
            System.out.println("❌ Database host not configured");
            valid = false;
        }
        
        if (valid) {
            System.out.println("✅ Configuration is valid");
        } else {
            System.out.println("❌ Configuration validation failed");
        }
    }
    
    private static String formatBytes(long bytes) {
        if (bytes == Long.MAX_VALUE) {
            return "unlimited";
        }
        
        String[] units = {"B", "KB", "MB", "GB"};
        int unit = 0;
        double size = bytes;
        
        while (size >= 1024 && unit < units.length - 1) {
            size /= 1024;
            unit++;
        }
        
        return String.format("%.2f %s", size, units[unit]);
    }
    
    // Health check implementation
    static class HealthChecker {
        
        public HealthStatus checkApplicationHealth() {
            // Check if application is ready to serve requests
            try {
                // Simulate health check logic
                Thread.sleep(10); // Simulate check time
                return HealthStatus.UP;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return HealthStatus.DOWN;
            }
        }
        
        public HealthStatus checkDatabaseHealth() {
            // Simulate database connectivity check
            try {
                // In real app: execute simple query like "SELECT 1"
                Thread.sleep(20);
                return HealthStatus.UP;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return HealthStatus.DOWN;
            }
        }
        
        public HealthStatus checkCacheHealth() {
            // Simulate cache connectivity check
            try {
                // In real app: ping cache or execute simple command
                Thread.sleep(5);
                return HealthStatus.UP;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return HealthStatus.DOWN;
            }
        }
    }
    
    enum HealthStatus {
        UP, DOWN, UNKNOWN
    }
}
