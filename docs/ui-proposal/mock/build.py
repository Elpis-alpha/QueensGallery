#!/usr/bin/env python3
"""Assembles docs/ui-proposal/mock/index.html from src/ (fonts, logo and pattern inlined).

Run from the repo root:  python3 docs/ui-proposal/mock/build.py
Needs the Aileron files once:  cd web && npm i @fontsource/aileron   (or pass AILERON_DIR=...)
"""
import base64, os, urllib.parse
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
HERE = Path(__file__).resolve().parent
BRAND = ROOT / "web/src/assets/brand"
AILERON = Path(os.environ.get("AILERON_DIR", ROOT / "web/node_modules/@fontsource/aileron/files"))


def b64(p):
    return base64.b64encode(Path(p).read_bytes()).decode()


def face(family, weight, path):
    return (f'@font-face{{font-family:"{family}";font-weight:{weight};font-style:normal;font-display:swap;'
            f'src:url(data:font/woff2;base64,{b64(path)}) format("woff2")}}')


def data_uri(svg):
    return 'url("data:image/svg+xml,' + urllib.parse.quote(svg, safe="/:=,;' ()") + '")'


fonts = "\n".join([
    face("Raffin", 400, ROOT / "web/src/assets/fonts/Raffin-Regular.woff2"),
    face("Aileron", 400, AILERON / "aileron-latin-400-normal.woff2"),
    face("Aileron", 600, AILERON / "aileron-latin-600-normal.woff2"),
    face("Aileron", 700, AILERON / "aileron-latin-700-normal.woff2"),
])

# The pattern tile and the single stroke, as CSS mask images.
tile = (BRAND / "pattern-tile.svg").read_text().strip()
motif = (BRAND / "pattern-motif.svg").read_text().strip()

css = (HERE / "src/styles.css").read_text()
css = css.replace(":root {", ":root {\n  --tile: " + data_uri(tile) + ";\n  --motif: " + data_uri(motif) + ";", 1)

body = (HERE / "src/body.html").read_text()
for key, name in [("WORDMARK", "wordmark"), ("STACKED", "wordmark-stacked"), ("MARK", "logomark")]:
    body = body.replace("{{" + key + "}}", (BRAND / f"{name}.svg").read_text())

page = f"""<title>Queens Gallery New Look</title>
<meta name="claude:viewport-fit-sides" content="cover">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Lavishly+Yours&family=Inter:wght@400;600;700&display=swap">
<style>
{fonts}
{css}
</style>
{body}
<script>
{(HERE / "src/app.js").read_text()}
</script>
"""
# artifact.html is what gets published (the host adds the document skeleton); index.html opens straight from disk.
(HERE / "artifact.html").write_text(page)
(HERE / "index.html").write_text('<!doctype html>\n<html lang="en">\n<meta charset="utf-8">\n<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">\n' + page + "</html>\n")
print("wrote index.html and artifact.html,", f"{len(page) / 1024:.0f} KB")
