$ErrorActionPreference = 'Stop'
$app = Start-Process -FilePath powershell.exe -ArgumentList '-NoProfile -STA -File windows.ps1' -PassThru
try {
    $deadline = [DateTime]::UtcNow.AddSeconds(20)
    do {
        Start-Sleep -Milliseconds 300
        $app.Refresh()
    } until ($app.HasExited -or $app.MainWindowHandle -ne [IntPtr]::Zero -or [DateTime]::UtcNow -gt $deadline)
    if ($app.HasExited -or $app.MainWindowHandle -eq [IntPtr]::Zero) {
        throw 'A janela WinForms não abriu na sessão do runner.'
    }
    python "$env:LAB_ROOT/scripts/lab.py" capture windows "$env:LAB_EXPERIMENT" inicio --target $app.Id
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
} finally {
    if (-not $app.HasExited) { Stop-Process -Id $app.Id -ErrorAction SilentlyContinue }
    $app.Dispose()
}
