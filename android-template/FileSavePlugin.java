package com.zenoffice.suhendra;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Environment;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.util.Base64;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.*;
import java.nio.file.*;
import java.util.*;

@CapacitorPlugin(name = "FileSave")
public class FileSavePlugin extends Plugin {
  private File root() { return Environment.getExternalStorageDirectory(); }
  private boolean allowed() { return Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager(); }
  private File safe(String rel) throws Exception {
    File f = new File(root(), rel == null ? "" : rel);
    String base = root().getCanonicalPath(), p = f.getCanonicalPath();
    if (!p.equals(base) && !p.startsWith(base + File.separator)) throw new Exception("Invalid path");
    return f;
  }
  private JSObject entry(File f) {
    JSObject o = new JSObject(); o.put("name", f.getName()); o.put("dir", f.isDirectory());
    o.put("size", f.isFile() ? f.length() : 0); o.put("modified", f.lastModified()); return o;
  }
  private void require(PluginCall c) { if (!allowed()) c.reject("Izin akses semua file belum diberikan"); }
  @PluginMethod public void hasAllFiles(PluginCall c) { JSObject o=new JSObject(); o.put("ok",allowed()); c.resolve(o); }
  @PluginMethod public void requestAllFiles(PluginCall c) {
    if (Build.VERSION.SDK_INT >= 30 && !allowed()) {
      try { Intent i=new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:"+getContext().getPackageName())); getActivity().startActivity(i); }
      catch(Exception e) { try { getActivity().startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)); } catch(Exception ignored) {} }
    }
    c.resolve();
  }
  @PluginMethod public void listDir(PluginCall c) {
    require(c); if (!allowed()) return;
    try { File d=safe(c.getString("path","")); File[] fs=d.listFiles(); JSObject o=new JSObject(); com.getcapacitor.JSArray a=new com.getcapacitor.JSArray(); if(fs!=null){Arrays.sort(fs,(x,y)->x.getName().compareToIgnoreCase(y.getName())); for(File f:fs)a.put(entry(f));} o.put("entries",a); c.resolve(o); } catch(Exception e){c.reject(e.getMessage());}
  }
  @PluginMethod public void list(PluginCall c) {
    require(c); if (!allowed()) return;
    try { File d=safe("Documents/ZenOffice"); if(!d.exists()) d.mkdirs(); File[] fs=d.listFiles(); JSObject o=new JSObject(); com.getcapacitor.JSArray a=new com.getcapacitor.JSArray(); if(fs!=null) for(File f:fs) if(f.isFile()) a.put(entry(f)); o.put("files",a); c.resolve(o); }
    catch(Exception e){c.reject(e.getMessage());}
  }
  private String b64(File f) throws Exception { ByteArrayOutputStream b=new ByteArrayOutputStream(); try(InputStream in=new FileInputStream(f)){byte[] x=new byte[65536];int n;while((n=in.read(x))>0)b.write(x,0,n);} return Base64.encodeToString(b.toByteArray(),Base64.NO_WRAP); }
  @PluginMethod public void read(PluginCall c) {
    require(c); if (!allowed()) return;
    try {
      String name = c.getString("name", "");
      if (name == null || name.trim().isEmpty()) throw new Exception("Nama file kosong");
      JSObject o = new JSObject();
      o.put("data", b64(safe("Documents/ZenOffice/" + name)));
      c.resolve(o);
    } catch(Exception e) { c.reject(e.getMessage()); }
  }
  @PluginMethod public void readPath(PluginCall c) { require(c);if(!allowed())return;try{JSObject o=new JSObject();o.put("data",b64(safe(c.getString("path",c.getString("name","")))));c.resolve(o);}catch(Exception e){c.reject(e.getMessage());} }
  private void write(File f,String data,boolean overwrite) throws Exception { File p=f.getParentFile();if(p!=null)p.mkdirs();if(f.exists()&&!overwrite)throw new Exception("File already exists");byte[] b=Base64.decode(data,Base64.DEFAULT);try(FileOutputStream out=new FileOutputStream(f)){out.write(b);} }
  @PluginMethod public void save(PluginCall c) { require(c);if(!allowed())return;try{String n=c.getString("name","");File f=safe("Documents/ZenOffice/"+n);write(f,c.getString("data",""),c.getBoolean("overwrite",false));JSObject o=new JSObject();o.put("name",f.getName());o.put("path","Documents/ZenOffice/"+f.getName());c.resolve(o);}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void savePath(PluginCall c) { require(c);if(!allowed())return;try{write(safe(c.getString("path","")),c.getString("data",""),true);c.resolve();}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void renamePath(PluginCall c) { require(c);if(!allowed())return;try{File f=safe(c.getString("path",""));File dest=new File(f.getParentFile(),c.getString("name",""));if(!f.renameTo(dest))throw new Exception("Rename failed");c.resolve();}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void deletePath(PluginCall c) { require(c);if(!allowed())return;try{File f=safe(c.getString("path",""));if(f.isDirectory()){File[] a=f.listFiles();if(a!=null&&a.length>0)throw new Exception("Folder not empty");}if(!f.delete())throw new Exception("Delete failed");c.resolve();}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void makeDir(PluginCall c) { require(c);if(!allowed())return;try{File d=safe(c.getString("path",""));File n=new File(d,c.getString("name",""));if(!n.mkdirs()&&!n.isDirectory())throw new Exception("Create folder failed");c.resolve();}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void listVolumes(PluginCall c) { JSObject o=new JSObject();com.getcapacitor.JSArray a=new com.getcapacitor.JSArray();JSObject v=new JSObject();v.put("id","internal");v.put("path","");v.put("label","Internal storage");a.put(v);o.put("volumes",a);c.resolve(o); }
  @PluginMethod public void storageInfo(PluginCall c) { File f=root();JSObject o=new JSObject();o.put("free",f.getUsableSpace());o.put("total",f.getTotalSpace());c.resolve(o); }
  @PluginMethod public void searchFiles(PluginCall c) { require(c);if(!allowed())return;try{String q=c.getString("query","").toLowerCase(Locale.ROOT);File start=safe(c.getString("path",""));com.getcapacitor.JSArray a=new com.getcapacitor.JSArray();ArrayDeque<File> todo=new ArrayDeque<>();todo.add(start);int count=0;while(!todo.isEmpty()&&count<2000){File d=todo.removeFirst();File[] fs=d.listFiles();if(fs==null)continue;for(File f:fs){if(f.getName().toLowerCase(Locale.ROOT).contains(q)){a.put(entry(f));count++;}if(f.isDirectory()&&todo.size()<500)todo.add(f);if(count>=2000)break;}}JSObject o=new JSObject();o.put("entries",a);o.put("truncated",count>=2000);c.resolve(o);}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void thumb(PluginCall c) { require(c);if(!allowed())return;try{Bitmap b=BitmapFactory.decodeFile(safe(c.getString("path","")).getAbsolutePath());if(b==null)throw new Exception("Unsupported image");int max=c.getInt("size",128);float scale=Math.min(1f,(float)max/Math.max(b.getWidth(),b.getHeight()));Bitmap t=Bitmap.createScaledBitmap(b,Math.max(1,(int)(b.getWidth()*scale)),Math.max(1,(int)(b.getHeight()*scale)),true);ByteArrayOutputStream out=new ByteArrayOutputStream();t.compress(Bitmap.CompressFormat.JPEG,78,out);JSObject o=new JSObject();o.put("data",Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP));c.resolve(o);b.recycle();t.recycle();}catch(Exception e){c.reject(e.getMessage());} }
  @PluginMethod public void zoPickResult(PluginCall c) { c.resolve(); }
}