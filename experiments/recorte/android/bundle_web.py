"""Package the browser sources as a self-contained WebView asset."""

from pathlib import Path
import sys

web = Path("web")
html = (web / "index.html").read_text(encoding="utf-8")
styles = (web / "styles.css").read_text(encoding="utf-8")
html = html.replace('<link rel="stylesheet" href="styles.css">', f"<style>\n{styles}\n</style>")
scripts = []
for name in ("catalog.js", "app.js"):
    html = html.replace(f'<script defer src="{name}"></script>', "")
    source = (web / name).read_text(encoding="utf-8")
    scripts.append(f"<script>\n{source}\n</script>")
html = html.replace("</body>", "\n".join(scripts) + "\n</body>")
Path(sys.argv[1]).write_text(html, encoding="utf-8")
