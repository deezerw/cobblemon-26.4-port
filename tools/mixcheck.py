#!/usr/bin/env python3
# Static check of every mixin injector: target method (name+descriptor) exists and each @At INVOKE/FIELD target occurs inside it.
import re,glob,subprocess,functools
MC=glob.glob('/home/deezer/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged-deobf/26.4/*26.4.jar')[0]
JP='/usr/lib/jvm/java-25-openjdk-amd64/bin/javap'
@functools.lru_cache(None)
def cls(n):
    o=subprocess.run([JP,'-p','-c','-s','-cp',MC,n],capture_output=True,text=True).stdout
    ms=[];cur=None;own=n.replace('.','/')
    for l in o.split('\n'):
        if re.match(r'^  \S.*;$',l) and not l.startswith('    '):
            m=re.match(r'^  .*?([\w$.<>]+)\(',l); nm=m.group(1) if m else None
            if nm: nm='<init>' if nm==n else nm.split('.')[-1]
            elif 'static {}' in l: nm='<clinit>'
            cur=[nm,None,[]]; ms.append(cur)
        elif cur and l.startswith('    descriptor:'): cur[1]=l.split()[1]
        elif cur:
            r=re.search(r'// (?:Interface)?(?:Method|Field) (.+)$',l)
            if r:
                t=r.group(1).replace('"','')
                a,_,d=t.partition(':')
                o2,_,mm=a.rpartition('.')
                cur[2].append((o2 or own,mm,d))
            r=re.search(r'// class (.+)$',l)
            if r and ' new ' in l: cur[2].append((r.group(1),'<new>',''))
    return ms
def strs(x): return re.findall(r'"((?:[^"\\]|\\.)*)"',x)
def block(s,i):
    d=0
    for j in range(i,len(s)):
        if s[j]=='(':d+=1
        elif s[j]==')':
            d-=1
            if d==0:return s[i:j+1]
bad=0;n=0
for f in sorted(glob.glob('src/main/java/**/*.java',recursive=True)):
    s=re.sub(r'(?m)^\s*//.*$','',open(f,encoding='utf-8').read()); s=re.sub(r'/\*.*?\*/','',s,flags=re.S); s=re.sub(r'"\s*\+\s*"','',s)
    mm=re.search(r'@Mixin\s*\(',s)
    if not mm: continue
    mb=block(s,mm.end()-1); imp={i.split('.')[-1]:i for i in re.findall(r'import ([\w.]+);',s)}
    tg=[]
    for c in re.findall(r'([\w.]+)\.class',mb):
        h,_,r=c.partition('.'); q=imp.get(h,c if '.' in c else h); tg.append((q+('$'+r.replace('.','$') if r and h in imp else '')))
    tg+=[x.replace('/','.') for x in strs(mb) if '/' in x or '.' in x]
    for m in re.finditer(r'@(Inject|Redirect|ModifyArgs?|ModifyVariable|ModifyConstant|ModifyExpressionValue|ModifyReturnValue|WrapOperation|WrapMethod|WrapWithCondition|ModifyReceiver)\s*\(',s):
        b=block(s,m.end()-1); n+=1
        mt=re.search(r'\bmethod\s*=\s*(\{[^}]*\}|"(?:[^"\\]|\\.)*")',b)
        ats=re.findall(r'target\s*=\s*"([^"]+)"',b); kinds=re.findall(r'(?:value\s*=\s*|@At\(\s*)"(\w+)"',b)
        for t in tg:
            C=cls(t)
            if not C: print('??? class',t,f.split('/')[-1]); bad+=1; continue
            for sp in strs(mt.group(1)) if mt else []:
                sp2=re.sub(r'^L[^;]+;','',sp); i=sp2.find('('); nm=sp2[:i] if i>=0 else sp2; de=sp2[i:] if i>=0 else None
                nm=nm.rstrip('*+')
                hit=[x for x in C if x[0]==nm and (de is None or x[1]==de)] if nm else C
                if not hit:
                    bad+=1; print('NO METHOD',f.split('/')[-1],m.group(1),sp,'| have:',[x[1] for x in C if x[0]==nm]); continue
                for a in ats:
                    q=re.match(r'(?:L([^;]+);)?([\w<>$]+)?(\(.*|:.*)?$',a)
                    if a.startswith('(') or 'NEW' in kinds: continue
                    if not q: print('?',a); continue
                    ow,mn,d=q.groups(); d=(d or '').lstrip(':')
                    if not any(any((not ow or r[0]==ow) and r[1]==mn and (not d or r[2]==d) for r in x[2]) for x in hit):
                        bad+=1; near=sorted({r[0].split('/')[-1]+'.'+r[1]+r[2] for x in hit for r in x[2] if r[1]==mn})
                        print('NO TARGET',f.split('/')[-1],m.group(1),sp[:60],'->',a,'| near:',near[:3])
print('injectors',n,'problems',bad)
