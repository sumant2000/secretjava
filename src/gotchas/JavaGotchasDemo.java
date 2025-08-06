package gotchas;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Demonstrates common Java gotchas and dangerous mistakes
 * Run with: java gotchas.JavaGotchasDemo
 */
public class JavaGotchasDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Java Gotchas & Common Mistakes Demo ===\\n");
        
        demonstrateStringReplaceGotcha();
        demonstrateAutoboxingNPE();
        demonstrateEqualsVsEqualityGotcha();
        demonstrateOptionalMisuse();
        demonstrateFloatingPointGotcha();
        demonstrateDateTimeGotcha();
        demonstrateCollectionGotchas();
        
        System.out.println("\\n=== Summary of Dangerous Mistakes ===");
        printDangerousMistakes();
    }
    
    private static void demonstrateStringReplaceGotcha() {
        System.out.println("1. String replace() vs replaceAll() Gotcha:");
        
        String text = "file.name.txt";
        
        // ✅ CORRECT: replace() with literal strings
        String result1 = text.replace(".", "-");
        System.out.println("replace('.', '-'): " + result1);
        
        // ❌ GOTCHA: replaceAll() uses regex!
        String result2 = text.replaceAll(".", "-");
        System.out.println("replaceAll('.', '-'): " + result2 + " (. matches ANY character!)");
        
        // ✅ CORRECT: Escape the regex in replaceAll()
        String result3 = text.replaceAll("\\\\.", "-");
        System.out.println("replaceAll('\\\\\\\\.', '-'): " + result3);
        
        System.out.println("\\n💡 TIP: Use replace() for literal strings, replaceAll() for regex");
        System.out.println();
    }
    
    private static void demonstrateAutoboxingNPE() {
        System.out.println("2. Autoboxing NullPointerException Gotcha:");
        
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 42);
        map.put("null_value", null);
        
        try {
            // ✅ SAFE: Using Integer (wrapper)
            Integer safeValue = map.get("existing");
            System.out.println("Safe access: " + safeValue);
            
            // ❌ DANGEROUS: Autoboxing null to int
            System.out.println("Attempting to unbox null to int...");
            int dangerousValue = map.get("null_value"); // NPE here!
            System.out.println("This won't print: " + dangerousValue);
            
        } catch (NullPointerException e) {
            System.out.println("❌ NullPointerException caught: " + e.getMessage());
        }
        
        // ✅ SAFE APPROACHES:
        System.out.println("\\n✅ Safe approaches:");
        
        // Option 1: Check for null
        Integer value1 = map.get("null_value");
        if (value1 != null) {
            int safe = value1; // Only unbox if not null
            System.out.println("Safe unboxing: " + safe);
        } else {
            System.out.println("Value is null, using default: 0");
        }
        
        // Option 2: Use getOrDefault
        int value2 = map.getOrDefault("null_value", 0);
        System.out.println("Using getOrDefault: " + value2);
        
        // Option 3: Use Optional
        Optional<Integer> value3 = Optional.ofNullable(map.get("null_value"));
        int result = value3.orElse(0);
        System.out.println("Using Optional: " + result);
        
        System.out.println();
    }
    
    private static void demonstrateEqualsVsEqualityGotcha() {
        System.out.println("3. == vs equals() Gotcha:");
        
        // String comparison gotcha
        String str1 = new String("hello");
        String str2 = new String("hello");
        String str3 = "hello";
        String str4 = "hello";
        
        System.out.println("String comparisons:");
        System.out.println("str1 == str2: " + (str1 == str2) + " (different objects)");
        System.out.println("str1.equals(str2): " + str1.equals(str2) + " (same content)");
        System.out.println("str3 == str4: " + (str3 == str4) + " (string pool)");
        
        // Integer comparison gotcha
        Integer int1 = 128;
        Integer int2 = 128;
        Integer int3 = 127;
        Integer int4 = 127;
        
        System.out.println("\\nInteger comparisons:");
        System.out.println("Integer(128) == Integer(128): " + (int1 == int2) + " (not cached)");
        System.out.println("Integer(127) == Integer(127): " + (int3 == int4) + " (cached -128 to 127)");
        System.out.println("Integer(128).equals(Integer(128)): " + int1.equals(int2) + " (always correct)");
        
        // Array comparison gotcha
        int[] array1 = {1, 2, 3};
        int[] array2 = {1, 2, 3};
        
        System.out.println("\\nArray comparisons:");
        System.out.println("array1 == array2: " + (array1 == array2) + " (reference comparison)");
        System.out.println("Arrays.equals(array1, array2): " + 
            java.util.Arrays.equals(array1, array2) + " (content comparison)");
        
        System.out.println("\\n💡 RULE: Always use .equals() for object comparison, == only for primitives and reference checks");
        System.out.println();
    }
    
    private static void demonstrateOptionalMisuse() {
        System.out.println("4. Optional Misuse Gotcha:");
        
        // ❌ BAD: Using Optional.get() without checking
        System.out.println("❌ Bad Optional usage:");
        try {
            Optional<String> optional = Optional.empty();
            String value = optional.get(); // Throws NoSuchElementException!
            System.out.println("This won't print: " + value);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getClass().getSimpleName());
        }
        
        // ❌ BAD: Comparing Optional with equals()
        Optional<String> opt1 = Optional.of("test");
        Optional<String> opt2 = Optional.of("test");
        System.out.println("\\n❌ optional1.equals(optional2): " + opt1.equals(opt2) + " (works but not idiomatic)");
        
        // ✅ GOOD: Proper Optional usage
        System.out.println("\\n✅ Good Optional usage:");
        
        Optional<String> optional = findUserName("123");
        
        // Method 1: isPresent() + get()
        if (optional.isPresent()) {
            System.out.println("User found: " + optional.get());
        } else {
            System.out.println("User not found");
        }
        
        // Method 2: orElse()
        String userName = optional.orElse("Anonymous");
        System.out.println("User name: " + userName);
        
        // Method 3: ifPresent()
        optional.ifPresent(name -> System.out.println("Hello, " + name + "!"));
        
        // Method 4: map() and orElse()
        String greeting = optional
                .map(name -> "Hello, " + name.toUpperCase() + "!")
                .orElse("Hello, Anonymous!");
        System.out.println("Greeting: " + greeting);
        
        System.out.println();
    }
    
    private static Optional<String> findUserName(String userId) {
        // Simulate database lookup
        return "123".equals(userId) ? Optional.of("John Doe") : Optional.empty();
    }
    
    private static void demonstrateFloatingPointGotcha() {
        System.out.println("5. Floating Point Arithmetic Gotcha:");
        
        // ❌ GOTCHA: Floating point precision
        double result1 = 0.1 + 0.2;
        System.out.println("0.1 + 0.2 = " + result1);
        System.out.println("0.1 + 0.2 == 0.3: " + (result1 == 0.3) + " (precision issue!)");
        
        // Accumulation error
        double sum = 0.0;
        for (int i = 0; i < 10; i++) {
            sum += 0.1;
        }
        System.out.println("\\nAdding 0.1 ten times: " + sum);
        System.out.println("sum == 1.0: " + (sum == 1.0) + " (accumulation error!)");
        
        // ✅ SOLUTIONS:
        System.out.println("\\n✅ Solutions:");
        
        // Solution 1: Use epsilon for comparison
        double epsilon = 1e-10;
        boolean isEqual = Math.abs(result1 - 0.3) < epsilon;
        System.out.println("Using epsilon comparison: " + isEqual);
        
        // Solution 2: Use BigDecimal for precise decimal arithmetic
        java.math.BigDecimal bd1 = new java.math.BigDecimal("0.1");
        java.math.BigDecimal bd2 = new java.math.BigDecimal("0.2");
        java.math.BigDecimal bd3 = new java.math.BigDecimal("0.3");
        java.math.BigDecimal bdResult = bd1.add(bd2);
        System.out.println("BigDecimal: 0.1 + 0.2 = " + bdResult);
        System.out.println("BigDecimal equals 0.3: " + bdResult.equals(bd3));
        
        System.out.println("\\n💡 TIP: Use BigDecimal for financial calculations!");
        System.out.println();
    }
    
    private static void demonstrateDateTimeGotcha() {
        System.out.println("6. Date/Time Gotcha (Legacy API):");
        
        // ❌ LEGACY: java.util.Date issues
        @SuppressWarnings("deprecation")
        java.util.Date oldDate = new java.util.Date(2024, 0, 1); // Year 3924, not 2024!
        System.out.println("new Date(2024, 0, 1): " + oldDate + " (year is 1900-based!)");
        
        // Month is 0-based in Calendar
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(2024, 0, 1); // January 1, 2024 (month 0 = January)
        System.out.println("Calendar January (month 0): " + calendar.getTime());
        
        // ✅ MODERN: java.time API (Java 8+)
        System.out.println("\\n✅ Modern java.time API:");
        
        java.time.LocalDate localDate = java.time.LocalDate.of(2024, 1, 1);
        System.out.println("LocalDate.of(2024, 1, 1): " + localDate);
        
        java.time.LocalDateTime dateTime = java.time.LocalDateTime.of(2024, 1, 1, 12, 30);
        System.out.println("LocalDateTime: " + dateTime);
        
        // Time zones
        java.time.ZonedDateTime zonedDateTime = dateTime.atZone(java.time.ZoneId.of("UTC"));
        System.out.println("ZonedDateTime (UTC): " + zonedDateTime);
        
        System.out.println("\\n💡 TIP: Always use java.time API, avoid legacy Date/Calendar");
        System.out.println();
    }
    
    private static void demonstrateCollectionGotchas() {
        System.out.println("7. Collection Gotchas:");
        
        // ❌ GOTCHA: ConcurrentModificationException
        System.out.println("ConcurrentModificationException demo:");
        java.util.List<String> list = new java.util.ArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        
        try {
            for (String item : list) {
                if ("b".equals(item)) {
                    list.remove(item); // Throws ConcurrentModificationException!
                }
            }
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("❌ ConcurrentModificationException caught");
        }
        
        // ✅ SOLUTION: Use Iterator.remove() or removeIf()
        list = new java.util.ArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        
        // Method 1: Iterator
        java.util.Iterator<String> iterator = list.iterator();
        while (iterator.hasNext()) {
            String item = iterator.next();
            if ("b".equals(item)) {
                iterator.remove(); // Safe removal
            }
        }
        System.out.println("After iterator removal: " + list);
        
        // Method 2: removeIf (Java 8+)
        list = new java.util.ArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.removeIf(item -> "b".equals(item));
        System.out.println("After removeIf: " + list);
        
        // ❌ GOTCHA: Arrays.asList() returns fixed-size list
        System.out.println("\\nArrays.asList() gotcha:");
        java.util.List<String> fixedList = java.util.Arrays.asList("x", "y", "z");
        try {
            fixedList.add("w"); // Throws UnsupportedOperationException!
        } catch (UnsupportedOperationException e) {
            System.out.println("❌ Cannot add to Arrays.asList() result");
        }
        
        // ✅ SOLUTION: Create mutable copy
        java.util.List<String> mutableList = new java.util.ArrayList<>(java.util.Arrays.asList("x", "y", "z"));
        mutableList.add("w");
        System.out.println("Mutable copy: " + mutableList);
        
        System.out.println();
    }
    
    private static void printDangerousMistakes() {
        System.out.println("💣 DANGEROUS MISTAKES TO AVOID:");
        System.out.println();
        
        System.out.println("| Mistake | Problem | Fix |");
        System.out.println("|---------|---------|-----|");
        System.out.println("| Logging secrets in stack traces | Sensitive info leak | Mask values in logs |");
        System.out.println("| Default-allow CORS or CSRF | Security breach | Lock down origins |");
        System.out.println("| Using equals() on Optional | Doesn't behave as expected | Use optional.isPresent() or optional.map() |");
        System.out.println("| Mixing == with .equals() | Logical bugs | Always use .equals() for object comparison |");
        System.out.println("| Using replaceAll() for literals | Regex interpretation | Use replace() for literal strings |");
        System.out.println("| Autoboxing null values | NullPointerException | Check for null before unboxing |");
        System.out.println("| Float comparison with == | Precision errors | Use epsilon or BigDecimal |");
        System.out.println("| Modifying collection while iterating | ConcurrentModificationException | Use Iterator.remove() or removeIf() |");
        System.out.println("| Using legacy Date/Calendar | Many issues | Use java.time API |");
        System.out.println("| String concatenation in loops | Performance issue | Use StringBuilder |");
        
        System.out.println("\\n🛡️ SECURITY REMINDERS:");
        System.out.println("  - Never log passwords, tokens, or API keys");
        System.out.println("  - Validate all inputs");
        System.out.println("  - Use HTTPS for all communications");
        System.out.println("  - Keep dependencies updated");
        System.out.println("  - Use static analysis tools (SpotBugs, SonarQube)");
        
        System.out.println("\\n⚡ PERFORMANCE REMINDERS:");
        System.out.println("  - Profile before optimizing");
        System.out.println("  - Use appropriate data structures");
        System.out.println("  - Avoid premature optimization");
        System.out.println("  - Monitor garbage collection");
        System.out.println("  - Use connection pooling for databases");
    }
}
