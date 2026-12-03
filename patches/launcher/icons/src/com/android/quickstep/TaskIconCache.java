package com.android.quickstep;
import android.content.Context;
import android.graphics.drawable.Drawable;
import com.android.systemui.shared.recents.model.Task;
import com.android.launcher3.suding.recentTaskUtils.GlassIcons;
public class TaskIconCache {
 private Context mContext;
 private static class TaskCacheEntry { public Drawable icon; }
 private TaskCacheEntry getGlassOriginalCacheEntry(Task task){return null;}
 private TaskCacheEntry getCacheEntry(Task task){
  TaskCacheEntry entry=getGlassOriginalCacheEntry(task);
  if(entry!=null&&task!=null&&task.key!=null)entry.icon=GlassIcons.forTask(mContext,task.key.getPackageName(),entry.icon,task.key.userId);
  return entry;
 }
}
