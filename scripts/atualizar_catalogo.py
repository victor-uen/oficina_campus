"""Atualiza o catálogo offline a partir dos módulos presentes neste repositório."""
import json,pathlib
root=pathlib.Path(__file__).resolve().parents[1]
modules=sum([json.loads(p.read_text(encoding='utf-8')) for p in sorted((root/'apresentacao-backend/src/main/resources/formularios').glob('*.json'))],[])
edition='grupo'
(root/'apresentacao-frontend/src/main/resources/static/catalogo.js').write_text('window.CAMPUS_MODULES = '+json.dumps(modules,ensure_ascii=False)+';\nwindow.CAMPUS_EDITION = '+json.dumps(edition)+';\n',encoding='utf-8')
print(f'Catálogo atualizado: {len(modules)} funcionalidades, edição {edition}.')
