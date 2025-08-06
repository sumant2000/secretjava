package language;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates modern Java language features (Java 10+)
 * Requires Java 14+ for switch expressions and Java 15+ for text blocks
 * Run with: java language.ModernLanguageFeatures
 */
public class ModernLanguageFeatures {
    
    public static void main(String[] args) {
        System.out.println("=== Modern Java Language Features Demo ===\n");
        
        demonstrateVarKeyword();
        demonstrateSwitchExpressions();
        demonstrateTextBlocks();
        demonstratePatternMatching();
        demonstrateRecords();
    }
    
    private static void demonstrateVarKeyword() {
        System.out.println("1. 'var' Keyword (Java 10+):");
        
        // ✅ GOOD: Type is obvious
        var list = new ArrayList<String>();
        var map = Map.of("key1", "value1", "key2", "value2");
        var message = "Hello, World!";
        
        System.out.println("✅ GOOD examples:");
        System.out.println("var list = new ArrayList<String>(); // Type is clear");
        System.out.println("var map = Map.of(...); // Type is clear");
        System.out.println("var message = \"Hello!\"; // Type is clear");
        
        // Add some data
        list.add("Item 1");
        list.add("Item 2");
        
        System.out.println("List contents: " + list);
        System.out.println("Map contents: " + map);
        System.out.println("Message: " + message);
        
        // ❌ BAD: Type is not obvious
        System.out.println("\n❌ BAD examples (don't do this):");
        System.out.println("var data = doSomething(); // What type is returned?");
        System.out.println("var result = process(input); // Unclear return type");
        
        System.out.println("\n💡 TIP: Use 'var' when the type is obvious from the right-hand side\n");
    }
    
    private static void demonstrateSwitchExpressions() {
        System.out.println("2. Switch Expressions (Java 14+):");
        
        // Traditional switch statement
        String status = "OK";
        String oldResult;
        switch (status) {
            case "OK":
                oldResult = "Success";
                break;
            case "ERR":
                oldResult = "Failure";
                break;
            default:
                oldResult = "Unknown";
                break;
        }
        
        // ✅ MODERN: Switch expression
        String newResult = switch (status) {
            case "OK" -> "Success";
            case "ERR" -> "Failure";
            case "WARN" -> "Warning";
            default -> "Unknown";
        };
        
        System.out.println("Traditional switch result: " + oldResult);
        System.out.println("Switch expression result: " + newResult);
        
        // More complex switch expressions
        int httpCode = 404;
        String httpMessage = switch (httpCode) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            case 400, 401, 403 -> "Client Error"; // Multiple cases
            default -> {
                // Block for complex logic
                System.out.println("Processing unknown HTTP code: " + httpCode);
                yield "Unknown Status"; // yield keyword for blocks
            }
        };
        
        System.out.println("HTTP " + httpCode + ": " + httpMessage);
        
        // Switch with enums
        Priority priority = Priority.HIGH;
        int urgencyLevel = switch (priority) {
            case LOW -> 1;
            case MEDIUM -> 5;
            case HIGH -> 9;
            case CRITICAL -> 10;
        };
        
