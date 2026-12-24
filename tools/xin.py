#!/usr/bin/env python3
# Fake input on :97 via XTest. Args: click:X,Y[,button]  key:Name[,holdsec]  move:X,Y  sleep:S  shot:file
import ctypes,sys,time,glob,os,subprocess
os.environ['XAUTHORITY']=max(glob.glob('/tmp/xvfb-run.*/Xauthority'),key=os.path.getmtime); os.environ['DISPLAY']=':97'
X=ctypes.CDLL('libX11.so.6');T=ctypes.CDLL('libXtst.so.6')
X.XOpenDisplay.restype=ctypes.c_void_p; X.XStringToKeysym.restype=ctypes.c_ulong
d=ctypes.c_void_p(X.XOpenDisplay(None)); X.XKeysymToKeycode.argtypes=[ctypes.c_void_p,ctypes.c_ulong]
for a in sys.argv[1:]:
    op,_,v=a.partition(':'); p=v.split(',')
    if op in('click','move'):
        T.XTestFakeMotionEvent(d,-1,int(p[0]),int(p[1]),0); X.XFlush(d); time.sleep(.15)
    if op=='click':
        b=int(p[2]) if len(p)>2 else 1
        T.XTestFakeButtonEvent(d,b,1,0); X.XFlush(d); time.sleep(.1); T.XTestFakeButtonEvent(d,b,0,0)
    if op=='btn':
        T.XTestFakeButtonEvent(d,int(p[0]),1,0); X.XFlush(d); time.sleep(float(p[1]) if len(p)>1 else .1); T.XTestFakeButtonEvent(d,int(p[0]),0,0)
    if op=='key':
        k=X.XKeysymToKeycode(d,X.XStringToKeysym(p[0].encode())); T.XTestFakeKeyEvent(d,k,1,0); X.XFlush(d); time.sleep(float(p[1]) if len(p)>1 else .1); T.XTestFakeKeyEvent(d,k,0,0)
    if op=='type':
        N={'@':'at',' ':'space','/':'slash',':':'colon','_':'underscore','~':'asciitilde','=':'equal','-':'minus','.':'period'}
        sh=X.XKeysymToKeycode(d,X.XStringToKeysym(b'Shift_L'))
        for ch in v:
            k=X.XKeysymToKeycode(d,X.XStringToKeysym(N.get(ch,ch).encode())); u=ch in ':_~@' or ch.isupper()
            if u: T.XTestFakeKeyEvent(d,sh,1,0)
            T.XTestFakeKeyEvent(d,k,1,0); T.XTestFakeKeyEvent(d,k,0,0)
            if u: T.XTestFakeKeyEvent(d,sh,0,0)
            X.XFlush(d); time.sleep(.03)
    X.XFlush(d); time.sleep(.2)
    if op=='sleep': time.sleep(float(v))
    if op=='shot': subprocess.run(['import','-window','root',v])
