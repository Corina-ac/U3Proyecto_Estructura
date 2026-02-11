#!/bin/bash
# ─── Ejecutar el proyecto ───
# Asegúrate de compilar primero con: ./compile.sh

if [ ! -d "bin" ] || [ -z "$(find bin -name '*.class' 2>/dev/null)" ]; then
    echo "No hay archivos compilados. Ejecuta primero: ./compile.sh"
    exit 1
fi

java -cp bin Main
