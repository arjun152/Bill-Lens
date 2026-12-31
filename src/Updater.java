package com.billlens.app;
import android.app.*;import android.content.*;import android.content.pm.PackageInstaller;import android.net.Uri;import android.provider.Settings;
import java.io.*;import java.net.*;import org.json.*;

/** Checks GitHub Releases for a newer build, downloads it in the app and hands it to Android's installer. */
final class Updater{
 private static final String LATEST="https://api.github.com/repos/arjun152/Bill-Lens/releases/latest";

 static void check(final Activity a){
  new Thread(new Runnable(){public void run(){
   try{
    HttpURLConnection c=open(LATEST);
    c.setRequestProperty("Accept","application/vnd.github+json");
    ByteArrayOutputStream out=new ByteArrayOutputStream();
    try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];for(int n;(n=in.read(b))>0;)out.write(b,0,n);}
    JSONObject r=new JSONObject(out.toString("UTF-8"));
    int latest=Integer.parseInt(r.getString("tag_name").substring(1));
    if(latest<=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionCode)return;
    JSONArray files=r.getJSONArray("assets");
    for(int i=0;i<files.length();i++){
     JSONObject f=files.getJSONObject(i);
     if("BillLens.apk".equals(f.getString("name"))){offer(a,f.getString("browser_download_url"));return;}
    }
   }catch(Exception e){/* Offline or no release yet: stay silent. */}
  }}).start();
 }

 private static HttpURLConnection open(String url)throws IOException{
  HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
  c.setConnectTimeout(8000);c.setReadTimeout(20000);return c;
 }

 private static void offer(final Activity a,final String url){
  a.runOnUiThread(new Runnable(){public void run(){
   if(a.isFinishing()||a.isDestroyed())return;
   new AlertDialog.Builder(a).setTitle("Update available")
    .setMessage("A new version of BillLens is ready. Your data is kept.")
    .setNegativeButton("Later",null)
    .setPositiveButton("Update",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){start(a,url);}})
    .show();
  }});
 }

 private static void start(final Activity a,final String url){
  if(!a.getPackageManager().canRequestPackageInstalls()){
   new AlertDialog.Builder(a).setTitle("Allow updates")
    .setMessage("Turn on \"Allow from this source\" for BillLens, come back, then tap Continue.")
    .setNegativeButton("Later",null)
    .setNeutralButton("Open settings",null)
    .setPositiveButton("Continue",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){start(a,url);}})
    .show().getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new android.view.View.OnClickListener(){public void onClick(android.view.View v){
     a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())));
    }});
   return;
  }
  final ProgressDialog bar=new ProgressDialog(a);
  bar.setMessage("Downloading update");bar.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);bar.setMax(100);bar.setCancelable(false);bar.show();
  new Thread(new Runnable(){public void run(){
   PackageInstaller.Session s=null;
   try{
    PackageInstaller pi=a.getPackageManager().getPackageInstaller();
    PackageInstaller.SessionParams p=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
    p.setAppPackageName(a.getPackageName());
    int id=pi.createSession(p);s=pi.openSession(id);
    HttpURLConnection c=open(url);
    long total=c.getContentLength(),done=0;
    try(InputStream in=c.getInputStream();OutputStream out=s.openWrite("update.apk",0,-1)){
     byte[] b=new byte[65536];
     for(int n;(n=in.read(b))>0;){out.write(b,0,n);done+=n;if(total>0)bar.setProgress((int)(done*100/total));}
     s.fsync(out);
    }
    if(total>0&&done!=total)throw new IOException("Incomplete download");
    // 0x02000000 is FLAG_MUTABLE: the installer adds the result to this intent.
    PendingIntent result=PendingIntent.getBroadcast(a,id,new Intent(a,InstallReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|0x02000000);
    s.commit(result.getIntentSender());s.close();
    close(a,bar,null);
   }catch(Exception e){
    if(s!=null)try{s.abandon();}catch(Exception x){}
    close(a,bar,"Update failed. Check your connection and try again.");
   }
  }}).start();
 }

 private static void close(final Activity a,final ProgressDialog bar,final String message){
  a.runOnUiThread(new Runnable(){public void run(){
   if(a.isDestroyed())return;
   bar.dismiss();
   if(message!=null)android.widget.Toast.makeText(a,message,android.widget.Toast.LENGTH_LONG).show();
  }});
 }
}
