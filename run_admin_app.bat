@echo off

REM 确保在项目根目录运行此脚本

REM 编译命令 (如果需要重新编译):
REM javac -source 8 -target 8 -encoding UTF-8 -d out src\main\java\com\movieticket\admin\ui\*.java src\main\java\com\movieticket\admin\model\*.java src\main\java\com\movieticket\admin\persistence\*.java

REM 运行应用程序 (Java 8 兼容)
java -cp out com.movieticket.admin.ui.AdminAppFrame

echo Application finished or encountered an error.
pause
