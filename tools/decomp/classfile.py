"""Minimal JVM class-file reader: enough to recover signatures and constants."""
import struct

MAGIC = 0xCAFEBABE

def u1(d,o): return d[o],o+1
def u2(d,o): return struct.unpack_from('>H',d,o)[0],o+2
def u4(d,o): return struct.unpack_from('>I',d,o)[0],o+4

class ConstantPool:
    def __init__(self, entries):
        self.e = entries
    def get(self, i):
        if i <= 0 or i >= len(self.e): return None
        return self.e[i]
    def utf8(self, i):
        v = self.get(i)
        return v[1] if v and v[0]==1 else None
    def cls(self, i):
        v = self.get(i)
        if not v: return None
        if v[0]==7: return self.utf8(v[1])
        return None

def parse(data):
    if len(data)<10: raise ValueError('short')
    magic,o = u4(data,0)
    if magic != MAGIC: raise ValueError('not a class')
    minor,o = u2(data,o); major,o = u2(data,o)
    count,o = u2(data,o)
    entries=[None]*count
    i=1
    while i<count:
        tag,o = u1(data,o)
        if tag==1:
            ln,o = u2(data,o); entries[i]=(1,data[o:o+ln].decode('utf-8','replace')); o+=ln
        elif tag==7: a,o=u2(data,o); entries[i]=(7,a)
        elif tag==8: a,o=u2(data,o); entries[i]=(8,a)
        elif tag in (9,10,11): a,o=u2(data,o); b,o=u2(data,o); entries[i]=(tag,a,b)
        elif tag==12: a,o=u2(data,o); b,o=u2(data,o); entries[i]=(12,a,b)
        elif tag in (3,4): a,o=u4(data,o); entries[i]=(tag,a)
        elif tag in (5,6): a,o=u4(data,o); b,o=u4(data,o); entries[i]=(tag,a,b); i+=1
        elif tag==15: a,o=u1(data,o); b,o=u2(data,o); entries[i]=(15,a,b)
        elif tag==16: a,o=u2(data,o); entries[i]=(16,a)
        elif tag in (17,18): a,o=u2(data,o); b,o=u2(data,o); entries[i]=(tag,a,b)
        elif tag==19 or tag==20: a,o=u2(data,o); entries[i]=(tag,a)
        else: raise ValueError('tag %d'%tag)
        i+=1
    cp=ConstantPool(entries)
    acc,o = u2(data,o); this,o = u2(data,o); sup,o = u2(data,o)
    ni,o = u2(data,o)
    ifaces=[]
    for _ in range(ni):
        x,o=u2(data,o); ifaces.append(cp.cls(x))
    def skip_attrs(o):
        n,o=u2(data,o)
        out=[]
        for _ in range(n):
            ni_,o=u2(data,o); ln,o=u4(data,o)
            out.append((cp.utf8(ni_), data[o:o+ln])); o+=ln
        return out,o
    fields=[]
    nf,o=u2(data,o)
    for _ in range(nf):
        fa,o=u2(data,o); fn,o=u2(data,o); fd,o=u2(data,o)
        at,o=skip_attrs(o)
        fields.append(dict(acc=fa,name=cp.utf8(fn),desc=cp.utf8(fd),attrs=at))
    methods=[]
    nm,o=u2(data,o)
    for _ in range(nm):
        ma,o=u2(data,o); mn,o=u2(data,o); md,o=u2(data,o)
        at,o=skip_attrs(o)
        methods.append(dict(acc=ma,name=cp.utf8(mn),desc=cp.utf8(md),attrs=at))
    cattrs,o=skip_attrs(o)
    return dict(cp=cp,acc=acc,this=cp.cls(this),sup=cp.cls(sup),ifaces=ifaces,
                fields=fields,methods=methods,attrs=cattrs,major=major)


# ----------------------------------------------------------------- code attribute

def methods_with_code(cls):
    """Yield (method, code bytes, max_stack, max_locals, exception_table)."""
    for m in cls['methods']:
        for (name, blob) in m['attrs']:
            if name == 'Code' and blob:
                ms = struct.unpack_from('>H', blob, 0)[0]
                ml = struct.unpack_from('>H', blob, 2)[0]
                clen = struct.unpack_from('>I', blob, 4)[0]
                code = blob[8:8+clen]
                o = 8 + clen
                n_ex = struct.unpack_from('>H', blob, o)[0]
                # skip the handler table; the control-flow rebuild handles try blocks
                yield m, code, ms, ml, n_ex
            break


