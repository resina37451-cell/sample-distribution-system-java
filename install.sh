#!/bin/bash
# Script de instalação automática para Sistema de Distribuição de Amostras

echo "================================================"
echo "  Sistema de Distribuição de Amostras - Java"
echo "            Script de Instalação"
echo "================================================"

# Verificar se Java está instalado
if ! command -v java &> /dev/null; then
    echo "❌ Java não encontrado. Instalando..."
    sudo apt update
    sudo apt install -y openjdk-21-jdk
    
    if [ $? -eq 0 ]; then
        echo "✅ Java instalado com sucesso!"
    else
        echo "❌ Falha na instalação do Java"
        exit 1
    fi
else
    echo "✅ Java já está instalado"
fi

# Verificar se Maven está instalado  
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven não encontrado. Instalando..."
    sudo apt install -y maven
    
    if [ $? -eq 0 ]; then
        echo "✅ Maven instalado com sucesso!"
    else
        echo "❌ Falha na instalação do Maven"
        exit 1
    fi
else
    echo "✅ Maven já está instalado"
fi

# Tornar scripts executáveis
chmod +x run-web.sh
chmod +x run-gui.sh

echo ""
echo "🎉 Instalação concluída!"
echo ""
echo "Para executar o sistema:"
echo "  Versão Web:     ./run-web.sh"
echo "  Versão Desktop: ./run-gui.sh"
echo ""