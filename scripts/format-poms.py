from pathlib import Path
from xml.dom.minidom import parseString

for path in [Path('pom.xml'),*[Path(module)/'pom.xml' for module in ['contracts','backend-service','scraper-service','ml-service','admin-desktop']]]:
    text=path.read_text(encoding='utf-8')
    if path.name=='pom.xml' and path.parent==Path('.'):
        text=text.replace('<version>0.8.14</version><executions>', '<version>0.8.14</version><configuration><includes><include>ma/forsati/**</include></includes></configuration><executions>')
    result=parseString(text).toprettyxml(indent='  ')
    path.write_text('\n'.join(line for line in result.splitlines() if line.strip())+'\n',encoding='utf-8')
