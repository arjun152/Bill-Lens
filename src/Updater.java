package com.billlens.app;
import android.app.*;import android.content.*;import android.net.Uri;
import java.io.*;import java.net.*;import org.json.*;

/** Checks GitHub Releases for a newer build and offers to download it. */
final class Updater{
 private static final String LATEST="https://api.github.com/repos/arjun152/Bill-Lens/releases/latest";

 static void check(final Activity a){
  new Thread(new Runnable(){public void run(){
   try{
    HttpURLConnection c=(HttpURLConnection)new URL(LATEST).openConnection();
    c.setConnectTimeout(8000);c.setReadTimeout(8000);
    c.setRequestProperty("Accept","application/vnd.github+json");
    ByteArrayOutputStream out=new ByteArrayOutputStream();
    try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];for(int n;(n=in.read(b))>0;)out.write(b,0,n);}
    JSONObject r=new JSONObject(out.toString("UTF-8"));
    int latest=Integer.parseInt(r.getString("tag_name").substring(1));
    if(latest<=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionCode)return;
    final String url=r.getJSONArray("assets").getJSONObject(0).getString("browser_download_url");
    a.runOnUiThread(new Runnable(){public void run(){
     if(a.isFinishing()||a.isDestroyed())return;
     new AlertDialog.Builder(a).setTitle("Update available")
      .setMessage("A new version of BillLens is ready. Download it, then open the file to install. Your data is kept.")
      .setNegativeButton("Later",null)
      .setPositiveButton("Download",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){
       try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){}
      }}).show();
    }});
   }catch(Exception e){/* Offline or no release yet: stay silent. */}
  }}).start();
 }
}
