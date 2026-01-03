$files = Get-ChildItem -Recurse -Filter *.java src\main\java
$slashedFiles = $files.FullName | ForEach-Object { $_ -replace '\\', '/' }
$slashedFiles | Out-File -FilePath sources.txt -Encoding ascii
