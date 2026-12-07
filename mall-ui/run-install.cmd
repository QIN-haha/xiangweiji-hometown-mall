@echo off
set NODE_EXE=C:\Program Files\WindowsApps\OpenAI.CodexPrimaryRuntime.v26-1123-915-0_26.1123.915.0_x64__3k8sg7r9htsxt\dependencies\node\bin\node.exe
set PNPM=C:\Program Files\WindowsApps\OpenAI.CodexPrimaryRuntime.v26-1123-915-0_26.1123.915.0_x64__3k8sg7r9htsxt\dependencies\node\node_modules\pnpm\bin\pnpm.cjs
"%NODE_EXE%" "%PNPM%" install --registry=https://registry.npmjs.org --fetch-timeout=600000 --network-concurrency=8 > install2.log 2>&1
echo DONE_EXIT_%ERRORLEVEL% >> install2.log

