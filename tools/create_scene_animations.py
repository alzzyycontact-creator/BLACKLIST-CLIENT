"""Generate the ten loopable, authored Blacklist scene animations.

A loop includes entrance, idle and exit. Frame 0 and 119 are neutral to avoid
jumping at the seam. Values use Minecraft model radians and model-space units.
"""
import json
from pathlib import Path

ROOT = Path('src/main/resources/assets/blacklist/emotes')
# scene -> (body pose, right/left arms, right/left legs, head, animated channel)
# BODY y is in blocks; limb origins remain the model's own defaults.
SCENES = {
 'bl_throne': ('BL Throne', {'y':.16}, {'pitch':-.22,'roll':-.14}, {'pitch':-.22,'roll':.14}, {'pitch':-1.32,'bend':.9}, {'pitch':-1.32,'bend':.9}, {'pitch':.06}, ('head','yaw',.15)),
 'cloud_sleep': ('Cloud Sleep', {'x':-1.8,'y':-1.45,'roll':1.52,'z':.0}, {'pitch':-1.15,'roll':-.35}, {'pitch':-.9,'roll':.35}, {'pitch':.04}, {'pitch':-.05}, {'roll':.16}, ('body','y',.04)),
 'hover': ('Hover', {'y':-.48}, {'pitch':-.25,'roll':-.6}, {'pitch':-.25,'roll':.6}, {'pitch':-1.0,'roll':.42,'bend':1.15}, {'pitch':-1.0,'roll':-.42,'bend':1.15}, {'pitch':.04}, ('body','y',.08)),
 'chill_bench': ('Chill Bench', {'y':.13}, {'pitch':-.24,'roll':-.2}, {'pitch':-.24,'roll':.2}, {'pitch':-1.25,'bend':.45}, {'pitch':-1.25,'bend':.45}, {'pitch':-.04}, ('rightLeg','pitch',.25)),
 'bl_wings': ('BL Wings', {'y':-.22,'pitch':-.35}, {'pitch':-.4,'roll':-1.0}, {'pitch':-.4,'roll':1.0}, {'pitch':.2}, {'pitch':-.2}, {'pitch':-.1}, ('body','y',.08)),
 'moon_seat': ('Moon Seat', {'y':.06}, {'pitch':-.3,'roll':-.18}, {'pitch':-.3,'roll':.18}, {'pitch':-1.3,'bend':.8}, {'pitch':-1.3,'bend':.8}, {'yaw':.12}, ('head','roll',.1)),
 'desk_vibe': ('Desk Vibe', {'y':.15,'pitch':.1}, {'pitch':-1.05,'roll':-.12}, {'pitch':-1.05,'roll':.12}, {'pitch':-1.28,'bend':.8}, {'pitch':-1.28,'bend':.8}, {'pitch':.08}, ('head','pitch',.18)),
 'portal_lean': ('Portal Lean', {'roll':-.16,'z':.05}, {'pitch':-.15,'roll':-.55}, {'pitch':-.6,'roll':.35}, {'pitch':.06}, {'pitch':-.16,'roll':.12}, {'roll':.12}, ('head','yaw',.16)),
 'floating_crown': ('Floating Crown', {'y':-.35}, {'pitch':-.2,'roll':-.45}, {'pitch':-.2,'roll':.45}, {'pitch':.12}, {'pitch':-.12}, {'pitch':.03}, ('body','y',.06)),
 'campfire_rest': ('Campfire Rest', {'y':.23,'yaw':-.24}, {'pitch':-.4,'roll':-.3}, {'pitch':-.4,'roll':.3}, {'pitch':-1.15,'roll':.18,'bend':1.1}, {'pitch':-1.15,'roll':-.18,'bend':1.1}, {'yaw':.24}, ('head','pitch',.1)),
}
for key,(label,body,ra,la,rl,ll,head,variation) in SCENES.items():
    poses={'body':body,'rightArm':ra,'leftArm':la,'rightLeg':rl,'leftLeg':ll,'head':head}
    parts={part:dict(channels) for part,channels in poses.items()}
    parts[variation[0]].setdefault(variation[1], 0)
    moves=[]
    def add(t,part,values): moves.append({'tick':t,'easing':'EASEINOUTSINE',part:values})
    # Explicit rest at start/end ensures a repeated mount/dismount rather than a snap.
    for part, values in parts.items():
        add(0,part,{k:0 for k in values})
        add(20,part,values)
        mid=values.copy()
        if variation[0] == part: mid[variation[1]] = values.get(variation[1],0) + variation[2]
        add(42,part,mid)
        add(64,part,values)
        add(86,part,mid)
        add(99,part,values)
        add(119,part,{k:0 for k in values})
    for tick,size in ([(0,0),(8,0),(20,1),(42,.85),(64,1),(86,.85),(99,1),(111,0),(119,0)] if key == 'bl_wings' else [(0,0),(8,0),(20,1),(99,1),(111,0),(119,0)]): add(tick,'prop',{'scale':size})
    data={'version':3,'name':label,'author':'Blacklist','description':'Distinct scene animation with smooth entrance, idle and exit',
          'emote':{'isLoop':True,'returnTick':0,'beginTick':0,'endTick':119,'stopTick':120,'degrees':False,'moves':moves}}
    (ROOT/(key+'.json')).write_text(json.dumps(data,separators=(',',':'))+'\n')
