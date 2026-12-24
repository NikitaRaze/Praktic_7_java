# Windows x64, JDK 21. Run from PowerShell after Maven Wrapper has been set up.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path Catalog) { throw 'Catalog already exists. Move the old image before rebuilding.' }
& .\mvnw.cmd clean package
if ($LASTEXITCODE) { throw 'Maven build failed' }
[xml]$pom = Get-Content pom.xml -Raw
$repo = Join-Path $HOME '.m2/repository'
$fx = $pom.project.properties.'javafx.version'
$inputDir = New-Item target/app-input -ItemType Directory
Copy-Item target/catalog-1.0.jar $inputDir
foreach ($dep in $pom.project.dependencies.dependency) {
    if ($dep.scope -eq 'test' -or $dep.groupId -eq 'org.openjfx') { continue }
    $group = $dep.groupId.Replace('.', '/')
    $id = $dep.artifactId
    $v = $dep.version
    Copy-Item "$repo/$group/$id/$v/$id-$v.jar" $inputDir
    if ($id -eq 'logback-classic') {
        Copy-Item "$repo/$group/logback-core/$v/logback-core-$v.jar" $inputDir
    }
}
foreach ($type in 'base','controls','graphics','fxml') {
    $id = "javafx-$type"
    Copy-Item "$repo/org/openjfx/$id/$fx/$id-$fx-win.jar" $inputDir
}
& "$env:JAVA_HOME/bin/jpackage.exe" --type app-image --name Catalog --dest . `
    --input target/app-input --main-jar catalog-1.0.jar --main-class ru.sfedu.catalog.Launcher
if ($LASTEXITCODE) { throw 'jpackage failed' }
