import numpy as np
from PIL import Image, ImageFilter
rng=np.random.default_rng(1729)
W=H=256

def field(w,h):
 a=(rng.random((h,w))*255).astype('uint8')
 return np.asarray(Image.fromarray(a,'L').resize((W,H),Image.Resampling.BICUBIC).filter(ImageFilter.GaussianBlur(1.0)),dtype=float)/255
x,y=np.meshgrid(np.linspace(0,1,W),np.linspace(0,1,H))
a,b,c=field(7,10),field(15,25),field(36,56)
flow=2.6*np.sin(y*10+2*a)+1.6*(a-.5)+.7*(b-.5)
bands=.5+.5*np.sin(y*28+flow+x*9+2*b)
vein=np.maximum(0,1-np.abs(np.sin(y*17+x*5+3*a+2*b))/.15)**2
v=np.clip(.24+ .49*a+.26*b+.14*c+.16*bands+.16*vein,0,1)
stops=np.array([0,.33,.55,.78,1.])
colors=np.array([[1,18,10],[2,48,27],[3,103,55],[9,166,84],[113,238,157]])
out=np.stack([np.interp(v,stops,colors[:,i]) for i in range(3)],axis=-1).astype('uint8')
Image.fromarray(out, 'RGB').save('src/main/resources/assets/blacklist/knives/emerald.png', optimize=True)
