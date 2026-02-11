#!/bin/bash
# Script de prueba del Sistema de Matriculación

echo "════════════════════════════════════════════════════════════"
echo "  PRUEBA DEL SISTEMA DE MATRICULACIÓN"
echo "════════════════════════════════════════════════════════════"
echo ""

# 1. Compilar
echo "1️⃣  Compilando el proyecto..."
javac -d bin -sourcepath src src/Main.java 2>&1
if [ $? -eq 0 ]; then
    echo "   ✅ Compilación exitosa"
else
    echo "   ❌ Error de compilación"
    exit 1
fi
echo ""

# 2. Verificar clases compiladas
echo "2️⃣  Verificando clases compiladas..."
find bin -name "*.class" | wc -l
echo "   clases encontradas"
echo ""

# 3. Ejecutar
echo "3️⃣  Ejecutando la aplicación..."
echo "   Abre la ventana de la aplicación."
echo "   Pasos para probar:"
echo "     • Tab 'Malla Curricular': Ver 2 arrastres (INF101, FIS201)"
echo "     • Tab 'Simulación': Clic en INICIAR"
echo "     • Espera 5-10 segundos"
echo "     • Tab 'Resultados': Ver materias asignadas"
echo ""

java -cp bin Main
