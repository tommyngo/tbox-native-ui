package com.android.systemui.statusbar.phone;
import android.app.ActivityManager;
import android.content.Context;
import android.content.ComponentName;
import android.view.View;
import android.util.Log;
import java.util.List;
import java.util.WeakHashMap;
/** Runs only through the OEM Dock's existing task-change refresh. */
public final class CarplayDockPolicy {
 private static final WeakHashMap<View,Boolean> pending=new WeakHashMap<View,Boolean>();
 private static final WeakHashMap<View,Boolean> hidden=new WeakHashMap<View,Boolean>();
 private CarplayDockPolicy() {}
 public static void apply(View dock) {
  if(dock==null)return;
  if(!dock.isAttachedToWindow()){
   if(!pending.containsKey(dock)){
    pending.put(dock,Boolean.TRUE);
    dock.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
     public void onViewAttachedToWindow(final View v){
      pending.remove(v);v.removeOnAttachStateChangeListener(this);
      v.post(new Runnable(){public void run(){apply(v);}});
     }
     public void onViewDetachedFromWindow(View v){}
    });
   }
   return;
  }
  View window=dock.getRootView();
  if(window==null||window==dock)return;
  boolean carplay=false;
  try {
   ActivityManager am=(ActivityManager)dock.getContext().getSystemService(Context.ACTIVITY_SERVICE);
   List<ActivityManager.RunningTaskInfo> tasks=am.getRunningTasks(1);
   if(tasks!=null&&!tasks.isEmpty()){
    ComponentName top=tasks.get(0).topActivity;
    carplay=top!=null&&"com.suding.speedplay".equals(top.getPackageName())&&("com.suding.speedplay.ui.MainActivity".equals(top.getClassName())||"com.suding.speedplay.ui.CarplayActivity".equals(top.getClassName()));
   }
  } catch(RuntimeException e) { Log.w("CarplayDockPolicy","Task lookup failed; restoring Dock",e); }
  if(carplay&&window.getVisibility()!=View.GONE){
   hidden.put(window,Boolean.TRUE);window.setVisibility(View.GONE);
   Log.i("CarplayDockPolicy","HIDE for native AutoKit window");
  }else if(!carplay&&hidden.remove(window)!=null){
   window.setVisibility(View.VISIBLE);
   Log.i("CarplayDockPolicy","RESTORE Android Dock");
  }
 }
}
