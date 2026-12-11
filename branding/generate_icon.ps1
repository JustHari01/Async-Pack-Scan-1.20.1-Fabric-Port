Add-Type -AssemblyName System.Drawing

$size = 512
$output = Join-Path $PSScriptRoot 'project-icon-512.png'
$bitmap = [System.Drawing.Bitmap]::new($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$graphics.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit

function Get-RoundedPath([float]$x, [float]$y, [float]$width, [float]$height, [float]$radius) {
    $diameter = $radius * 2
    $path = [System.Drawing.Drawing2D.GraphicsPath]::new()
    $path.AddArc($x, $y, $diameter, $diameter, 180, 90)
    $path.AddArc(($x + $width - $diameter), $y, $diameter, $diameter, 270, 90)
    $path.AddArc(($x + $width - $diameter), ($y + $height - $diameter), $diameter, $diameter, 0, 90)
    $path.AddArc($x, ($y + $height - $diameter), $diameter, $diameter, 90, 90)
    $path.CloseFigure()
    return $path
}

function Fill-Rounded([System.Drawing.Graphics]$graphics, [System.Drawing.Color]$color, [float]$x, [float]$y, [float]$width, [float]$height, [float]$radius) {
    $path = Get-RoundedPath $x $y $width $height $radius
    $brush = [System.Drawing.SolidBrush]::new($color)
    try { $graphics.FillPath($brush, $path) } finally { $brush.Dispose(); $path.Dispose() }
}

try {
    $background = [System.Drawing.Drawing2D.LinearGradientBrush]::new(
        [System.Drawing.Rectangle]::new(0, 0, $size, $size),
        [System.Drawing.Color]::FromArgb(22, 38, 55),
        [System.Drawing.Color]::FromArgb(35, 75, 89),
        45
    )
    $graphics.FillRectangle($background, 0, 0, $size, $size)
    $background.Dispose()

    $muted = [System.Drawing.Color]::FromArgb(53, 92, 105)
    Fill-Rounded $graphics $muted 77 129 278 250 25
    Fill-Rounded $graphics ([System.Drawing.Color]::FromArgb(34, 125, 139)) 105 101 278 250 25

    Fill-Rounded $graphics ([System.Drawing.Color]::FromArgb(237, 244, 246)) 124 133 270 259 23
    Fill-Rounded $graphics ([System.Drawing.Color]::FromArgb(35, 169, 173)) 124 133 270 50 20
    $topBarBrush = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(35, 169, 173))
    $graphics.FillRectangle($topBarBrush, 124, 164, 270, 20)

    foreach ($y in @(225, 258, 291)) {
        Fill-Rounded $graphics ([System.Drawing.Color]::FromArgb(185, 200, 203)) 157 $y 145 13 6
    }
    Fill-Rounded $graphics ([System.Drawing.Color]::FromArgb(244, 180, 61)) 157 324 48 24 8

    $navyPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(22, 38, 55), 24)
    $whitePen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(244, 248, 247), 12)
    $graphics.DrawEllipse($navyPen, 263, 251, 128, 128)
    $graphics.DrawEllipse($whitePen, 269, 257, 116, 116)
    $handlePen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(244, 180, 61), 25)
    $handlePen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
    $handlePen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
    $graphics.DrawLine($handlePen, 365, 361, 416, 411)

    $bolt = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(244, 180, 61))
    $boltPoints = [System.Drawing.Point[]]@(
        [System.Drawing.Point]::new(333, 277),
        [System.Drawing.Point]::new(305, 320),
        [System.Drawing.Point]::new(329, 320),
        [System.Drawing.Point]::new(316, 354),
        [System.Drawing.Point]::new(351, 308),
        [System.Drawing.Point]::new(329, 308)
    )
    $graphics.FillPolygon($bolt, $boltPoints)

    Fill-Rounded $graphics ([System.Drawing.Color]::FromArgb(15, 27, 39)) 91 414 330 61 18
    $font = [System.Drawing.Font]::new('Segoe UI Semibold', 38, [System.Drawing.FontStyle]::Bold, [System.Drawing.GraphicsUnit]::Pixel)
    $textBrush = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::White)
    $format = [System.Drawing.StringFormat]::new()
    $format.Alignment = [System.Drawing.StringAlignment]::Center
    $format.LineAlignment = [System.Drawing.StringAlignment]::Center
    $graphics.DrawString('1.20.1', $font, $textBrush, [System.Drawing.RectangleF]::new(91, 414, 330, 61), $format)

    $bitmap.Save($output, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $graphics.Dispose()
    $bitmap.Dispose()
    $topBarBrush.Dispose()
    $navyPen.Dispose()
    $whitePen.Dispose()
    $handlePen.Dispose()
    $bolt.Dispose()
    $font.Dispose()
    $textBrush.Dispose()
    $format.Dispose()
}
