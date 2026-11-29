"""Gera uma cópia de demonstração em um único HTML, sem dependências externas."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
web = root / "apresentacao-frontend/src/main/resources/static"
html = (web / "index.html").read_text(encoding="utf-8")
html = html.replace('<link rel="stylesheet" href="style.css">', '<style>' + (web / "style.css").read_text(encoding="utf-8") + '</style>')
for name in ["catalogo.js", "core.js", "app.js"]:
    code = (web / name).read_text(encoding="utf-8").replace('</script', '<\\/script')
    html = html.replace(f'<script src="{name}"></script>', '<script>' + code + '</script>')
(root / "prototipo.html").write_text(html, encoding="utf-8")
print("prototipo.html atualizado")
