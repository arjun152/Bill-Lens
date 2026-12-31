package com.billlens.app;
import android.content.*;import android.content.pm.PackageInstaller;import android.widget.Toast;

/** Receives the installer's result and shows Android's confirmation screen. */
public final class InstallReceiver extends BroadcastReceiver{
 @Override public void onReceive(Context c,Intent i){
  int status=i.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
  if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){
   Intent confirm=i.getParcelableExtra(Intent.EXTRA_INTENT);
   if(confirm!=null)c.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }else if(status!=PackageInstaller.STATUS_SUCCESS&&status!=PackageInstaller.STATUS_FAILURE_ABORTED){
   Toast.makeText(c,"Update could not be installed.",Toast.LENGTH_LONG).show();
  }
 }
}
