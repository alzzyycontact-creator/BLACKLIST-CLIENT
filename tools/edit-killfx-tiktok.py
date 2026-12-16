"""Real BlackList framebuffer -> portrait all-effects showcase, with an original DSP score.
PYTHONPATH=.cache/video-tools python3 tools/edit-killfx-tiktok.py footage.mp4 chapters.jsonl results.json
No third-party gameplay/music, no generated gameplay frames. Output FPS does not imply source FPS.
"""
from pathlib import Path
import hashlib,json,math,subprocess,sys,wave
import numpy as np
from PIL import Image,ImageDraw,ImageFont
import imageio_ffmpeg
ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'release/killfx';OUT.mkdir(parents=True,exist_ok=True)
TMP=ROOT/'.cache/killfx-edit';TMP.mkdir(parents=True,exist_ok=True)
FF=imageio_ffmpeg.get_ffmpeg_exe()
SOURCE=Path(sys.argv[1]).resolve()
CHAPTERS=[json.loads(s) for s in Path(sys.argv[2]).read_text().splitlines() if s.strip()]
RESULTS=json.loads(Path(sys.argv[3]).read_text())
assert len(RESULTS)==24 and all(r['status']=='PASS' and r['renderedFrames']>=3 for r in RESULTS)
KILLS=[r for r in CHAPTERS if r['kind']=='kill'];assert len(KILLS)==24
W,H,FPS,BPM=1080,1920,30,144
BEAT=60/BPM
FONT='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
BOLD='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
def font(size,bold=False):return ImageFont.truetype(BOLD if bold else FONT,size)
def run(args):subprocess.run([FF,'-hide_banner','-loglevel','error','-y']+list(map(str,args)),check=True)
def overlay(index,title,source):
 im=Image.new('RGBA',(W,H));d=ImageDraw.Draw(im)
 for y in range(520):d.line((0,y,W,y),fill=(7,9,17,int(210*max(0,1-y/520)**.6)))
 d.rounded_rectangle((66,94,163,157),radius=12,fill=(178,155,255,255))
 d.text((83,99),'BL',font=font(39,True),fill='#10101a')
 d.text((184,98),'BLACKLIST',font=font(39,True),fill='white')
 d.text((70,196),f'KILLFX / {source.upper()}',font=font(24),fill='#b6a0ff')
 size=70
 while d.textlength(title.upper(),font=font(size,True))>935:size-=2
 d.text((65,242),title.upper(),font=font(size,True),fill='white',stroke_width=1)
 d.text((70,342),'LOCAL FAKE PLAYER TEST',font=font(21),fill='#c4ccd9')
 # Keep TikTok's right-hand controls and bottom caption area clear.
 d.rounded_rectangle((70,1575,910,1580),radius=2,fill=(255,255,255,60))
 d.rounded_rectangle((70,1575,70+int(840*(index+1)/24),1580),radius=2,fill='#b6a0ff')
 d.text((70,1601),f'{index+1:02d} / 24',font=font(25,True),fill='white')
 d.text((690,1604),'KILL. RESPAWN.',font=font(20),fill='#c4ccd9')
 p=TMP/f'overlay-{index:02d}.png';im.save(p);return p
segments=[];timeline=[];clock=0.
def encode(start,length,speed,png,target):
 vf=f'[0:v]setpts=(PTS-STARTPTS)/{speed},scale={W}:{H}:force_original_aspect_ratio=increase,crop={W}:{H},setsar=1,fps={FPS},eq=contrast=1.025:saturation=1.045[v];[v][1:v]overlay=0:0:format=auto,format=yuv420p[out]'
 run(['-ss',max(0,start),'-i',SOURCE,'-loop','1','-i',png,'-filter_complex',vf,'-map','[out]','-t',length,'-an','-c:v','libx264','-preset','fast','-crf','21','-threads','2',target])