OPCODES = {
 0:'nop',1:'aconst_null',2:'iconst_m1',3:'iconst_0',4:'iconst_1',5:'iconst_2',6:'iconst_3',
 7:'iconst_4',8:'iconst_5',9:'lconst_0',10:'lconst_1',11:'fconst_0',12:'fconst_1',
 13:'fconst_2',14:'dconst_0',15:'dconst_1',16:'bipush',17:'sipush',18:'ldc',19:'ldc_w',
 20:'ldc2_w',21:'iload',22:'lload',23:'fload',24:'dload',25:'aload',26:'iload_0',
 27:'iload_1',28:'iload_2',29:'iload_3',30:'lload_0',31:'lload_1',32:'lload_2',33:'lload_3',
 34:'fload_0',35:'fload_1',36:'fload_2',37:'fload_3',38:'dload_0',39:'dload_1',40:'dload_2',
 41:'dload_3',42:'aload_0',43:'aload_1',44:'aload_2',45:'aload_3',46:'iaload',47:'laload',
 48:'faload',49:'daload',50:'aaload',51:'baload',52:'caload',53:'saload',54:'istore',
 55:'lstore',56:'fstore',57:'dstore',58:'astore',59:'istore_0',60:'istore_1',61:'istore_2',
 62:'istore_3',63:'lstore_0',64:'lstore_1',65:'lstore_2',66:'lstore_3',67:'fstore_0',
 68:'fstore_1',69:'fstore_2',70:'fstore_3',71:'dstore_0',72:'dstore_1',73:'dstore_2',
 74:'dstore_3',75:'astore_0',76:'astore_1',77:'astore_2',78:'astore_3',79:'iastore',
 80:'lastore',81:'fastore',82:'dastore',83:'aastore',84:'bastore',85:'castore',86:'sastore',
 87:'pop',88:'pop2',89:'dup',90:'dup_x1',91:'dup_x2',92:'dup2',93:'dup2_x1',94:'dup2_x2',
 95:'swap',96:'iadd',97:'ladd',98:'fadd',99:'dadd',100:'isub',101:'lsub',102:'fsub',
 103:'dsub',104:'imul',105:'lmul',106:'fmul',107:'dmul',108:'idiv',109:'ldiv',110:'fdiv',
 111:'ddiv',112:'irem',113:'lrem',114:'frem',115:'drem',116:'ineg',117:'lneg',118:'fneg',
 119:'dneg',120:'ishl',121:'lshl',122:'ishr',123:'lshr',124:'iushr',125:'lushr',126:'iand',
 127:'land',128:'ior',129:'lor',130:'ixor',131:'lxor',132:'iinc',133:'i2l',134:'i2f',
 135:'i2d',136:'l2i',137:'l2f',138:'l2d',139:'f2i',140:'f2l',141:'f2d',142:'d2i',143:'d2l',
 144:'d2f',145:'i2b',146:'i2c',147:'i2s',148:'lcmp',149:'fcmpl',150:'fcmpg',151:'dcmpl',
 152:'dcmpg',153:'ifeq',154:'ifne',155:'iflt',156:'ifge',157:'ifgt',158:'ifle',159:'if_icmpeq',
 160:'if_icmpne',161:'if_icmplt',162:'if_icmpge',163:'if_icmpgt',164:'if_icmple',165:'if_acmpeq',
 166:'if_acmpne',167:'goto',168:'jsr',169:'ret',170:'tableswitch',171:'lookupswitch',
 172:'ireturn',173:'lreturn',174:'freturn',175:'dreturn',176:'areturn',177:'return',
 178:'getstatic',179:'putstatic',180:'getfield',181:'putfield',182:'invokevirtual',
 183:'invokespecial',184:'invokestatic',185:'invokeinterface',186:'invokedynamic',
 187:'new',188:'newarray',189:'anewarray',190:'arraylength',191:'athrow',192:'checkcast',
 193:'instanceof',194:'monitorenter',195:'monitorexit',196:'wide',197:'multianewarray',
 198:'ifnull',199:'ifnonnull',200:'goto_w',201:'jsr_w'}

NO_OPERAND = set(range(0,16)) | set(range(26,54)) | set(range(59,79)) | set(range(87,96)) \
    | set(range(96,132)) | set(range(133,148)) | {148,149,150,151,152,172,173,174,175,176,177,
    190,191,194,195}
BRANCH2 = {153,154,155,156,157,158,159,160,161,162,163,164,165,166,167,168,169,198,199}


def disassemble(code):
    """Split a code array into (offset, opcode, operands) triples."""
    out=[]; o=0; n=len(code)
    while o < n:
        start=o; op=code[o]; o+=1
        name=OPCODES.get(op,'?%d'%op)
        if op in NO_OPERAND:
            out.append((start,op,name,[])); continue
        if op in (16,21,22,23,24,25,54,55,56,57,58,169):
            out.append((start,op,name,[code[o]])); o+=1; continue
        if op==17:
            out.append((start,op,name,[struct.unpack_from('>h',code,o)[0]])); o+=2; continue
        if op==132:
            a=code[o]; b=struct.unpack_from('>b',code,o+1)[0]
            out.append((start,op,name,[a,b])); o+=2; continue
        if op in (18,):
            out.append((start,op,name,[code[o]])); o+=1; continue
        if op in (19,20,178,179,180,181,182,183,184,187,189,192,193):
            out.append((start,op,name,[struct.unpack_from('>H',code,o)[0]])); o+=2; continue
        if op==185:
            idx=struct.unpack_from('>H',code,o)[0]; cnt=code[o+2]
            out.append((start,op,name,[idx,cnt])); o+=4; continue
        if op==186:
            idx=struct.unpack_from('>H',code,o)[0]
            out.append((start,op,name,[idx])); o+=4; continue
        if op in (188,):
            out.append((start,op,name,[code[o]])); o+=1; continue
        if op==197:
            idx=struct.unpack_from('>H',code,o)[0]; dims=code[o+2]
            out.append((start,op,name,[idx,dims])); o+=3; continue
        if op in BRANCH2:
            tgt=struct.unpack_from('>h',code,o)[0]+start
            out.append((start,op,name,[tgt])); o+=2; continue
        if op in (200,201):
            tgt=struct.unpack_from('>i',code,o)[0]+start
            out.append((start,op,name,[tgt])); o+=4; continue
        if op==170:
            pad=(4-((o)%4))%4; o+=pad
            default,low,high=struct.unpack_from('>iii',code,o); o+=12
            for _ in range(high-low+1):
                struct.unpack_from('>i',code,o)[0]; o+=4
            out.append((start,op,name,[])); continue
        if op==171:
            pad=(4-((o)%4))%4; o+=pad
            default,np_=struct.unpack_from('>ii',code,o); o+=8
            o+=np_*8
            out.append((start,op,name,[])); continue
        if op==196:
            o+=4; out.append((start,op,name,[])); continue
        out.append((start,op,name,[]))
    return out
