@echo off
setlocal
cd /d "%~dp0"

for %%m in (api-gateway ms-admin ms-contenidos ms-vinculacion) do (
  echo === %%m ===
  pushd %%m
  call mvnw.cmd -q -DskipTests package
  if errorlevel 1 (
    echo ERROR compilando %%m
    popd
    exit /b 1
  )
  popd
)

echo Build completo OK
