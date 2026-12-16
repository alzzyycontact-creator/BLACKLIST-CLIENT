from pathlib import Path
import subprocess,json,os
base=Path('.cache/vamp-original/run/showcase-evidence')
rows=[line.split('\t') for line in (base/'frames.tsv').read_text().splitlines()]
queued=len(rows)
while rows and not (base/'screenshots/frames'/rows[-1][1]).is_file():rows.pop()
assert len(rows)>30,len(rows)
concat=base/'frames.concat'
with concat.open('w') as f:
 for i,(stamp,name) in enumerate(rows):
  frame=(base/'screenshots/frames'/name).resolve();assert frame.is_file(),name
  duration=(int(rows[i+1][0])-int(stamp))/1e9 if i+1<len(rows) else .125
  f.write(f"file '{frame}'\nduration {duration:.6f}\n")
 f.write(f"file '{frame}'\n")
print('Real framebuffer frames:',len(rows),'omitted shutdown tail:',queued-len(rows))
subprocess.run([os.environ.get('FFMPEG','ffmpeg'),'-hide_banner','-loglevel','warning','-y','-f','concat','-safe','0','-i',str(concat),'-an','-fps_mode','vfr','-c:v','libx264','-preset','fast','-crf',os.environ.get('VAMP_CRF','24'),'-pix_fmt','yuv420p','-movflags','+faststart','vamp-original-showcase.mp4'],check=True)
chapters=[]
for row in (base/'scenes.tsv').read_text().splitlines()[1:]:
 frame,index,title=row.split('\t');idx=min(int(frame),len(rows)-1)
 chapters.append({'scene':int(index),'title':title,'seconds':(int(rows[idx][0])-int(rows[0][0]))/1e9})
Path('vamp-original-chapters.json').write_text(json.dumps(chapters,indent=2))

seconds=(int(rows[-1][0])-int(rows[0][0]))/1e9
stats={'captured_frames':len(rows),'duration_seconds':seconds,'average_captured_fps':(len(rows)-1)/seconds,'synthetic_interpolation':False,'clean':os.environ.get('VAMP_CLEAN')=='true','width':int(os.environ.get('VAMP_WIDTH','960')),'height':int(os.environ.get('VAMP_HEIGHT','540'))}
Path('vamp-original-capture-stats.json').write_text(json.dumps(stats,indent=2))
print(json.dumps(stats))
