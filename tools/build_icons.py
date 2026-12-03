#!/usr/bin/env python3
"""Build the known-firmware incremental icon patch locally; never install."""
import argparse, hashlib, json, re, subprocess, tempfile, zipfile
from pathlib import Path
p=argparse.ArgumentParser(description=__doc__)
for arg in ['base','android-jar','ecj','dx','dexlib','apksigner','key','cert','output']:
 p.add_argument('--'+arg,required=True,type=Path)
p.add_argument('--java',default='java')
a=p.parse_args(); root=Path(__file__).resolve().parents[1]
expected='7d66605b8f26cc43dc129933b51f804424c23506d8dafc27a2f70453c2c1744a'
if hashlib.sha256(a.base.read_bytes()).hexdigest()!=expected:
 p.error('Unsupported base APK. This incremental patch requires the documented pre-icons native launcher, not a stock APK.')
for name,value in vars(a).items():
 if isinstance(value,Path) and name!='output' and not value.is_file():p.error('Missing input: '+str(value))
if a.output.exists():p.error('Output already exists; choose a new path')
def run(args):
 subprocess.run([str(x) for x in args],check=True,timeout=180)
def signer(path):
 text=subprocess.check_output([a.java,'-jar',str(a.apksigner),'verify','--print-certs',str(path)],text=True)
 return re.search(r'certificate SHA-256 digest: ([0-9a-f]+)',text).group(1)
with tempfile.TemporaryDirectory(prefix='tbox-icons-') as tmp:
 w=Path(tmp);classes=w/'classes';classes.mkdir();host=w/'host';host.mkdir()
 patch=root/'patches/launcher/icons'
 sources=list((patch/'src').rglob('*.java'))+list((patch/'stubs').rglob('*.java'))
 run([a.java,'-jar',a.ecj,'-source','1.6','-target','1.6','-proc:none','-bootclasspath',a.android_jar,'-d',classes,*sources])
 with zipfile.ZipFile(w/'patch.zip','w') as z:
  for f in classes.rglob('*.class'):
   if 'com/android/systemui/shared/recents/model' not in str(f):z.write(f,f.relative_to(classes))
 run([a.java,'-cp',a.dx,'com.android.dx.command.Main','--dex','--output='+str(w/'patch.dex'),w/'patch.zip'])
 with zipfile.ZipFile(a.base) as z:(w/'original.dex').write_bytes(z.read('classes2.dex'))
 run([a.java,'-jar',a.ecj,'-17','-proc:none','-cp',a.dexlib,'-d',host,patch/'PatchIcons.java'])
 import os
 run([a.java,'-cp',str(host)+os.pathsep+str(a.dexlib),'PatchIcons',w/'original.dex',w/'patch.dex',w/'patched.dex'])
 with zipfile.ZipFile(a.base) as src,zipfile.ZipFile(w/'aligned.apk','w') as dst:
  for e in src.infolist():
   if re.fullmatch(r'META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC))',e.filename,re.I):continue
   if e.compress_type==zipfile.ZIP_STORED:
    alignment=4096 if e.filename.endswith('.so') else 4
    pos=dst.fp.tell()+30+len(e.filename.encode())+len(e.extra);pad=(-pos)%alignment
    if pad:
     if pad<4:pad+=alignment
     e.extra+=bytes.fromhex('feff')+(pad-4).to_bytes(2,'little')+bytes(pad-4)
   dst.writestr(e,(w/'patched.dex').read_bytes() if e.filename=='classes2.dex' else src.read(e.filename))
 candidate=w/'candidate.apk'
 run([a.java,'-jar',a.apksigner,'sign','--key',a.key,'--cert',a.cert,'--v1-signing-enabled','false','--v2-signing-enabled','false','--v3-signing-enabled','true','--v4-signing-enabled','false','--out',candidate,w/'aligned.apk'])
 if signer(candidate)!=signer(a.base):raise RuntimeError('Signer mismatch; refusing output')
 with zipfile.ZipFile(a.base) as old,zipfile.ZipFile(candidate) as new:
  oldnames={n for n in old.namelist() if not n.startswith('META-INF/')}
  newnames={n for n in new.namelist() if not n.startswith('META-INF/')}
  if oldnames!=newnames:raise RuntimeError('Unexpected APK entry changes')
  changed=[n for n in oldnames if old.read(n)!=new.read(n)]
  if changed!=['classes2.dex']:raise RuntimeError('Unexpected changed entries: '+str(changed))
 a.output.parent.mkdir(parents=True,exist_ok=True)
 import shutil
 shutil.copyfile(candidate,a.output)
 print(json.dumps({'output':str(a.output),'sha256':hashlib.sha256(a.output.read_bytes()).hexdigest(),'matching_signer':True,'changed_entries':changed,'installed':False},indent=2))
