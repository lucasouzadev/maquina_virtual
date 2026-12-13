param(
    [Parameter(Mandatory)][int]$AppPid,
    [Parameter(Mandatory)][string]$OutputPath
)
$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.Drawing
Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
public static class LabWindow {
    [StructLayout(LayoutKind.Sequential)]
    public struct Rect { public int Left, Top, Right, Bottom; }
    [DllImport("user32.dll")]
    public static extern bool GetWindowRect(IntPtr window, out Rect rect);
    [DllImport("user32.dll")]
    public static extern bool PrintWindow(IntPtr window, IntPtr dc, uint flags);
}
'@

$application = Get-Process -Id $AppPid
$window = $application.MainWindowHandle
$rect = [LabWindow+Rect]::new()
if ($window -eq [IntPtr]::Zero -or -not [LabWindow]::GetWindowRect($window, [ref]$rect)) {
    throw "O processo $AppPid precisa ter uma janela aberta."
}

function Test-WindowPixels([System.Drawing.Bitmap]$Bitmap) {
    $first = $Bitmap.GetPixel(0, 0).ToArgb()
    for ($y = 0; $y -lt $Bitmap.Height; $y += 4) {
        for ($x = 0; $x -lt $Bitmap.Width; $x += 4) {
            if ($Bitmap.GetPixel($x, $y).ToArgb() -ne $first) { return $true }
        }
    }
    return $false
}

$image = [System.Drawing.Bitmap]::new(($rect.Right - $rect.Left), ($rect.Bottom - $rect.Top))
try {
    foreach ($flags in @(2, 0)) {
        $graphics = [System.Drawing.Graphics]::FromImage($image)
        try {
            $graphics.Clear([System.Drawing.Color]::Black)
            $dc = $graphics.GetHdc()
            try {
                $printed = [LabWindow]::PrintWindow($window, $dc, $flags)
            } finally {
                $graphics.ReleaseHdc($dc)
            }
        } finally {
            $graphics.Dispose()
        }
        if ($printed -and (Test-WindowPixels $image)) {
            $image.Save($OutputPath, [System.Drawing.Imaging.ImageFormat]::Png)
            return
        }
    }
    throw 'A janela não pôde ser capturada ou saiu em branco. Verifique a sessão gráfica e a janela.'
} finally {
    $image.Dispose()
}
