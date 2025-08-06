#!/bin/bash

# Compile all Java examples

echo "🔨 Compiling Secret Java Examples..."
echo "=================================="

# Create output directory
mkdir -p classes

# Compile all Java files
find src -name "*.java" -type f | while read file; do
    echo "Compiling: $file"
done

javac -d classes src/**/*.java

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Compilation successful!"
    echo "📁 Compiled classes are in the 'classes' directory"
    echo ""
    echo "To run examples:"
    echo "  ./run.sh <package.ClassName>"
    echo ""
    echo "Examples:"
    echo "  ./run.sh security.SecureSecretsHandling"
    echo "  ./run.sh performance.GCAndWarmupDemo"
    echo "  ./run.sh language.ModernLanguageFeatures"
    echo "  ./run.sh testing.DebuggingDemo"
    echo "  ./run.sh microservices.MicroservicesDemo"
    echo "  ./run.sh concurrency.ModernConcurrencyDemo"
    echo "  ./run.sh gotchas.JavaGotchasDemo"
else
    echo ""
    echo "❌ Compilation failed!"
    echo "Please check the error messages above."
    exit 1
fi
