#!/usr/bin/env python3
"""Check executable Java token equivalence against the pre-cleanup revision.

Explicitly excludes the new home/input review and the manually clarified brightness
lifecycle. All other existing source/test bodies must be identical modulo documented
class/private-field renames, imports, comments and whitespace. Requires local git
history; no network or third-party dependencies. This is not a security proof.
"""
from pathlib import Path
import io
import json
import re
import subprocess
import tarfile
from cleanup_client_sources import TOKEN, IMPORT

BASE = '0e8d547'
RENAMES = json.loads(Path('docs/SOURCE-CLASS-RENAMES.json').read_text())
INVERSE = {new.rsplit('.',1)[1]: old.rsplit('.',1)[1] for old,new in RENAMES.items()}
INTENTIONAL = {
    'src/main/java/com/blacklist/gui/MainMenu.java',
    'src/main/java/com/blacklist/gui/ClientAppearanceReview.java',
    'src/main/java/com/blacklist/loader/features/brightness/f.java',
}
PRIVATE_RENAMES = {
    'src/main/java/com/blacklist/render/MenuScene.java': {
        'STANDARD_LOGO':'L','HIGH_RES_LOGO':'K','backdropMotion':'F',
        'cachedResourceGeneration':'g','standardLogoAvailable':'Z','highResLogoAvailable':'e',
        'backdropLogged':'W','mipmappedLogos':'j','lastLogo':'B','registerMipmappedLogo':'h',
    },
    'src/main/java/com/blacklist/gui/menu/MenuBackdrop.java': {
        'CROSS_SECTION':'d','FOLD_BRIGHTNESS':'G','clock':'X','elapsedSeconds':'s','deterministicUnit':'b',
    },
}

def tokens(source, inverse):
    source=IMPORT.sub('',source)
    return [inverse.get(t,t) for t in TOKEN.findall(source)
            if not t.isspace() and not t.startswith(('/*','//'))]

def main():
    archive=subprocess.check_output(['git','archive',BASE,'src'])
    checked=0;failures=[]
    with tarfile.open(fileobj=io.BytesIO(archive)) as tar:
        for member in tar:
            if not member.isfile() or not member.name.endswith('.java'): continue
            old_path=member.name
            if old_path in INTENTIONAL:continue
            new_path=old_path
            if old_path.startswith('src/main/java/'):
                qualified=old_path[len('src/main/java/'):-5].replace('/','.')
                if qualified in RENAMES: new_path='src/main/java/'+RENAMES[qualified].replace('.','/')+'.java'
            old=tar.extractfile(member).read().decode()
            new=Path(new_path).read_text()
            inverse={**INVERSE,**PRIVATE_RENAMES.get(old_path,{})}
            before=tokens(old,{})
            after=tokens(new,inverse)
            if before!=after:
                index=next((i for i,(a,b) in enumerate(zip(before,after)) if a!=b),min(len(before),len(after)))
                failures.append((new_path,index,before[max(0,index-3):index+4],after[max(0,index-3):index+4]))
            checked+=1
    print(json.dumps({'base':BASE,'equivalent_existing_java_files':checked-len(failures),
                      'intentional_exclusions':sorted(INTENTIONAL),'failures':failures},indent=2))
    if failures: raise SystemExit(1)

if __name__=='__main__': main()
