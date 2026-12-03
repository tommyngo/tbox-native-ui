#!/usr/bin/env python3
"""Check tracked files; allow only reviewed screenshot bytes as binary assets."""
from pathlib import Path
import subprocess, json, hashlib
root=Path(__file__).resolve().parents[1]
images=json.loads((root/'docs/screenshots/approved-images.json').read_text())
files=subprocess.check_output(['git','ls-files','-z'],cwd=root).decode().split('\0')
for name in filter(None,files):
 p=root/name
 if name in images:
  assert p.suffix=='.png' and p.read_bytes().startswith(bytes.fromhex('89504e470d0a1a0a')),name
  assert hashlib.sha256(p.read_bytes()).hexdigest()==images[name],name
  continue
 assert p.suffix.lower() not in {'.apk','.dex','.class','.jar','.pk8','.pem','.jks','.keystore','.db','.png','.jpg','.zip'},name
 assert not any(x in p.read_text() for x in ['-----BEGIN '+'PRIVATE KEY-----','-----BEGIN RSA '+'PRIVATE KEY-----','/'+'Users/','870'+'e2844']),name
print('PASS: source/docs and reviewed screenshots only; no forbidden artifacts or known private identifiers')
