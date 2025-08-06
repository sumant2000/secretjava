#!/bin/bash

# Run all examples in sequence

echo "🚀 Running All Secret Java Examples"
echo "===================================="

# Array of all examples with descriptions
declare -a examples=(
    "security.SecureSecretsHandling:Security & Secrets Handling"
    "performance.GCAndWarmupDemo:Performance & GC Examples"
    "language.ModernLanguageFeatures:Modern Language Features"
    "testing.DebuggingDemo:Testing & Debugging Tools"
    "microservices.MicroservicesDemo:Microservices & Docker Practices"
    "concurrency.ModernConcurrencyDemo:Modern Concurrency Features"
    "gotchas.JavaGotchasDemo:Common Gotchas & Mistakes"
)

# Check if classes directory exists
if [ ! -d "classes" ]; then
    echo "❌ Classes directory not found. Running compilation first..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "❌ Compilation failed. Exiting."
        exit 1
    fi
    echo ""
fi

# Run each example
for example in "${examples[@]}"; do
    IFS=':' read -r class_name description <<< "$example"
    
    echo "📋 [$description]"
    echo "   Running: $class_name"
    echo "   ----------------------------------------"
    
    # Run the example with timeout
    timeout 30s ./run.sh "$class_name"
    exit_code=$?
    
    if [ $exit_code -eq 124 ]; then
        echo "⏰ Example timed out after 30 seconds"
    elif [ $exit_code -ne 0 ]; then
        echo "❌ Example failed with exit code: $exit_code"
    fi
    
    echo ""
    echo "   ========================================="
    echo ""
    
    # Brief pause between examples
    sleep 1
done

echo "🎉 All examples completed!"
echo ""
echo "📚 What you learned:"
echo "  ✅ Security best practices for secrets handling"
echo "  ✅ JVM performance tuning and GC behavior"
echo "  ✅ Modern Java language features (Java 10-21)"
echo "  ✅ Advanced debugging and monitoring techniques"
echo "  ✅ Microservices and containerization best practices"
echo "  ✅ Modern concurrency patterns and virtual threads"
echo "  ✅ Common Java gotchas and how to avoid them"
echo ""
echo "💡 Next steps:"
echo "  - Try running individual examples with different JVM options"
echo "  - Experiment with the code in your own projects"
echo "  - Read the README.md for more advanced usage patterns"
echo "  - Set up monitoring in your production applications"
