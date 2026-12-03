#!/usr/bin/env python3
"""Read-only device identity and production-mode inspection; no serial output."""
import argparse, json, subprocess
p=argparse.ArgumentParser(); p.add_argument('--serial',help='ADB target; required if multiple devices'); a=p.parse_args()
adb=['adb']+(['-s',a.serial] if a.serial else [])
def shell(*args):
 return subprocess.run(adb+['shell',*args],check=True,capture_output=True,text=True,timeout=15).stdout.strip()
props=['ro.product.model','ro.product.name','ro.build.version.release','ro.build.version.sdk','persist.sdcarplay.reverse.disable']
result={k:shell('getprop',k) for k in props};result['identity']=shell('id')
result['vehicle_mode']=result[props[-1]]=='0'
print(json.dumps(result,indent=2))
