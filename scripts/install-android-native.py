#!/usr/bin/env python3
from pathlib import Path
import shutil

src = Path("android-template")
dst = Path("android/app/src/main")
java = dst / "java/com/zenoffice/suhendra"
java.mkdir(parents=True, exist_ok=True)

shutil.copy2(src / "FileSavePlugin.java", java / "FileSavePlugin.java")
shutil.copy2(src / "MainActivity.java", java / "MainActivity.java")

manifest = dst / "AndroidManifest.xml"
s = manifest.read_text(encoding="utf-8")
permission = '<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" />'
if "android.permission.MANAGE_EXTERNAL_STORAGE" not in s:
    start = s.find("<manifest")
    end = s.find(">", start)
    if start < 0 or end < 0:
        raise SystemExit("Cannot locate opening manifest tag")
    s = s[:end + 1] + "\n    " + permission + s[end + 1:]
manifest.write_text(s, encoding="utf-8")
