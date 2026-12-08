"""Resumo dos testes para a página da execução no GitHub Actions (GITHUB_STEP_SUMMARY)."""
import glob, json, xml.etree.ElementTree as ET
from pathlib import Path

raiz = Path(__file__).resolve().parents[1]
total = falhas = 0
por_modulo = {}
for arquivo in glob.glob(str(raiz / '*/target/surefire-reports/TEST-*.xml')):
    suite = ET.parse(arquivo).getroot()
    modulo = Path(arquivo).parts[-4]
    n = int(suite.get('tests', 0)); f = int(suite.get('failures', 0)) + int(suite.get('errors', 0))
    total += n; falhas += f
    por_modulo[modulo] = por_modulo.get(modulo, 0) + n

cenarios = aprovados = 0
relatorio = raiz / 'apresentacao-backend/target/cucumber.json'
if relatorio.exists():
    for feature in json.loads(relatorio.read_text()):
        for cenario in feature.get('elements', []):
            if cenario.get('type') != 'scenario': continue
            cenarios += 1
            passos = cenario.get('steps', [])
            if passos and all(p['result']['status'] == 'passed' for p in passos): aprovados += 1

print('## Resultado dos testes\n')
print('| Grupo | Testes |')
print('|---|---|')
for modulo, n in sorted(por_modulo.items()): print(f'| {modulo} | {n} |')
print(f'| **Total (JUnit e Cucumber)** | **{total}**, {falhas} com falha |')
print(f'\nCenários BDD do Cucumber: **{aprovados} de {cenarios}** aprovados. O relatório completo está no artefato `relatorio-cucumber`.')
