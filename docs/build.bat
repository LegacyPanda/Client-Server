@ECHO OFF

CLS

SETLOCAL ENABLEDELAYEDEXPANSION

ECHO ~~~ SET JAVA VARIABLES ~~~
SET JAVA_HOME=C:\sdk-21
SET PATH=%JAVA_HOME%\bin;%PATH%

ECHO ~~~ SET JAVAFX VARIABLES ~~~
SET JAVAFX_HOME=C:\javafx-sdk-21
SET JAVAFX_MODULES=javafx.base,javafx.controls,javafx.fxml,javafx.graphics,javafx.media
SET JAVAFX_ARGS=--module-path "%JAVAFX_HOME%\lib" --add-modules=%JAVAFX_MODULES%

ECHO ~~~ SET VARIABLES ~~~
SET src=..\src
SET docs=..\docs
SET bin=..\bin
SET data=..\data
SET javaDoc=%docs%\javaDoc

ECHO ~~~ CLEAN ~~~
IF EXIST %bin% (
  DEL /S /Q "%bin%\*" > nul 2>&1
  RMDIR /S /Q %bin% > nul 2>&1
)
MKDIR %bin%
IF EXIST %javaDoc% (
  DEL /S /Q "%javaDoc%\*" > nul 2>&1
  RMDIR /S /Q %javaDoc% > nul 2>&1
)
MKDIR %javaDoc%

ECHO ~~~ COMPILE ~~~
:COMPILE
javac %JAVAFX_ARGS% -d %bin% ^
  %src%\legecy\panda\client\*.java ^
  %src%\legecy\panda\server\*.java
IF ERRORLEVEL 1 (
  ECHO ~~~ FAILED COMPILATION ~~~
  PAUSE
  EXIT /b 1
)

ECHO ~~~ JAVADOC ~~~
:JAVADOC
javadoc %JAVAFX_ARGS% -sourcepath "%src%" -d "%javaDoc%" ^
-subpackages legecy.panda.client ^
legecy.panda.server
IF ERRORLEVEL 1 (
  ECHO ~~~ FAILED JAVADOC ~~~
  PAUSE
  EXIT /b 1
)

ECHO ~~~ RUN ~~~
:RUN
ECHO ~~~ RUN SERVER ~~~
START "Server" java %JAVAFX_ARGS% -cp %bin% legecy.panda.server.Server

ECHO ~~~ RUN CLIENT ~~~
START "Client" java %JAVAFX_ARGS% -cp %bin% legecy.panda.client.Client

GOTO END

:ERROR
ECHO ~~~ FAILED RUNNING ~~~

CD %docs%

ECHO ~~~ END ~~~

PAUSE