param([Parameter(Mandatory)][string]$ReadyPath)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms

$form = [System.Windows.Forms.Form]::new()
$form.Text = 'Device Lab'
$form.Width = 640
$form.Height = 420
$form.StartPosition = 'CenterScreen'
$form.BackColor = [System.Drawing.Color]::FromArgb(20, 38, 71)

$title = [System.Windows.Forms.Label]::new()
$title.Text = 'Device Lab · Windows'
$title.Font = [System.Drawing.Font]::new('Segoe UI', 24)
$title.ForeColor = [System.Drawing.Color]::White
$title.Dock = 'Fill'
$title.TextAlign = 'MiddleCenter'
$form.Controls.Add($title)
$form.Add_Shown({
    $form.Refresh()
    [System.IO.File]::WriteAllText($ReadyPath, 'ready')
})
try {
    [System.Windows.Forms.Application]::Run($form)
} finally {
    $form.Dispose()
}
