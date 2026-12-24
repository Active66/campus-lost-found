@echo off
cd /d "%~dp0"

rem 自动探测 JDK：优先使用系统已配置的 JAVA_HOME，否则回退到 PATH 中的 java。
rem Spring Boot 3.3 要求 Java 17+，本机安装 JDK 17 及以上即可运行。
set "JAVA=java"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
)

"%JAVA%" -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Java。请安装 JDK 17 或更高版本，并确保 java 命令在 PATH 中。
    pause
    exit /b 1
)

if not exist "target\campus-lost-found-1.0.0.jar" (
    echo [1/2] 正在使用 Maven 打包项目...
    call mvn -q -DskipTests package
    if errorlevel 1 (
        echo [错误] Maven 打包失败，请检查 Maven 与 JDK 配置。
        pause
        exit /b 1
    )
)

echo [2/2] 启动服务：http://localhost:8080/items
echo 按 Ctrl+C 可停止服务。
"%JAVA%" -jar "target\campus-lost-found-1.0.0.jar"
pause
