#!/bin/bash
# Script build NeltraCrateCore
# Yêu cầu: Java 21+, Maven 3.8+

echo "=== Building NeltraCrateCore ==="
mvn clean package -q

if [ $? -eq 0 ]; then
    echo "✅ Build thành công!"
    echo "📦 File JAR: target/NeltraCrateCore.jar"
    echo "👉 Copy vào thư mục plugins/ của Folia/Paper server"
else
    echo "❌ Build thất bại! Kiểm tra lỗi ở trên."
fi
