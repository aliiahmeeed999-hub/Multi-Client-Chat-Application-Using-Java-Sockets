#!/bin/sh
# Builds both executable JARs and gathers them, with their settings files, in the artifacts folder.
set -e
cd "$(dirname "$0")/.."
command -v mvn >/dev/null 2>&1 || { echo "mvn was not found on PATH"; exit 1; }
mvn clean package
mkdir -p artifacts
cp TCPServer/target/TCPServer.jar TCPClient/target/TCPClient.jar artifacts/
cp TCPServer/src/main/resources/server.properties TCPClient/src/main/resources/client.properties artifacts/
echo "Done. Run from the artifacts folder: java -jar TCPServer.jar / java -jar TCPClient.jar localhost 3000"
