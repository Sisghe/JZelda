param([switch]$Test, [switch]$Javadoc)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
Push-Location -LiteralPath $projectRoot
try {
    # Compila in una cartella nuova: vecchie classi rinominate non possono mascherare errori.
    $stagePath = Join-Path $projectRoot ('build/compile-' + [Guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Force -Path $stagePath | Out-Null
    $applicationSources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
    & javac -encoding UTF-8 --release 11 -d $stagePath $applicationSources
    if ($LASTEXITCODE -ne 0) { throw 'Compilazione applicativa fallita.' }
    if ($Test) {
        $testSources = @(Get-ChildItem test -Filter '*.java' | ForEach-Object FullName)
        & javac -encoding UTF-8 --release 11 -cp $stagePath -d $stagePath $testSources
        if ($LASTEXITCODE -ne 0) { throw 'Compilazione test fallita.' }
        & java '-Djava.awt.headless=true' -cp $stagePath GameRegressionTest final
        if ($LASTEXITCODE -ne 0) { throw 'Regressione fallita.' }
        & java -cp $stagePath StartupSmokeTest
        if ($LASTEXITCODE -ne 0) { throw 'Avvio della finestra fallito.' }
    }
    if ($Javadoc) {
        & javadoc -quiet -private -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 --release 11 '-Xdoclint:all,-missing' -d javadoc $applicationSources
        if ($LASTEXITCODE -ne 0) { throw 'Generazione Javadoc fallita.' }
    }
    $binaryPath = [IO.Path]::GetFullPath((Join-Path $projectRoot 'bin'))
    if ($binaryPath -ne (Join-Path $projectRoot 'bin')) { throw 'Percorso bin non valido.' }
    if (Test-Path -LiteralPath $binaryPath) { Remove-Item -LiteralPath $binaryPath -Recurse -Force }
    New-Item -ItemType Directory -Path $binaryPath | Out-Null
    Copy-Item -Path (Join-Path $stagePath '*') -Destination $binaryPath -Recurse
    Write-Output 'Compilazione completata. Avvio: java -cp bin JZelda'
} finally {
    Pop-Location
}
