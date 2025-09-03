$SRC_DIR = "src"
$BIN_DIR = "bin"
$PACKAGE = "wima2025_exhibit"
$MAIN_CLASS = "$PACKAGE.Main"
$JAR_FILE = "WimaApp.jar"
$JAVA_VERSION = "8"

# Clean
if (Test-Path $BIN_DIR) { Remove-Item $BIN_DIR -Recurse -Force }
if (Test-Path $JAR_FILE) { Remove-Item $JAR_FILE -Force }
New-Item -ItemType Directory -Path $BIN_DIR | Out-Null

# Compile Java files
javac -d $BIN_DIR -source $JAVA_VERSION -target $JAVA_VERSION "$SRC_DIR\$PACKAGE\*.java"
if ($LASTEXITCODE -ne 0) { exit 1 }

# Copy non-Java resources
Get-ChildItem "$SRC_DIR\$PACKAGE" -Recurse | Where-Object { $_.Extension -ne ".java" } | ForEach-Object {
  $dest = $_.FullName.Replace("$SRC_DIR\$PACKAGE", "$BIN_DIR\$PACKAGE")
  $destDir = Split-Path $dest
  if (!(Test-Path $destDir)) { New-Item -ItemType Directory -Path $destDir -Force | Out-Null }
  Copy-Item $_.FullName -Destination $dest -Force
}

# Create manifest
"Main-Class: $MAIN_CLASS" | Set-Content manifest.txt
"" | Add-Content manifest.txt

# Build jar
jar cfm $JAR_FILE manifest.txt -C $BIN_DIR .

# Clean up
Remove-Item manifest.txt -Force
