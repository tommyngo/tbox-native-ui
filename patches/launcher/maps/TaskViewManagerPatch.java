package com.android.launcher.home;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.Context;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import java.util.List;
import com.android.launcher3.Launcher;
class TaskViewManager {
 private PackageManager packageManager;
 private Launcher mLauncher;
 public Intent getNavigationIntent(String packageName) {
  Intent launch=packageManager.getLaunchIntentForPackage(packageName);
  if(launch==null)throw new ActivityNotFoundException("No map launch activity for "+packageName);
  if(!"com.google.android.apps.maps".equals(packageName)){
   Intent original=Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_MAPS);
   original.setFlags(318767104);original.setComponent(launch.getComponent());return original;
  }
  boolean running=false;
  try{
   ActivityManager am=(ActivityManager)mLauncher.getSystemService(Context.ACTIVITY_SERVICE);
   List<ActivityManager.RunningTaskInfo> tasks=am.getRunningTasks(128);
   for(ActivityManager.RunningTaskInfo t:tasks){
    if((t.baseActivity!=null&&packageName.equals(t.baseActivity.getPackageName()))||(t.topActivity!=null&&packageName.equals(t.topActivity.getPackageName()))){running=true;break;}
   }
   // A navigation service can outlive its UI. Never replace an existing journey.
   if(!running){
    List<ActivityManager.RunningServiceInfo> services=am.getRunningServices(128);
    for(ActivityManager.RunningServiceInfo s:services)if(s.service!=null&&packageName.equals(s.service.getPackageName())&&s.service.getClassName().toLowerCase(java.util.Locale.ROOT).contains("navigation")){running=true;break;}
   }
  }catch(RuntimeException e){running=true;Log.w("NativeMapsLaunch","Preserving Maps after task lookup failure",e);}
  if(!running){
   launch=new Intent(Intent.ACTION_VIEW,Uri.parse("google.navigation:/?free=1&mode=d")).setComponent(launch.getComponent());
   Log.i("NativeMapsLaunch","Cold launch: native driving view, no destination");
  }else Log.i("NativeMapsLaunch","Reusing existing Maps session");
  launch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);
  return launch;
 }
}