        System.out.println("Priority " + priority + " has urgency level: " + urgencyLevel);
        System.out.println();
    }
    
    private static void demonstrateTextBlocks() {
        System.out.println("3. Text Blocks (Java 15+):");
        
        // ❌ OLD WAY: Concatenation and escaping
        String oldJson = "{\n" +
                "  \"user\": \"admin\",\n" +
                "  \"role\": \"devops\",\n" +
                "  \"permissions\": [\"read\", \"write\"]\n" +
                "}";
        
        // ✅ NEW WAY: Text blocks
        String newJson = """
                {
                  "user": "admin",
                  "role": "devops",
                  "permissions": ["read", "write"]
                }
                """;
        
        System.out.println("Old way (concatenation):");
        System.out.println(oldJson);
        
        System.out.println("\nNew way (text blocks):");
        System.out.println(newJson);
        
        // Text blocks with placeholders
        String username = "john_doe";
        String role = "developer";
        
        String configYaml = """
                apiVersion: v1
                kind: ConfigMap
                metadata:
                  name: app-config
                data:
                  username: %s
                  role: %s
                  database.url: "jdbc:postgresql://db:5432/myapp"
                """.formatted(username, role);
        
        System.out.println("YAML configuration:");
        System.out.println(configYaml);
        
        // SQL with text blocks
        String sql = """
                SELECT u.username, u.email, p.name as profile_name
                FROM users u
                JOIN profiles p ON u.id = p.user_id
                WHERE u.active = true
                  AND u.created_date > ?
                ORDER BY u.created_date DESC
                """;
        
        System.out.println("SQL Query:");
        System.out.println(sql);
        System.out.println();
    }
    
    private static void demonstratePatternMatching() {
        System.out.println("4. Pattern Matching with instanceof (Java 16+):");
        
        Object obj = "Hello, Pattern Matching!";
        
        // ❌ OLD WAY
        if (obj instanceof String) {
            String str = (String) obj;
            System.out.println("Old way - Length: " + str.length());
        }
        
        // ✅ NEW WAY: Pattern matching
        if (obj instanceof String str) {
            System.out.println("New way - Length: " + str.length());
            System.out.println("Uppercase: " + str.toUpperCase());
        }
        
        // More examples
        processObject("Test String");
        processObject(42);
        processObject(List.of("a", "b", "c"));
        processObject(null);
        
        System.out.println();
    }
    
    private static void processObject(Object obj) {
        String result = switch (obj) {
            case null -> "Object is null";
            case String s -> "String of length " + s.length() + ": " + s;
            case Integer i -> "Integer value: " + i;
            case List<?> list -> "List with " + list.size() + " elements";
            default -> "Unknown type: " + obj.getClass().getSimpleName();
        };
        
        System.out.println("Processing: " + result);
    }
    
    private static void demonstrateRecords() {
        System.out.println("5. Records (Java 14+):");
        
        // Create record instances
        Person person = new Person("John Doe", 30, "john@example.com");
        Point point = new Point(10, 20);
        
        System.out.println("Person: " + person);
        System.out.println("Name: " + person.name());
        System.out.println("Age: " + person.age());
        System.out.println("Email: " + person.email());
        
        System.out.println("\nPoint: " + point);
        System.out.println("X: " + point.x());
        System.out.println("Y: " + point.y());
        
        // Records have automatic equals() and hashCode()
        Person person2 = new Person("John Doe", 30, "john@example.com");
        System.out.println("person.equals(person2): " + person.equals(person2));
        System.out.println("person.hashCode(): " + person.hashCode());
        System.out.println("person2.hashCode(): " + person2.hashCode());
        
        // Pattern matching with records (Java 19+)
        String pointDescription = switch (point) {
            case Point(var x, var y) when x == 0 && y == 0 -> "Origin point";
            case Point(var x, var y) when x > 0 && y > 0 -> "First quadrant";
            case Point(var x, var y) -> "Point at (" + x + ", " + y + ")";
        };
        
        System.out.println("Point description: " + pointDescription);
        
        System.out.println("\n💡 TIP: Records are perfect for DTOs and value objects!");
    }
    
    // Enum for switch expression demo
    enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }
    
    // Record definitions (Java 14+)
    record Person(String name, int age, String email) {
        // Compact constructor for validation
        public Person {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name cannot be null or empty");
            }
            if (age < 0) {
                throw new IllegalArgumentException("Age cannot be negative");
            }
        }
        
        // Additional methods can be added
        public boolean isAdult() {
            return age >= 18;
        }
    }
    
    record Point(int x, int y) {
        // Static factory method
        public static Point origin() {
            return new Point(0, 0);
        }
        
        // Instance method
        public double distanceFromOrigin() {
            return Math.sqrt(x * x + y * y);
        }
    }
}
