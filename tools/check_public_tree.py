#!/usr/bin/env python3
"""Fail if staged/public source includes forbidden binary or private files."""
from pathlib import Path
import subprocess
root=Path(__file__).resolve().parents[1]
files=subprocess.check_output(['git','ls-files','-z'],cwd=root).decode().split('\0')
for name in filter(None,files):
 p=root/name
 assert p.suffix.lower() not in {'.apk','.dex','.class','.jar','.pk8','.pem','.jks','.keystore','.db','.png','.jpg','.zip'},name
 assert not any(x in p.read_text() for x in ['-----BEGIN '+'PRIVATE KEY-----','-----BEGIN RSA '+'PRIVATE KEY-----','/'+'Users/','870'+'e2844']),name
print('PASS: tracked public tree contains source/docs only; no forbidden artifacts or known private identifiers')
