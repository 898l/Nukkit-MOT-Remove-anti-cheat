#!/bin/sh
# Nukkit-MOT 无政府服启动脚本（崩溃自动重启，Ctrl+C 两次可退出循环）
cd "$(dirname "$0")" || exit 1
while true; do
  java -Xms2G -Xmx4G -jar Nukkit-MOT-SNAPSHOT.jar
  echo "Server stopped. Restarting in 5 seconds... (Ctrl+C to cancel)"
  sleep 5
done
