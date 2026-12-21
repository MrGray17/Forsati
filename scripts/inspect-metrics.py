"""Measure source size, JUnit outcomes and JaCoCo coverage; never infer missing evidence."""
from pathlib import Path
from xml.etree import ElementTree as ET
import json, re, datetime

root = Path(__file__).resolve().parent.parent
source_files = [p for p in root.glob('**/src/main/java/**/*.java') if 'target' not in p.parts]
def without_comments(text):
    return re.sub(r'/\*.*?\*/|//[^\n]*', '', text, flags=re.S)
declarations = [match for p in source_files for match in re.findall(r'\b(class|interface|record|enum)\s+[A-Za-z_]\w*', without_comments(p.read_text(encoding='utf-8')))]
frontend_files = [p for p in (root/'frontend/src').glob('**/*') if p.is_file() and p.suffix in {'.ts','.tsx','.css'} and '.test.' not in p.name]
frontend_lines = sum(sum(bool(line.strip()) and not line.strip().startswith(('//','/*','*')) for line in p.read_text(encoding='utf-8').splitlines()) for p in frontend_files)
startup_path=root/'docs/evidence/startup.json'
startup=json.loads(startup_path.read_text(encoding='utf-8')) if startup_path.exists() else {}
retained=startup.get('databaseCounts',{}).get('retainedRecords')
live_path=root/'docs/evidence/source-live-verification.json'
live=json.loads(live_path.read_text(encoding='utf-8')) if live_path.exists() else []
registry=(root/'scraper-service/src/main/java/ma/forsati/scraper/ScraperRegistry.java').read_text(encoding='utf-8')
adapters=len(re.findall(r'new\s+\w+Scraper\s*\(',registry))
quality_path=root/'docs/evidence/collected-data-quality.json'
quality=json.loads(quality_path.read_text(encoding='utf-8')) if quality_path.exists() else {}
quality_matches=quality.get('total')==retained and quality.get('loaded')==retained and quality.get('requiredFieldFailures')==0

stats = {'measuredAt': datetime.datetime.now(datetime.timezone.utc).isoformat(),
         'javaSourceFiles': len(source_files),
         'javaDeclarations': len(declarations),
         'javaClassCount': declarations.count('class'),
         'javaRecordCount': declarations.count('record'),
         'javaInterfaceCount': declarations.count('interface'),
         'javaNonBlankNonCommentLines': sum(sum(bool(l.strip()) and not l.strip().startswith(('//','/*','*')) for l in p.read_text(encoding='utf-8').splitlines()) for p in source_files),
         'frontendNonBlankNonCommentLines': frontend_lines,
         'testSuites': [], 'coverage': [], 'retainedBusinessRecords': retained,
         'genuineCollectedRecords': retained if quality_matches else (0 if retained==0 else None), 'genuineUniqueValidRecords': quality.get('uniqueValidMoroccanRecords') if quality_matches else (0 if retained==0 else None),
         'genuineCountryUnknownRecords': quality.get('unknownCountryRecords') if quality_matches else None,
         'authorizedWorkingIntegrations': sum(bool(r.get('authorized') and r.get('validMoroccanRecords',0)>0 and r.get('evidence')) for r in live), 'candidateAdapters': adapters, 'independentModelEvaluation': None}
stats['totalNonBlankApplicationSourceLines']=stats['javaNonBlankNonCommentLines']+frontend_lines
for path in root.glob('*/target/surefire-reports/TEST-*.xml'):
    r = ET.parse(path).getroot()
    stats['testSuites'].append({k: r.attrib.get(k) for k in ['name','tests','failures','errors','skipped','time']})
for path in root.glob('*/target/site/jacoco/jacoco.xml'):
    r = ET.parse(path).getroot()
    line = next((x for x in r.findall('counter') if x.attrib['type']=='LINE'), None)
    if line is not None:
        missed, covered = int(line.attrib['missed']), int(line.attrib['covered'])
        stats['coverage'].append({'module':path.parts[-5], 'linesCovered':covered, 'linesMissed':missed, 'lineCoveragePercent':round(100*covered/(covered+missed),2) if covered+missed else None})
out = root / 'docs/evidence/engineering-metrics.json'
out.parent.mkdir(exist_ok=True, parents=True)
out.write_text(json.dumps(stats, indent=2), encoding='utf-8')
print(json.dumps(stats, indent=2))
