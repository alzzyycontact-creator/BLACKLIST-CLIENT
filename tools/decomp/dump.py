import sys, zipfile, json, os
sys.path.insert(0, os.path.dirname(__file__))
import classfile

jar = sys.argv[1]
out = sys.argv[2]
only = sys.argv[3] if len(sys.argv) > 3 else None

z = zipfile.ZipFile(jar)
os.makedirs(out, exist_ok=True)
index = {}
for name in z.namelist():
    if not name.endswith('.class'):
        continue
    if only and only not in name:
        continue
    try:
        cls = classfile.parse(z.read(name))
    except Exception as e:
        continue
    cp = cls['cp']
    strings = []
    for i, e in enumerate(cp.e):
        if e and e[0] == 8:
            s = cp.utf8(e[1])
            if s and s not in strings:
                strings.append(s)
    methods = []
    for m, code, ms, ml, ex in classfile.methods_with_code(cls):
        methods.append(dict(name=m['name'], desc=m['desc'], acc=m['acc'],
                            size=len(code)))
    index[name] = dict(
        this=cls['this'], sup=cls['sup'], ifaces=cls['ifaces'],
        acc=cls['acc'], major=cls['major'],
        fields=[dict(name=f['name'], desc=f['desc'], acc=f['acc']) for f in cls['fields']],
        methods=methods,
        strings=strings,
    )

with open(os.path.join(out, 'index.json'), 'w') as fh:
    json.dump(index, fh, indent=1)
print('classes:', len(index))
