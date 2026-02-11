#!/bin/bash
# ─── Compilar el proyecto ───
# Ejecutar desde la carpeta SistemaMatriculacion/

mkdir -p bin
javac -d bin -sourcepath src $(find src -name "*.java")

if [ $? -eq 0 ]; then
    echo "✓ Compilación exitosa. Archivos .class en bin/"
    echo ""
    echo "  Para ejecutar:"
    echo "      java -cp bin Main"
else
    echo "✗ Hay errores de compilación."
fi
