package com.billlens.app;
import android.app.*;import android.content.*;import org.json.*;
public class Alarms extends BroadcastReceiver{
 static void set(Context c,String json){
  SharedPreferences p=c.getSharedPreferences("r",0);AlarmManager am=c.getSystemService(AlarmManager.class);
  for(int i=0;i<200;i++)am.cancel(pi(c,i,"",""));
  try{JSONArray a=new JSONArray(json);for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);if(o.getLong("at")>System.currentTimeMillis())am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,o.getLong("at"),pi(c,i,o.getString("t"),o.getString("x")));}}catch(Exception e){}
  p.edit().putString("j",json).apply();
 }
 static PendingIntent pi(Context c,int i,String t,String x){return PendingIntent.getBroadcast(c,i,new Intent(c,Alarms.class).putExtra("t",t).putExtra("x",x),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 public void onReceive(Context c,Intent in){
  if(Intent.ACTION_BOOT_COMPLETED.equals(in.getAction())){set(c,c.getSharedPreferences("r",0).getString("j","[]"));return;}
  NotificationManager m=c.getSystemService(NotificationManager.class);
  m.createNotificationChannel(new NotificationChannel("r","Reminders",NotificationManager.IMPORTANCE_DEFAULT));
  String t=in.getStringExtra("t");
  m.notify((t+in.getStringExtra("x")).hashCode(),new Notification.Builder(c,"r").setSmallIcon(R.mipmap.ic).setContentTitle(t).setContentText(in.getStringExtra("x")).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE)).build());
 }
}
