#!/usr/bin/env python3
from pathlib import Path
import shutil
src=Path("android-template")
dst=Path("android/app/src/main")
java=dst/"java/com/zenoffice/suhendra"
java.mkdir(parents=True,exist_ok=True)
shutil.copy2(src/"FileSavePlugin.java",java/"FileSavePlugin.java")
shutil.copy2(src/"MainActivity.java",java/"MainActivity.java")
manifest=dst/"AndroidManifest.xml"
s=manifest.read_text()
needle='<manifest'
if 'MANAGE_EXTERNAL_STORAGE' not in s:
    s=s.replace(needle, needle+'\n    <uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" />',1)
manifest.write_text(s)
