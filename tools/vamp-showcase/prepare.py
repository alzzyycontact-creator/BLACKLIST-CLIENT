"""Expand owner-supplied source; add recording hooks, NEVER replace effect code."""
from pathlib import Path
import zipfile,hashlib,json,shutil,os
source=Path('.cache/vamp-original');source.mkdir(parents=True,exist_ok=True)
archive=Path('.cache/vamp-original.zip')
assert hashlib.sha256(archive.read_bytes()).hexdigest()=='cd7fc3b123776a37c6733845d58cf2c52a60faf36ebd8cd3c3ce3fce03d1cca4'
with zipfile.ZipFile(archive) as z:
 for name in z.namelist():
  assert (source/name).resolve().is_relative_to(source.resolve())
 z.extractall(source)
original={str(p.relative_to(source)):hashlib.sha256(p.read_bytes()).hexdigest() for p in (source/'src').rglob('*') if p.is_file()}
target=source/'src/main/java/vamp/showcase';target.mkdir(parents=True,exist_ok=True)
for p in Path('tools/vamp-showcase').glob('*.java'):
 destination=target if p.name=='Showcase.java' else target/'mixin'
 destination.mkdir(parents=True,exist_ok=True);shutil.copy2(p,destination/p.name)
resources=source/'src/main/resources'
meta=json.loads((resources/'fabric.mod.json').read_text());meta['mixins'].append('showcase.mixins.json');(resources/'fabric.mod.json').write_text(json.dumps(meta,indent=2))
(resources/'showcase.mixins.json').write_text(json.dumps({'required':True,'package':'vamp.showcase.mixin','compatibilityLevel':'JAVA_21','client':['CreateWorldInvoker','ClientTickMixin','HudCaptionMixin','FrameCaptureMixin','CameraOrbitMixin'],'injectors':{'defaultRequire':1}},indent=2))
width=os.environ.get("VAMP_WIDTH","960");height=os.environ.get("VAMP_HEIGHT","540")
with (source/'build.gradle').open('a') as f:f.write(f'\nloom {{ runs {{ client {{ programArgs "--width", "{width}", "--height", "{height}" }} }} }}\n')
run=source/'run';run.mkdir(exist_ok=True)
(run/'options.txt').write_text('renderDistance:4\nsimulationDistance:5\nmaxFps:60\nenableVsync:false\nentityShadows:false\nguiScale:2\nnarrator:0\nparticles:0\n')
changed=[]
for name,sha in original.items():
 if hashlib.sha256((source/name).read_bytes()).hexdigest()!=sha:changed.append(name)
assert changed==['src/main/resources/fabric.mod.json'],changed
(source/'showcase-source-verification.json').write_text(json.dumps({'archive_sha256':hashlib.sha256(archive.read_bytes()).hexdigest(),'original_files_sha256':original,'modified_original_files':changed,'effect_code_modified':False},indent=2))
print('PASS: original Vamp effect/renderer sources unchanged; only capture hooks, metadata and run/build settings added')
