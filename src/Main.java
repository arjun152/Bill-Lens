package com.billlens.app;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.util.Base64;import android.webkit.*;import java.io.*;
public class Main extends Activity{
 WebView w;ValueCallback<Uri[]> chooser;byte[] pending;Uri shared;
 public void onCreate(Bundle b){super.onCreate(b);
  getWindow().setStatusBarColor(0xff101012);getWindow().setNavigationBarColor(0xff101012);
  w=new WebView(this);w.setBackgroundColor(0xff101012);setContentView(w);
  w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setAllowFileAccess(false);
  w.addJavascriptInterface(this,"Android");
  w.setWebViewClient(new WebViewClient(){
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    Uri u=r.getUrl();if(!"app.local".equals(u.getHost()))return null;
    String p=u.getPath().substring(1);if(p.isEmpty())p="index.html";
    try{if(p.equals("shared"))return new WebResourceResponse(getContentResolver().getType(shared),null,getContentResolver().openInputStream(shared));
     return new WebResourceResponse(p.endsWith(".html")?"text/html":p.endsWith(".js")?"application/javascript":"application/octet-stream",p.endsWith(".gz")?null:"utf-8",getAssets().open(p.endsWith(".gz")?p+".bin":p));
    }catch(Exception e){return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));}
   }
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    if("app.local".equals(r.getUrl().getHost()))return false;
    try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;
   }
   public void onPageFinished(WebView v,String u){take();}
  });
  w.setWebChromeClient(new WebChromeClient(){
   public void onPermissionRequest(PermissionRequest r){r.grant(r.getResources());}
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams f){
    if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;
    Intent i=new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
    String a=java.util.Arrays.toString(f.getAcceptTypes());
    if(!a.contains("json"))i.putExtra(Intent.EXTRA_MIME_TYPES,a.contains("pdf")?new String[]{"image/*","application/pdf"}:new String[]{"image/*"});
    startActivityForResult(i,1);return true;
   }
  });
  if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.CAMERA","android.permission.POST_NOTIFICATIONS"},0);else requestPermissions(new String[]{"android.permission.CAMERA"},0);
  keep(getIntent());w.loadUrl("https://app.local/index.html");
  Updater.check(this);
 }
 void keep(Intent i){if(Intent.ACTION_SEND.equals(i.getAction())){Uri u=i.getParcelableExtra(Intent.EXTRA_STREAM);if(u!=null&&"content".equals(u.getScheme()))shared=u;}}
 void take(){if(shared!=null)w.evaluateJavascript("takeShared()",null);}
 protected void onNewIntent(Intent i){super.onNewIntent(i);keep(i);take();}
 protected void onActivityResult(int q,int code,Intent d){
  if(q==1&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(code,d));chooser=null;}
  if(q==2&&code==RESULT_OK&&pending!=null)try{OutputStream o=getContentResolver().openOutputStream(d.getData());o.write(pending);o.close();}catch(Exception e){}
 }
 public void onBackPressed(){w.evaluateJavascript("hwBack()",new ValueCallback<String>(){public void onReceiveValue(String s){if(!"true".equals(s))moveTaskToBack(true);}});}
 @JavascriptInterface public void schedule(String j){Alarms.set(this,j);}
 @JavascriptInterface public void askNotify(){if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},0);}
 @JavascriptInterface public void save(String name,String mime,String data){pending=Base64.decode(data,0);startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name),2);}
}
