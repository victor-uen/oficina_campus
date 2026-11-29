"""Confere os módulos, as fronteiras do núcleo e as vinte funcionalidades."""
from pathlib import Path
import xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
ns={'m':'http://maven.apache.org/POM/4.0.0'}
mods=[e.text for e in ET.parse(root/'pom.xml').findall('m:modules/m:module',ns)]
for module in mods:
 p=root/module/'pom.xml'; assert p.exists(),p
 for dependency in ET.parse(p).findall('m:dependencies/m:dependency',ns):
  if dependency.find('m:groupId',ns).text=='br.edu.oficinacampus':
   target=dependency.find('m:artifactId',ns).text.removeprefix('oficina-campus-')
   assert target in mods,(p,target)
   if module=='dominio-compartilhado': raise AssertionError('Núcleo compartilhado depende de outro módulo')
   if module.startswith('dominio-'): assert target=='dominio-compartilhado',(p,target)
   if module=='aplicacao': assert target.startswith('dominio-'),(p,target)
 if module.startswith('dominio-') or module=='aplicacao':
  for dep in ET.parse(p).findall('m:dependencies/m:dependency',ns):
   group=dep.find('m:groupId',ns).text; scope=dep.find('m:scope',ns)
   if scope is None or scope.text!='test': assert group=='br.edu.oficinacampus',(p,group)
  for source in (root/module/'src/main/java').rglob('*.java'):
   code=source.read_text()
   for forbidden in ['org.springframework','jakarta.persistence','com.fasterxml','br.edu.oficinacampus.infraestrutura','br.edu.oficinacampus.apresentacao','java.net.http']:
    assert forbidden not in code,(source,forbidden)
assert (root/'apresentacao-frontend/src/main/resources/static/index.html').exists()
assert not (root/'src').exists(), 'Estrutura monomódulo remanescente'
print('PASS: módulos, dependências do núcleo e apresentação presentes.')

import json
formularios=[m for p in (root/'apresentacao-backend/src/main/resources/formularios').glob('*.json') for m in json.loads(p.read_text())]
assert len(formularios)==20
assert {m['owner'] for m in formularios}=={1,2,3,4,5}
assert len({m["id"] for m in formularios})==20
assert (root/'oficina-campus.cml').is_file()
print('PASS: vinte funcionalidades dos seis contextos e modelo CML presentes.')
