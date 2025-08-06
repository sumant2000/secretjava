package security;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * Demonstrates secure secrets handling practices
 * Run with: java security.SecureSecretsHandling
 */
public class SecureSecretsHandling {
    
    public static void main(String[] args) {
        System.out.println("=== Secure Secrets Handling Demo ===\n");
        
        // 1. Avoid System.getenv() for secrets (demonstration only)
        demonstrateEnvironmentVariableRisk();
        
        // 2. Read secrets from files (Kubernetes secrets pattern)
        demonstrateFileBasedSecrets();
        
        // 3. Use SecureRandom properly
        demonstrateSecureRandom();
        
        // 4. Secure memory handling for passwords
        demonstrateSecurePasswordHandling();
    }
    
    private static void demonstrateEnvironmentVariableRisk() {
        System.out.println("1. Environment Variable Risk:");
        System.out.println("❌ BAD: String secret = System.getenv(\"SECRET_KEY\");");
        System.out.println("   - Visible in process list (ps aux)");
        System.out.println("   - Stored in shell history");
        System.out.println("   - Accessible via /proc/<pid>/environ\n");
        
        // Simulate reading an environment variable (if exists)
        String envVar = System.getenv("DEMO_SECRET");
        if (envVar != null) {
            System.out.println("Found DEMO_SECRET: " + "*".repeat(envVar.length()));
        } else {
            System.out.println("No DEMO_SECRET environment variable found (which is good!)");
        }
        System.out.println();
    }
    
    private static void demonstrateFileBasedSecrets() {
        System.out.println("2. File-based Secrets (Kubernetes pattern):");
        
        // Create a sample secret file
        Path secretFile = Paths.get("secret.txt");
        try {
            Files.write(secretFile, "my-super-secret-key".getBytes());
            
            // Read secret from file
            byte[] secretBytes = Files.readAllBytes(secretFile);
            String secret = new String(secretBytes).trim();
            
            System.out.println("✅ GOOD: Reading secret from file");
            System.out.println("Secret length: " + secret.length());
            System.out.println("Secret (masked): " + "*".repeat(secret.length()));
            
            // Clear the secret from memory
            Arrays.fill(secretBytes, (byte) 0);
            
            // Clean up
            Files.deleteIfExists(secretFile);
            
        } catch (IOException e) {
            System.err.println("Error handling secret file: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void demonstrateSecureRandom() {
        System.out.println("3. Secure Random Generation:");
        
        try {
            // ❌ BAD: new Random() - not cryptographically secure
            System.out.println("❌ BAD: new Random() - predictable for security");
            
            // ✅ GOOD: SecureRandom for security-sensitive operations
            SecureRandom secureRandom = SecureRandom.getInstanceStrong();
            
            // Generate secure random bytes
            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);
            
            System.out.println("✅ GOOD: SecureRandom.getInstanceStrong()");
            System.out.println("Generated " + randomBytes.length + " secure random bytes");
            
            // Generate secure random token
            StringBuilder token = new StringBuilder();
            String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
            for (int i = 0; i < 16; i++) {
                token.append(chars.charAt(secureRandom.nextInt(chars.length())));
            }
            System.out.println("Secure token: " + token.toString());
            
        } catch (Exception e) {
            System.err.println("Error with SecureRandom: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void demonstrateSecurePasswordHandling() {
        System.out.println("4. Secure Password Handling:");
        
        // Simulate password as char array (from Console.readPassword())
        char[] password = "mySecretPassword123".toCharArray();
        
        System.out.println("✅ GOOD: Using char[] for passwords");
        System.out.println("Password length: " + password.length);
        
        // Process password (hash it, validate it, etc.)
        boolean isValid = validatePassword(password);
        System.out.println("Password validation: " + (isValid ? "PASSED" : "FAILED"));
        
        // ✅ CRITICAL: Clear password from memory immediately
        Arrays.fill(password, '\0');
        System.out.println("✅ Password cleared from memory");
        
        System.out.println("\n❌ BAD: String password = \"secret\"; // Stays in memory until GC");
        System.out.println("✅ GOOD: char[] password + Arrays.fill() after use");
    }
    
    private static boolean validatePassword(char[] password) {
        // Simple validation: check length and complexity
        if (password.length < 8) return false;
        
        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (char c : password) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        
        return hasUpper && hasLower && hasDigit;
    }
}