intro=next(c for c in CHAPTERS if c['kind']=='intro')
# The client's own recorded BL startup, not a replacement animation.
blank=TMP/'blank.png';Image.new('RGBA',(W,H)).save(blank)
p=TMP/'000-intro.mp4';encode(intro['seconds'],8*BEAT,1,blank,p);segments.append(p)
timeline.append({'start':0,'end':8*BEAT,'label':'Actual BL startup'});clock+=8*BEAT
for i,(c,r) in enumerate(zip(KILLS,RESULTS)):
 assert c['source']==r['source'] and c['style']==r['style']
 duration=(12 if c['source']=='Classic' else 8)*BEAT
 # Fit the complete effect into an integral musical phrase; preserve every phase.
 source_duration=8.45 if c['source']=='Classic' else 4.18
 start=c['seconds']-.08;speed=source_duration/duration
 p=TMP/f'{i+1:03d}.mp4';encode(start,duration,speed,overlay(i,c['style'],c['source']),p);segments.append(p)
 timeline.append({'start':clock,'end':clock+duration,'label':c['style'],'source':c['source'],'speed':speed,'sourceStart':start})
 clock+=duration;print('SHOT',i+1,c['source'],c['style'],flush=True)
# Custom end card using the repository's genuine alpha logo.
end=Image.new('RGB',(W,H),'#080b12');d=ImageDraw.Draw(end)
logo=Image.open(ROOT/'src/main/resources/assets/blacklist-client/textures/gui/bl_logo.png').convert('RGBA');logo.thumbnail((760,760));end.paste(logo,((W-logo.width)//2,400),logo)
def center(text,y,size,color='white'):
 f=font(size,True);d.text(((W-d.textlength(text,font=f))/2,y),text,font=f,fill=color)
center('BLACKLIST',1135,72);center('24 EFFECTS. ONE CLIENT.',1240,33,'#b6a0ff');center('KILLFX / LOCAL TEST BUILD',1320,22,'#aab4c8')
ep=TMP/'end.png';end.save(ep)
p=TMP/'999-end.mp4';run(['-loop','1','-i',ep,'-t',8*BEAT,'-vf',f'fps={FPS},format=yuv420p','-an','-c:v','libx264','-preset','fast','-crf','21',p]);segments.append(p)
timeline.append({'start':clock,'end':clock+8*BEAT,'label':'End card'});clock+=8*BEAT
concat=TMP/'segments.concat';concat.write_text(''.join(f"file '{p}'\n" for p in segments))
# Original instrumental: 144 BPM, D minor, sparse syncopated distorted bass and cowbell lead.
SR=44100;N=int(math.ceil(clock*SR));rng=np.random.default_rng(170311)
master=np.zeros((N,2),dtype=np.float64)
def add(time,sig,gain=1,pan=0):
 a=max(0,int(time*SR));b=min(N,a+len(sig));sig=np.asarray(sig[:b-a])*gain
 if b<=a:return
 master[a:b,0]+=sig*math.sqrt((1-pan)/2);master[a:b,1]+=sig*math.sqrt((1+pan)/2)
def axis(d):return np.arange(int(d*SR))/SR
def hz(note):return 440*2**((note-69)/12)
def kick():
 t=axis(.36);phase=2*np.pi*(47*t+95*.028*(1-np.exp(-t/.028)))
 return np.sin(phase)*np.exp(-t*13)+rng.normal(0,.12,len(t))*np.exp(-t*130)
def snare():
 t=axis(.18);noise=rng.normal(0,1,len(t));noise=np.r_[0,np.diff(noise)]
 return (.27*noise+.23*np.sin(2*np.pi*185*t))*np.exp(-t*23)
def hat(open_=False):
 t=axis(.16 if open_ else .055);n=rng.normal(0,.15,len(t));return np.r_[0,np.diff(n)]*np.exp(-t*(25 if open_ else 85))
def bass(note,duration):
 t=axis(duration);f=hz(note);s=np.sin(2*np.pi*f*t)+.24*np.sin(2*np.pi*2*f*t)
 envelope=np.minimum(1,t/.012)*np.minimum(1,np.maximum(0,(duration-t)/.08))
 return np.tanh(s*1.7)*envelope*np.exp(-t*.75)
def bell(note):
 t=axis(.24);f=hz(note);s=np.sin(2*np.pi*f*t)*.38+np.sin(2*np.pi*f*1.498*t)*.19+np.sin(2*np.pi*f*2.17*t)*.08
 return np.tanh(s*1.5)*np.exp(-t*15)*np.minimum(1,t/.002)
notes=[74,77,81,79,74,72,69,72,74,77,81,84,81,79,77,73]
roots=[26,26,29,24] # D1, D1, F1, C1
beats=int(math.ceil(clock/BEAT))
for b in range(beats):
 time=b*BEAT;bar=b//4;intro_=b<8;outro_=time>clock-8*BEAT
 if not intro_ and not outro_:
  if b%4 in (0,2) or (bar%2==1 and b%4==3):add(time,kick(),.62)
  if b%4 in (1,3):add(time,snare(),.37)
  add(time,hat(),.24,(-1 if b%2 else 1)*.35)
  add(time+.5*BEAT,hat(b%4==3),.15,(1 if b%2 else -1)*.4)
  if bar%4==3 and b%4==3:
   for frac in (.625,.75,.875):add(time+frac*BEAT,hat(),.095,.3)
  if b%4 in (0,2):add(time,bass(roots[(bar//2)%4],BEAT*(1.8 if b%4==0 else 1.5)),.35)
  note=notes[(b//1)%len(notes)]
  add(time,bell(note),.31,-.12);add(time+BEAT*.75,bell(note-12),.10,.3)
  add(time+.22,bell(note),.065,.45) # short original delay
 else:
  if b%2==0:add(time,bell(74 if b%4==0 else 81),.25)
  if b%4==0:add(time,bass(26,BEAT*3.7),.16)
# Phrase-synced low impact + air on edit cuts, not dense strobing.
for c in timeline[1:-1]:
 t=axis(.35);add(c['start'],rng.normal(0,.08,len(t))*np.exp(-t*15),.5)
# Soft bus saturation, headroom, and short anti-click fades.
master=np.tanh(master*1.12);master*=.84/max(1e-9,np.max(np.abs(master)))
fade=int(.08*SR);master[:fade]*=np.linspace(0,1,fade)[:,None];master[-SR:]*=np.linspace(1,0,SR)[:,None]
track=OUT/'BL-KillFX-original-144BPM.wav'
with wave.open(str(track),'wb') as w:w.setnchannels(2);w.setsampwidth(2);w.setframerate(SR);w.writeframes((master*32767).astype('<i2').tobytes())
video=OUT/'BL-KillFX-TikTok.mp4'
run(['-f','concat','-safe','0','-i',concat,'-i',track,'-map','0:v','-map','1:a','-c:v','copy','-af','loudnorm=I=-14:TP=-1.5:LRA=9','-c:a','aac','-b:a','192k','-ar','48000','-movflags','+faststart','-shortest',video])
# Technical validation is not a claim of human/semantic listening.
run(['-i',video,'-map','0:v','-map','0:a','-f','null','-'])
qa={'bpm':BPM,'key':'D minor','music':'Original DSP composition, no third-party samples','durationSeconds':clock,'width':W,'height':H,'outputFPS':FPS,'source':'Actual recorded BlackList framebuffer; speed ramps listed in edit timeline; no synthetic gameplay frames','peakBeforeMastering':float(np.max(np.abs(master))),'pcmClippedSamples':int(np.count_nonzero(np.abs(master)>=.9999)),'rms':float(np.sqrt(np.mean(master**2))),'audioReview':'Technical signal/decoder validation only; no claim of human listening or CLAP/Whisper semantic review','sha256':hashlib.sha256(video.read_bytes()).hexdigest(),'effectsVerified':len(RESULTS)}
(OUT/'edit-timeline.json').write_text(json.dumps(timeline,indent=2));(OUT/'technical-QA.json').write_text(json.dumps(qa,indent=2))
print(json.dumps(qa,indent=2))
