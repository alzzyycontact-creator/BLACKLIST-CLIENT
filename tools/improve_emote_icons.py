"""Add readable illustrated prop badges to the two otherwise near-identical emote icons."""
from pathlib import Path
from PIL import Image, ImageDraw
root = Path('src/main/resources/assets/blacklist/textures/gui/emotes')
S = 4
for name in ('vape_hit','yart_hit'):
    image = Image.open(root / (name+'.png')).convert('RGBA')
    layer = Image.new('RGBA',(192*S,192*S))
    d = ImageDraw.Draw(layer)
    def line(points, fill, width): d.line([(int(x*S),int(y*S)) for x,y in points], fill=fill, width=int(width*S), joint='curve')
    def box(rect, fill, outline=None, width=1, radius=0): d.rounded_rectangle(tuple(int(x*S) for x in rect), radius=int(radius*S), fill=fill, outline=outline, width=int(width*S))
    # A compact labelled prop badge, sufficiently distinct at 44px GUI scale.
    box((8,128,66,181),(8,10,15,228),(242,245,250,235),1.5,9)
    if name == 'vape_hit':
        box((24,142,45,174),(48,54,65,255),(225,235,244,255),2,3)
        box((26,150,43,166),(56,190,222,255),(136,235,246,255),1,1)
        box((28,136,41,142),(140,155,164,255),None,1,2)
        box((31,132,38,136),(210,218,225,255),None,1,1)
        line([(29,154),(40,154)],(191,251,255,255),1)
        box((30,168,39,170),(230,63,78,255),None,1,1)
    else:
        line([(19,165),(48,148)],(25,28,32,255),9)
        line([(19,165),(42,151)],(248,239,218,255),6)
        line([(42,151),(48,148)],(245,120,39,255),6)
        line([(48,148),(50,147)],(255,202,76,255),4)
        line([(48,143),(45,139),(48,135),(45,132)],(215,224,231,235),2)
        line([(54,143),(57,139),(55,136),(58,132)],(215,224,231,210),2)
    image = Image.alpha_composite(image,layer.resize((192,192),Image.Resampling.LANCZOS))
    image.save(root / (name+'.png'), optimize=True)
