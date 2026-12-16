@echo off
rem Builds the widget with the toolchain locations used on this machine.
rem   build.cmd                 -> unit tests + debug APK
rem   build.cmd <gradle args>   -> any other Gradle task, e.g. build.cmd clean
rem The Gradle distribution and its caches live on drive D: to keep drive C: free.
setlocal
set "JAVA_HOME=C:\Program Files\Android\openjdk\jdk-21.0.8"
set "ANDROID_HOME=C:\Program Files (x86)\Android\android-sdk"
set "GRADLE_USER_HOME=D:\AndroidBuild\gradle-home"
if "%~1"=="" (
    call "%~dp0gradlew.bat" -p "%~dp0." testDebugUnitTest assembleDebug
) else (
    call "%~dp0gradlew.bat" -p "%~dp0." %*
)
endlocal & exit /b %ERRORLEVEL%
