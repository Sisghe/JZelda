param([switch]$SkipChecks)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
Push-Location -LiteralPath $projectRoot
try {
    if (-not $SkipChecks) { & (Join-Path $PSScriptRoot 'build.ps1') -Test -Javadoc }
    New-Item -ItemType Directory -Force -Path dist | Out-Null
    $zipPath = Join-Path $projectRoot 'dist/JZelda-esame.zip'
    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    # L'archivio include i dati locali del giocatore; non viene inviato ad alcun servizio.
    $archiveStream = [IO.File]::Open($zipPath, [IO.FileMode]::Create)
    $archive = New-Object IO.Compression.ZipArchive($archiveStream, [IO.Compression.ZipArchiveMode]::Create)
    try {
        $included = @('src', 'test', 'resources', 'docs', 'javadoc', 'tools', '.settings')
        $files = @()
        foreach ($folder in $included) {
            $files += @(Get-ChildItem -LiteralPath $folder -Recurse -File | Where-Object { $_.FullName -notmatch '__pycache__' })
        }
        $files += @(Get-Item -LiteralPath '.project', '.classpath', '.gitignore', 'README.md')
        foreach ($file in $files) {
            $entryName = 'JZelda/' + $file.FullName.Substring($projectRoot.Length + 1).Replace('\', '/')
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $file.FullName, $entryName, [IO.Compression.CompressionLevel]::Optimal) | Out-Null
        }
    } finally {
        $archive.Dispose()
        $archiveStream.Dispose()
    }
    Write-Output $zipPath
} finally {
    Pop-Location
}
