package com.android.launcher3.suding.recentTaskUtils;
import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.graphics.*;
import android.graphics.drawable.*;
import android.util.LruCache;
/** Native fallback for launcher icons not covered by the installed resource theme. */
public final class GlassIcons {
 private static final LruCache<String,Bitmap> CACHE=new LruCache<String,Bitmap>(24);
 private GlassIcons(){}
 public static Drawable icon(Context ctx,LauncherActivityInfo info,int dpi){
  String pkg=info.getApplicationInfo().packageName;
  String key=info.getComponentName().flattenToShortString();
  Bitmap b=CACHE.get(key);
  if(b==null){b=render(ctx,info,pkg,dpi);CACHE.put(key,b);}
  return new BitmapDrawable(ctx.getResources(),b);
 }
 public static Drawable forTask(Context ctx,String pkg,Drawable fallback,int userId){
  if(pkg==null)return fallback;
  String key="task:"+pkg+"@"+userId;Bitmap bitmap=CACHE.get(key);
  if(bitmap==null){
   android.database.Cursor cursor=null;
   try{
    cursor=ctx.getContentResolver().query(android.net.Uri.parse("content://com.android.launcher3.provider.IconFileProvider/pkg_icon_table"),new String[]{"icon"},"package = ?",new String[]{pkg},"_id DESC");
    if(cursor!=null&&cursor.moveToFirst()){byte[] bytes=cursor.getBlob(0);bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length);}
   }catch(RuntimeException ignored){}finally{if(cursor!=null)cursor.close();}
   if(bitmap!=null)CACHE.put(key,bitmap);
  }
  if(bitmap==null){
   try{bitmap=render(ctx,null,pkg,ctx.getResources().getConfiguration().densityDpi);CACHE.put(key,bitmap);}catch(RuntimeException e){return fallback;}
  }
  Drawable icon=new BitmapDrawable(ctx.getResources(),bitmap);
  return ctx.getPackageManager().getUserBadgedIcon(icon,android.os.UserHandle.getUserHandleForUid(userId*100000));
 }
 private static Drawable source(Context ctx,LauncherActivityInfo info,String pkg,int dpi){
  if(info!=null)return info.getIcon(dpi);
  try{return ctx.getPackageManager().getApplicationIcon(pkg);}catch(android.content.pm.PackageManager.NameNotFoundException e){return new ColorDrawable(Color.TRANSPARENT);}
 }
 private static Bitmap render(Context ctx,LauncherActivityInfo info,String pkg,int dpi){
  Bitmap bitmap=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(bitmap);c.scale(256f/192f,256f/192f);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  RectF tile=new RectF(7,7,185,185);
  p.setShader(new LinearGradient(0,7,30,185,new int[]{0xb34b5c77,0xa62c3d56,0xa618263c},null,Shader.TileMode.CLAMP));
  c.drawRoundRect(tile,44,44,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);
  p.setShader(new LinearGradient(0,7,0,185,new int[]{0x9ee7efff,0x385a6f8f},null,Shader.TileMode.CLAMP));
  c.drawRoundRect(tile,44,44,p);p.setShader(null);
  p.setColor(0xfff5f8ff);p.setStrokeWidth(7);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  boolean known=true;
  if(pkg.equals("com.google.android.youtube")){
   c.drawRoundRect(new RectF(48,62,144,132),19,19,p);triangle(c,p,86,80,115,97,86,114,true);
  }else if(pkg.equals("com.google.android.apps.youtube.music")){
   c.drawCircle(96,96,46,p);p.setStrokeWidth(4);c.drawCircle(96,96,32,p);triangle(c,p,88,79,114,96,88,113,true);
  }else if(pkg.equals("com.android.chrome")){
   c.drawCircle(96,96,46,p);c.drawCircle(96,96,18,p);
   c.drawLine(96,78,138,78,p);c.drawLine(112,105,91,141,p);c.drawLine(80,105,59,69,p);
  }else if(pkg.equals("com.android.vending")){
   triangle(c,p,60,48,143,96,60,144,false);c.drawLine(61,49,113,113,p);c.drawLine(61,143,113,79,p);
  }else if(pkg.equals("com.spotify.music")){
   c.drawCircle(96,96,47,p);p.setStrokeWidth(7);
   c.drawArc(new RectF(62,72,135,104),202,136,false,p);c.drawArc(new RectF(66,89,132,115),202,136,false,p);c.drawArc(new RectF(72,105,127,127),202,136,false,p);
  }else if(pkg.equals("org.videolan.vlc")){
   triangle(c,p,96,45,132,135,60,135,false);c.drawLine(80,85,112,85,p);c.drawLine(71,111,122,111,p);c.drawRoundRect(new RectF(49,135,143,146),5,5,p);
  }else if(pkg.equals("com.openai.chatgpt")){
   try{glyph(c,p,source(ctx,info,pkg,dpi));}catch(RuntimeException e){letter(c,p,"O");}
  }else if(pkg.equals("com.google.android.apps.bard")){
   Path q=new Path();q.moveTo(96,43);q.cubicTo(103,80,112,89,150,96);q.cubicTo(112,103,103,112,96,149);q.cubicTo(89,112,80,103,42,96);q.cubicTo(80,89,89,80,96,43);p.setStyle(Paint.Style.FILL);c.drawPath(q,p);
  }else if(pkg.contains("gpstest")){
   c.drawCircle(96,96,32,p);c.drawCircle(96,96,10,p);c.drawLine(96,45,96,64,p);c.drawLine(96,128,96,147,p);c.drawLine(45,96,64,96,p);c.drawLine(128,96,147,96,p);
  }else if(pkg.contains("cloudsim")){
   Path q=new Path();q.moveTo(65,49);q.lineTo(112,49);q.lineTo(135,73);q.lineTo(135,143);q.lineTo(65,143);q.close();c.drawPath(q,p);c.drawRoundRect(new RectF(82,83,119,123),5,5,p);c.drawLine(100,84,100,122,p);c.drawLine(83,103,119,103,p);
  }else if(pkg.contains("estrongs")||pkg.equals("com.android.documentsui")){
   Path q=new Path();q.moveTo(48,73);q.lineTo(48,133);q.quadTo(48,140,57,140);q.lineTo(138,140);q.lineTo(145,78);q.lineTo(95,78);q.lineTo(82,63);q.lineTo(48,63);q.close();c.drawPath(q,p);
  }else if(pkg.contains("mytv")||pkg.equals("net.easyconn")){
   c.drawRoundRect(new RectF(47,54,145,125),13,13,p);c.drawLine(78,144,114,144,p);c.drawLine(96,126,96,143,p);triangle(c,p,85,73,114,90,85,107,true);
  }else if(pkg.contains("fota")||pkg.equals("com.abupdate.fota_demo_iot")){
   c.drawArc(new RectF(51,51,141,141),40,283,false,p);c.drawLine(141,52,141,81,p);c.drawLine(141,81,114,79,p);c.drawLine(96,116,96,77,p);c.drawLine(81,92,96,77,p);c.drawLine(96,77,111,92,p);
  }else if(pkg.equals("com.android.settings")||pkg.contains("factoryconfig")){
   c.drawCircle(96,96,31,p);c.drawCircle(96,96,13,p);for(int i=0;i<12;i++){c.save();c.rotate(i*30,96,96);c.drawLine(96,49,96,62,p);c.restore();}
  }else if(pkg.contains("googlequicksearchbox")||pkg.equals("com.sd.onestepapp")){
   letter(c,p,"G");
  }else if(pkg.contains("apkpure")){
   triangle(c,p,96,46,143,140,49,140,false);c.drawLine(73,111,119,111,p);
  }else known=false;
  if(!known){
   try{glyph(c,p,source(ctx,info,pkg,dpi));}
   catch(RuntimeException ignored){String title=info!=null?info.getLabel().toString():pkg.substring(pkg.lastIndexOf('.')+1).toUpperCase(java.util.Locale.ROOT);letter(c,p,title.length()>0?title.substring(0,1):"+");}
  }
  return bitmap;
 }
 private static void triangle(Canvas c,Paint p,float x,float y,float x2,float y2,float x3,float y3,boolean fill){
  Path q=new Path();q.moveTo(x,y);q.lineTo(x2,y2);q.lineTo(x3,y3);q.close();Paint.Style old=p.getStyle();if(fill)p.setStyle(Paint.Style.FILL);c.drawPath(q,p);p.setStyle(old);
 }
 private static void letter(Canvas c,Paint p,String text){
  p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(101);p.setTextAlign(Paint.Align.CENTER);c.drawText(text,96,132,p);
 }
 private static void glyph(Canvas c,Paint p,Drawable source){
  Drawable fg=source;
  if(source instanceof AdaptiveIconDrawable){
   AdaptiveIconDrawable ai=(AdaptiveIconDrawable)source;
   try{Drawable mono=(Drawable)AdaptiveIconDrawable.class.getMethod("getMonochrome").invoke(ai);fg=mono!=null?mono:ai.getForeground();}catch(Exception e){fg=ai.getForeground();}
  }
  final int n=192;
  Bitmap small=Bitmap.createBitmap(n,n,Bitmap.Config.ARGB_8888);Canvas sc=new Canvas(small);
  Rect old=new Rect(fg.getBounds());fg.setBounds(0,0,n,n);fg.draw(sc);fg.setBounds(old);
  int[] px=new int[n*n];small.getPixels(px,0,n,0,0,n,n);
  int[] corners={px[0],px[n-1],px[(n-1)*n],px[n*n-1]};int bg=corners[0],similar=0;
  for(int v:corners)if(Color.alpha(v)>220&&dist(v,bg)<65)similar++;
  int solid=0;
  for(int i=0;i<px.length;i++){
   int alpha=Color.alpha(px[i]);if(similar>=3&&dist(px[i],bg)<65)alpha=0;
   px[i]=(alpha<<24)|0x00f5f8ff;if(alpha>120)solid++;
  }
  if(solid>px.length*.82){
   int[] original=new int[px.length];small.getPixels(original,0,n,0,0,n,n);
   for(int y=0;y<n;y++)for(int x=0;x<n;x++){
    int i=y*n+x;boolean edge=x>1&&x<n-2&&y>1&&y<n-2&&(dist(original[i],original[i-2])>100||dist(original[i],original[i-2*n])>100);
    px[i]=edge?0xfff5f8ff:0;
   }
  }
  int visible=0,left=n,top=n,right=0,bottom=0;
  for(int y=0;y<n;y++)for(int x=0;x<n;x++)if(Color.alpha(px[y*n+x])>120){visible++;left=Math.min(left,x);top=Math.min(top,y);right=Math.max(right,x);bottom=Math.max(bottom,y);}
  if(visible<n*n/100){small.recycle();throw new IllegalArgumentException("No usable foreground");}
  small.setPixels(px,0,n,0,0,n,n);p.setStyle(Paint.Style.FILL);p.setColor(0xfff5f8ff);
  float scale=96f/Math.max(right-left+1,bottom-top+1),w=(right-left+1)*scale,h=(bottom-top+1)*scale;
  c.drawBitmap(small,new Rect(left,top,right+1,bottom+1),new RectF(96-w/2,96-h/2,96+w/2,96+h/2),p);small.recycle();
 }
 private static int dist(int a,int b){return Math.abs(Color.red(a)-Color.red(b))+Math.abs(Color.green(a)-Color.green(b))+Math.abs(Color.blue(a)-Color.blue(b));}
}
