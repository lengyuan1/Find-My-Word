# Construit l'App Bundle (.aab) exige par Google Play, sans Gradle :
# aapt2 --proto-format + javac + d8 + bundletool + jarsigner.
# Usage : powershell -ExecutionPolicy Bypass -File build-aab.ps1
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$sdk     = if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT }
           elseif ($env:ANDROID_HOME) { $env:ANDROID_HOME }
           else { 'C:\AndroidSdk' }
$java    = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin' } else { 'C:\Program Files\Java\jdk-21\bin' }
$bt      = Join-Path $sdk 'build-tools\36.0.0'
$android = Join-Path $sdk 'platforms\android-36\android.jar'
$racine  = Split-Path -Parent $MyInvocation.MyCommand.Path
$build   = Join-Path $racine 'build-aab'
$dist    = Join-Path $racine 'dist'
$tool    = Join-Path (Split-Path -Parent $racine) 'tools\bundletool.jar'

Write-Host '1/8 nettoyage'
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path $build, $dist,
    (Join-Path $build 'classes'), (Join-Path $build 'gen'), (Join-Path $build 'dex'),
    (Join-Path $build 'module\manifest'), (Join-Path $build 'module\dex') | Out-Null

Write-Host '2/8 ressources (binaire)'
& (Join-Path $bt 'aapt2.exe') compile --dir (Join-Path $racine 'res') -o (Join-Path $build 'res.zip')
if ($LASTEXITCODE -ne 0) { throw 'aapt2 compile a echoue' }

Write-Host '3/8 ressources (proto) + manifeste'
& (Join-Path $bt 'aapt2.exe') link --proto-format -o (Join-Path $build 'proto.apk') -I $android `
    --manifest (Join-Path $racine 'AndroidManifest.xml') `
    -A (Join-Path $racine 'assets') `
    --java (Join-Path $build 'gen') `
    --min-sdk-version 24 --target-sdk-version 36 `
    --version-code 25 --version-name '2.0.3' `
    (Join-Path $build 'res.zip')
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link --proto-format a echoue' }

Write-Host '4/8 Java'
$sources = Get-ChildItem -Recurse -File (Join-Path $racine 'src') -Filter *.java | ForEach-Object { $_.FullName }
& (Join-Path $java 'javac.exe') --release 8 -encoding UTF-8 -nowarn `
    -classpath $android -d (Join-Path $build 'classes') $sources
if ($LASTEXITCODE -ne 0) { throw 'javac a echoue' }

Write-Host '5/8 dex'
$classes = Get-ChildItem -Recurse -File (Join-Path $build 'classes') -Filter *.class | ForEach-Object { $_.FullName }
& (Join-Path $bt 'd8.bat') --release --min-api 24 --lib $android `
    --output (Join-Path $build 'dex') $classes
if ($LASTEXITCODE -ne 0) { throw 'd8 a echoue' }

Write-Host '6/8 module base'
$module = Join-Path $build 'module'
[System.IO.Compression.ZipFile]::ExtractToDirectory((Join-Path $build 'proto.apk'), (Join-Path $build 'proto'))
Copy-Item (Join-Path $build 'proto\AndroidManifest.xml') (Join-Path $module 'manifest\AndroidManifest.xml') -Force
Copy-Item (Join-Path $build 'proto\resources.pb') (Join-Path $module 'resources.pb') -Force
Copy-Item -Recurse -Force (Join-Path $build 'proto\res') (Join-Path $module 'res')
if (Test-Path (Join-Path $build 'proto\assets')) {
    Copy-Item -Recurse -Force (Join-Path $build 'proto\assets') (Join-Path $module 'assets')
}
Copy-Item (Join-Path $build 'dex\classes.dex') (Join-Path $module 'dex\classes.dex') -Force

$zipModule = Join-Path $build 'base.zip'
if (Test-Path $zipModule) { Remove-Item -Force $zipModule }
$archive = [System.IO.Compression.ZipFile]::Open($zipModule, 'Create')
foreach ($dossier in @('manifest', 'dex', 'res', 'assets')) {
    $chemin = Join-Path $module $dossier
    if (-not (Test-Path $chemin)) { continue }
    foreach ($f in Get-ChildItem -Recurse -File $chemin) {
        $rel = $f.FullName.Substring($module.Length + 1).Replace('\', '/')
        $entree = $archive.CreateEntry($rel, [System.IO.Compression.CompressionLevel]::Optimal)
        $flux = $entree.Open()
        $src = [System.IO.File]::OpenRead($f.FullName)
        $src.CopyTo($flux)
        $src.Dispose()
        $flux.Dispose()
    }
}
$entree = $archive.CreateEntry('resources.pb', [System.IO.Compression.CompressionLevel]::Optimal)
$flux = $entree.Open()
$src = [System.IO.File]::OpenRead((Join-Path $module 'resources.pb'))
$src.CopyTo($flux)
$src.Dispose()
$flux.Dispose()
$archive.Dispose()

Write-Host '7/8 bundletool'
$aab = Join-Path $dist 'FindMyWord-Android.aab'
if (Test-Path $aab) { Remove-Item -Force $aab }
& (Join-Path $java 'java.exe') -jar $tool build-bundle --modules=$zipModule --output=$aab
if ($LASTEXITCODE -ne 0) { throw 'bundletool build-bundle a echoue' }

Write-Host '8/8 signature'
$ks = Join-Path $racine 'findmyword.jks'
& (Join-Path $java 'jarsigner.exe') -keystore $ks -storepass findmyword -keypass findmyword `
    -sigalg SHA256withRSA -digestalg SHA-256 $aab findmyword | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'jarsigner a echoue' }
& (Join-Path $java 'jarsigner.exe') -verify $aab | Select-Object -First 1

& (Join-Path $java 'java.exe') -jar $tool validate --bundle=$aab
$taille = [math]::Round((Get-Item $aab).Length / 1KB, 1)
Write-Host "AAB pret : $aab ($taille Ko)"
