"""Create a real-footage-only, beat-cut branded showcase with an original synthesized score.
Usage: PYTHONPATH=.cache/video-tools python3 tools/edit-vamp-showcase.py clean.mp4 chapters.json stats.json
No AI intermediate gameplay frames; output cadence is 60 Hz, source FPS is recorded separately.
"""
from pathlib import Path
import json,math,subprocess,sys,wave,hashlib
import numpy as np
import imageio_ffmpeg
FF=imageio_ffmpeg.get_ffmpeg_exe();ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'release/vamp-publish';OUT.mkdir(parents=True,exist_ok=True)
TMP=ROOT/'.cache/vamp-edit';TMP.mkdir(parents=True,exist_ok=True)
source=Path(sys.argv[1]).resolve();chapters=json.loads(Path(sys.argv[2]).read_text());stats=json.loads(Path(sys.argv[3]).read_text())
FONT='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf';BOLD='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
shots=[(1,'ANGEL','WINGS / 01'),(2,'DEMON','WINGS / 02'),(3,'ENERGY','WINGS / 03'),(6,'SHIELD','VISUALS / 04'),(8,'TRAILS','MOTION / 05'),(9,'FOOTSTEPS','MOTION / 06'),(16,'AURORA','ATMOSPHERE / 07'),(18,'LANTERNS','ATMOSPHERE / 08'),(15,'CONSTELLATION','ATMOSPHERE / 09'),(34,'PUDDLES','WORLD / 10'),(31,'CARDS','KILL EFFECTS / 11'),(32,'FROST','KILL EFFECTS / 12'),(33,'SOUL','KILL EFFECTS / 13'),(1,'MAKE YOUR CHOICE','ORIGINAL VAMP VISUAL SHOWCASE')]
# 3 seconds of actual branded intro + 14 four-second shots + 3 second ending = 62 seconds.
DURATION=3+4*len(shots)+3
segments=[]
def run(args):subprocess.run([FF,'-hide_banner','-loglevel','error','-y']+args,check=True)
intro=ROOT/'release/BlackList-intro-pack/01-Sonic-Collision-silent.mp4'
p=TMP/'000-intro.mp4'
run(['-i',str(intro),'-t','3','-vf',f"drawtext=fontfile={FONT}:text='VISUAL PREVIEW  /  ORIGINAL VAMP':fontsize=22:fontcolor=white@0.75:x=(w-tw)/2:y=850:enable='gte(t,1.3)'",'-an','-r','60','-c:v','libx264','-preset','fast','-crf','18','-pix_fmt','yuv420p',str(p)]);segments.append(p)
for n,(index,title,kicker) in enumerate(shots):
 c=chapters[index];next_=chapters[index+1]['seconds'] if index+1<len(chapters) else stats['duration_seconds']
 offset=min(4.3,max(0,next_-c['seconds']-4.15))
 if index in [31,32,33]:offset=3.1
 if n==len(shots)-1:offset=6.2
 start=c['seconds']+offset
 # Subtle real-image reframing; cuts land every 8 beats at 120 BPM.
 zoom='scale=2016:1134,crop=1920:1080:x=48+18*sin(t*0.55):y=27+9*cos(t*0.45)'
 tf=TMP/f'title-{n}.txt';tf.write_text(title)
 kf=TMP/f'kicker-{n}.txt';kf.write_text(kicker)
 filters=[zoom,'setsar=1','fps=60','eq=contrast=1.015:saturation=1.045',
  'drawbox=x=82:y=845:w=5:h=125:color=0xBC8CFF@0.95:t=fill',
  "drawbox=x=105:y=840:w=1000:h=145:color=black@0.20:t=fill",
  f"drawtext=fontfile={FONT}:textfile={kf}:fontsize=19:fontcolor=0xDDC7FF:x=118:y=862",
  f"drawtext=fontfile={BOLD}:textfile={tf}:fontsize=48:fontcolor=white:x=115:y=899",
  f"drawtext=fontfile={FONT}:text='BLACKLIST  /  ORIGINAL VAMP PREVIEW':fontsize=14:fontcolor=white@0.48:x=w-tw-65:y=58",
  'fade=t=in:d=0.07','fade=t=out:st=3.92:d=0.08']
 p=TMP/f'{n+1:03d}.mp4'
 run(['-ss',str(start),'-i',str(source),'-t','4','-vf',','.join(filters),'-an','-c:v','libx264','-preset','fast','-crf','18','-pix_fmt','yuv420p',str(p)])
 segments.append(p);print('SHOT',n,title,flush=True)
