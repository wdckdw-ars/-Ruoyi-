@echo off
chcp 65001 >nul
echo 正在启动 Nacos...
cd /d D:\nacos\bin
start cmd /k ".\startup.cmd -m standalone"

echo 正在启动 Redis...
cd /d D:\Redis
start cmd /k ".\redis-server.exe .\redis.windows.conf"

echo 启动完成！两个服务已分别在新窗口运行
pause