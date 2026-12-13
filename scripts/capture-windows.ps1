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

$image = [System.Drawing.Bitmap]::new(($rect.Right - $rect.Left), ($rect.Bottom - $rect.Top))
try {
    $graphics = [System.Drawing.Graphics]::FromImage($image)
    try {
        $dc = $graphics.GetHdc()
        try {
            # PW_RENDERFULLCONTENT inclui o conteúdo composto quando o app oferece suporte.
            if (-not [LabWindow]::PrintWindow($window, $dc, 2)) {
                throw 'A janela não pôde ser capturada nesta sessão.'
            }
        } finally {
            $graphics.ReleaseHdc($dc)
        }
    } finally {
        $graphics.Dispose()
    }

    $colors = [System.Collections.Generic.HashSet[int]]::new()
    for ($x = 1; $x -lt 10; $x++) {
        for ($y = 1; $y -lt 10; $y++) {
            $pixel = $image.GetPixel([int][Math]::Floor($image.Width * $x / 10),
                                     [int][Math]::Floor($image.Height * $y / 10))
            [void]$colors.Add($pixel.ToArgb())
        }
    }
    if ($colors.Count -lt 2) {
        throw 'A captura saiu em branco. Verifique a sessão gráfica e a janela do aplicativo.'
    }
    $image.Save($OutputPath, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $image.Dispose()
}