outro=TMP/'999-outro.mp4'
run(['-ss','2','-i',str(intro),'-t','3','-vf',f"drawtext=fontfile={FONT}:text='ORIGINAL VAMP  /  CURATED BY BLACKLIST':fontsize=21:fontcolor=white@0.8:x=(w-tw)/2:y=850",'-an','-r','60','-c:v','libx264','-preset','fast','-crf','18','-pix_fmt','yuv420p',str(outro)]);segments.append(outro)
concat=TMP/'edit.concat';concat.write_text(''.join(f"file '{p}'\n" for p in segments))
# Original electronic instrumental: kick, snare, hats, bass, layered pads and edit-synced risers.
sr=48000;count=sr*DURATION;music=np.zeros(count,dtype=np.float64);rng=np.random.default_rng(4242)
def add(start,signal,volume=1):
 a=round(start*sr);b=min(count,a+len(signal))
 if a>=0 and b>a:music[a:b]+=signal[:b-a]*volume
def tone(freq,length,decay=3):
 t=np.arange(round(length*sr))/sr;return np.sin(2*np.pi*freq*t)*np.exp(-decay*t)
for beat in range((DURATION-3)*2):
 time=3+beat*.5
 t=np.arange(int(.35*sr))/sr
 if beat%2==0:
  kick=np.sin(2*np.pi*(47*t+45*.027*(1-np.exp(-t/.027))))*np.exp(-t*12);add(time,kick,.46)
 if beat%4==2:
  sn=rng.standard_normal(int(.16*sr));sn=sn-np.convolve(sn,np.ones(12)/12,mode='same');sn*=np.exp(-np.arange(len(sn))/sr*25);add(time,sn,.13)
 for off in [0,.25]:
  hh=rng.standard_normal(int(.055*sr));hh=np.diff(hh,prepend=0)*np.exp(-np.arange(len(hh))/sr*95);add(time+off,hh,.024 if off==0 else .013)
 notes=[55,55,65.406,49];freq=notes[(beat//8)%4]
 add(time,tone(freq,.4,7)+.23*tone(freq*2,.4,9),.21)
 if beat%2==1:add(time+.25,tone(freq*2,.18,15),.06)
for bar in range(math.ceil(DURATION/4)):
 root=[110,130.8128,98,110][bar%4];t=np.arange(sr*4)/sr;env=np.sin(np.pi*t/4)**2
 chord=sum(np.sin(2*np.pi*root*ratio*t+.05*np.sin(2*np.pi*.3*t)) for ratio in [1,1.5,2])
 add(bar*4,chord*env,.025)
for n in range(len(shots)+1):
 t=np.arange(int(.35*sr))/sr;whoosh=rng.standard_normal(len(t));whoosh=np.convolve(whoosh,np.ones(20)/20,mode='same');whoosh*=np.sin(np.pi*t/.35)**2
 add(3+n*4-.2,whoosh,.18)
 if n in [0,3,6,10,13]:add(3+n*4,tone(43,.8,6),.18)
# Soft-limited stereo mix, conservative headroom, two-second ending fade.
t=np.arange(count)/sr;music=np.tanh(music*1.3)*.76;music*=np.minimum(1,t/1.2)*np.minimum(1,(DURATION-t)/1.2)
stereo=np.stack([music,np.roll(music,180)*.98],axis=1);pcm=(np.clip(stereo,-1,1)*30000).astype('<i2')
audio=OUT/'BlackList-original-showcase-score.wav'
with wave.open(str(audio),'wb') as f:f.setnchannels(2);f.setsampwidth(2);f.setframerate(sr);f.writeframes(pcm.tobytes())
final=OUT/'BlackList-Vamp-Visual-Preview-EDIT-1080p.mp4'
run(['-f','concat','-safe','0','-i',str(concat),'-i',str(audio),'-map','0:v:0','-map','1:a:0','-c:v','copy','-c:a','aac','-b:a','256k','-af','loudnorm=I=-16:TP=-2.5:LRA=9,alimiter=limit=0.80:level=false','-ar','48000','-t',str(DURATION),'-movflags','+faststart',str(final)])
run(['-i',str(final),'-f','null','-'])
manifest={'edited':{'name':final.name,'seconds':DURATION,'output_fps':60,'width':1920,'height':1080,'sha256':hashlib.sha256(final.read_bytes()).hexdigest(),'bytes':final.stat().st_size},'source_capture':stats,'source_is_original_vamp':True,'ported_to_blacklist':False,'synthetic_gameplay_frames':False,'audio':'Original procedural instrumental, generated locally; no third-party music','note':'60 Hz edit timeline does not imply 60 unique source frames per second. Gameplay remains at measured source capture cadence.'}
(OUT/'edit-manifest.json').write_text(json.dumps(manifest,indent=2));print(json.dumps(manifest),flush=True)
