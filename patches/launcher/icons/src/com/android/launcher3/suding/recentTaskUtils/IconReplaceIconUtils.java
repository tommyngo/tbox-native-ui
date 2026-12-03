package com.android.launcher3.suding.recentTaskUtils;
import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.graphics.drawable.Drawable;
public class IconReplaceIconUtils {
 public static Drawable getGlassOriginalIconResource(LauncherActivityInfo info,Context context,int dpi){return null;}
 public static Drawable getReplaceIconResource(LauncherActivityInfo info,Context context,int dpi){
  Drawable themed=getGlassOriginalIconResource(info,context,dpi);
  if(themed!=null)return themed;
  try{return GlassIcons.icon(context,info,dpi);}catch(RuntimeException e){return info.getIcon(dpi);}
 }
}
