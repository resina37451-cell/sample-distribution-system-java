# Instalação - Sistema de Distribuição de Amostras (Java)

## Requisitos
- Java 21 ou superior
- Maven 3.6 ou superior

## Instalação Rápida

### 1. Instalar Java (se necessário)
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-21-jdk

# Verificar instalação
java --version
```

### 2. Instalar Maven (se necessário)
```bash
# Ubuntu/Debian  
sudo apt install maven

# Verificar instalação
mvn --version
```

### 3. Executar o Sistema

#### Versão Web
```bash
chmod +x run-web.sh
./run-web.sh
```
Acesse: http://localhost:5000

#### Versão Desktop (GUI)
```bash
chmod +x run-gui.sh  
./run-gui.sh
```

### 4. Build Manual (Opcional)
```bash
# Compilar
mvn clean compile

# Executar web
mvn spring-boot:run

# Executar GUI
mvn exec:java -Dexec.mainClass="com.sampledistribution.gui.DesktopApplication"

# Criar JAR executável
mvn clean package
java -jar target/sample-distribution-system-1.0.2.jar
```

## Funcionalidades
- ✅ Inicializar experimentos com amostras customizadas
- ✅ Redistribuir grupos em subgrupos (até 4 estágios)  
- ✅ Exportar distribuições como arquivo texto
- ✅ Interface web responsiva
- ✅ Aplicação desktop nativa

## Solução de Problemas
- **Maven não encontrado**: Instale com `sudo apt install maven`
- **Java não encontrado**: Instale com `sudo apt install openjdk-21-jdk`  
- **Porta 5000 ocupada**: Mude a porta em `application.properties`