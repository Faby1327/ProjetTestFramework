#!/bin/bash

# ==========================
# Variables
# ==========================
APP_NAME="test_framework"

SRC_DIR="src/main/java"
WEB_DIR="src/main/webapp"

BUILD_DIR="build"
LIB_DIR="lib"

TOMCAT_WEBAPPS="/opt/tomcat/webapps"

SERVLET_API_JAR="$LIB_DIR/servlet-api.jar"
FRAMEWORK_JAR="$LIB_DIR/Framework.jar"
GSON_JAR="$LIB_DIR/gson-2.10.1.jar"
POSTGRESQL_JAR="$LIB_DIR/postgresql-42.7.14.jar"

# ==========================
# Nettoyage
# ==========================
rm -rf "$BUILD_DIR"

mkdir -p "$BUILD_DIR/WEB-INF/classes"
mkdir -p "$BUILD_DIR/WEB-INF/lib"

# ==========================
# Compilation
# ==========================
find "$SRC_DIR" -name "*.java" > sources.txt

javac \
-parameters \
-cp "$SERVLET_API_JAR:$FRAMEWORK_JAR:$GSON_JAR:$POSTGRESQL_JAR" \
-d "$BUILD_DIR/WEB-INF/classes" \
@sources.txt

rm sources.txt

# ==========================
# Copie des fichiers Web
# ==========================
cp -r "$WEB_DIR/"* "$BUILD_DIR/"

# ==========================
# Copie des librairies
# ==========================
cp "$FRAMEWORK_JAR" "$BUILD_DIR/WEB-INF/lib/"
cp "$SERVLET_API_JAR" "$BUILD_DIR/WEB-INF/lib/"
cp "$GSON_JAR" "$BUILD_DIR/WEB-INF/lib/"
cp "$POSTGRESQL_JAR" "$BUILD_DIR/WEB-INF/lib/"

# ==========================
# Création du WAR
# ==========================
cd "$BUILD_DIR" || exit

jar -cvf "$APP_NAME.war" *

cd ..

# ==========================
# Déploiement
# ==========================
cp -f "$BUILD_DIR/$APP_NAME.war" "$TOMCAT_WEBAPPS/"

echo ""
echo "Déploiement terminé."
echo "WAR : $APP_NAME.war"
echo ""