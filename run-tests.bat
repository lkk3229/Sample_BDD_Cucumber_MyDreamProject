@echo off
setlocal

if "%~1"=="" (
  set TAGS=@smoke
) else (
  set TAGS=%~1
)

echo Running Dream Portal BDD suite with tags: %TAGS%
call mvn clean test -Dcucumber.filter.tags="%TAGS%"

endlocal
