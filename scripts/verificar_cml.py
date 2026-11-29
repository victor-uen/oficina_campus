"""Valida os modelos com o parser/validador oficial Context Mapper 6.12.0."""
from pathlib import Path
import os,subprocess
root=Path(__file__).resolve().parents[1]
tool=root/'scripts/cml'
classpath=tool/'target/classpath.txt'
subprocess.run([os.environ.get('MVN','mvn'),'-q','-f',str(tool/'pom.xml'),'dependency:build-classpath','-Dmdep.outputFile='+str(classpath)],check=True)
subprocess.run(['java','--class-path',classpath.read_text().strip(),str(tool/'ValidateCml.java'),str(root/'oficina-campus.cml')],check=True,cwd=root)
