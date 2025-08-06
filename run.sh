#!/bin/bash

# Run a specific Java example

if [ $# -eq 0 ]; then
    echo "Usage: $0 <package.ClassName>"
    echo ""
    echo "Available examples:"
    echo "  security.SecureSecretsHandling     - Security & secrets handling"
    echo "  performance.GCAndWarmupDemo       - Performance & GC examples"
    echo "  language.ModernLanguageFeatures   - Modern Java language features"
    echo "  testing.DebuggingDemo             - Testing & debugging tools"
    echo "  microservices.MicroservicesDemo   - Microservices & Docker practices"
    echo "  concurrency.ModernConcurrencyDemo - Modern concurrency features"
    echo "  gotchas.JavaGotchasDemo           - Common gotchas & mistakes"
    echo ""
    echo "Example: $0 security.SecureSecretsHandling"
    exit 1
fi

CLASS_NAME=$1

# Check if classes directory exists
if [ ! -d "classes" ]; then
    echo "❌ Classes directory not found. Please run ./compile.sh first."
    exit 1
fi

echo "🚀 Running: $CLASS_NAME"
echo "========================"

# Set JVM options for better output
JAVA_OPTS="-Dfile.encoding=UTF-8"

# Add specific options based on the class being run
case $CLASS_NAME in
    "performance.GCAndWarmupDemo")
        echo "💡 Tip: Try with different GC options:"
        echo "   ./run.sh $CLASS_NAME -XX:+UseZGC"
        echo "   ./run.sh $CLASS_NAME -XX:+UseShenandoahGC"
        echo "   ./run.sh $CLASS_NAME -XX:+UseG1GC"
        echo ""
        ;;
    "testing.DebuggingDemo")
        echo "💡 Tip: Try with JFR recording:"
        echo "   java -XX:StartFlightRecording=filename=recording.jfr,duration=60s -cp classes $CLASS_NAME"
        echo ""
        ;;
    "microservices.MicroservicesDemo")
        JAVA_OPTS="$JAVA_OPTS -Xmx512m"
        echo "💡 Using container-like JVM settings (-Xmx512m)"
        echo ""
        ;;
    "concurrency.ModernConcurrencyDemo")
        echo "💡 Note: Some features require Java 21+ (Virtual Threads)"
        echo ""
        ;;
esac

# Add any additional JVM arguments passed to the script
shift
ADDITIONAL_ARGS="$@"

if [ -n "$ADDITIONAL_ARGS" ]; then
    JAVA_OPTS="$JAVA_OPTS $ADDITIONAL_ARGS"
fi

# Run the Java class
java $JAVA_OPTS -cp classes $CLASS_NAME

echo ""
echo "✅ Execution completed!"
