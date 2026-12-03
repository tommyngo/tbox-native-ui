package com.android.launcher3.home.music;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.MotionEvent;
import java.lang.ref.WeakReference;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Native replacement of the existing launcher controller. No polling/service. */
public class MediaSessionControl extends AbsMediaSession {
 private static final String TAG="TBoxNativeMusic";
 private static final String FALLBACK="com.google.android.apps.youtube.music";
 private static WeakReference<MediaSessionControl> latest=new WeakReference<MediaSessionControl>(null);
 private final Context context;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final SharedPreferences preferences;
 private final Map<MediaSession.Token,Entry> entries=new HashMap<MediaSession.Token,Entry>();
 private WeakReference<MediaControllerCallback> callback=new WeakReference<MediaControllerCallback>(null);
 private MediaSessionManager manager;
 private Entry selected;
 private Bitmap bitmap;
 private String name,artist,packageName,lastPublished="";
 private boolean initialized,released;
 private WeakReference<View> boundRoot=new WeakReference<View>(null);
 private int boundCount;
 private final View.OnClickListener nativeClick=new View.OnClickListener(){public void onClick(View v){
  int id=v.getId();
  if(id==2131362342)control(87);else if(id==2131362343)control(88);else if(id==2131362345)control(85);else openMusicApp();
 }};
 private final View.OnTouchListener nativeTouch=new View.OnTouchListener(){public boolean onTouch(View v,MotionEvent event){
  int action=event.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){v.setPressed(true);v.getParent().requestDisallowInterceptTouchEvent(true);return true;}
  if(action==MotionEvent.ACTION_MOVE){if(event.getX()<0||event.getY()<0||event.getX()>=v.getWidth()||event.getY()>=v.getHeight())v.setPressed(false);return true;}
  if(action==MotionEvent.ACTION_UP){boolean click=v.isPressed();v.setPressed(false);v.getParent().requestDisallowInterceptTouchEvent(false);if(click)v.performClick();return true;}
  if(action==MotionEvent.ACTION_CANCEL){v.setPressed(false);v.getParent().requestDisallowInterceptTouchEvent(false);return true;}
  return true;
 }};

 public interface MediaControllerCallback { void updateMusic(String title,String artist,boolean playing); }

 private final Runnable refresh=new Runnable(){public void run(){chooseAndPublish();}};
 private final MediaSessionManager.OnActiveSessionsChangedListener sessionsChanged=
  new MediaSessionManager.OnActiveSessionsChangedListener(){public void onActiveSessionsChanged(List<MediaController> list){sync(list);}};

 public MediaSessionControl(Context ctx){
  context=ctx.getApplicationContext();
  preferences=context.getSharedPreferences("launcher_native_music",0);
  latest=new WeakReference<MediaSessionControl>(this);
  handler.post(new Runnable(){public void run(){init();}});
 }

 public void setMediaControllerCallback(MediaControllerCallback cb){
  callback=new WeakReference<MediaControllerCallback>(cb);lastPublished="";
  if(initialized)schedule();
 }
 public String getName(){return name;}
 public String getArtist(){return artist;}
 public Bitmap getBitmap(){return bitmap;}
 public String getPackageName(){return launchPackage(packageName==null?remembered():packageName);}
 @Override public String getPlayMusicPackageName(){return getPackageName();}
 @Override public void onReady(){init();}

 public void init(){
  if(initialized||released)return;
  try{
   manager=(MediaSessionManager)context.getSystemService(Context.MEDIA_SESSION_SERVICE);
   manager.addOnActiveSessionsChangedListener(sessionsChanged,null,handler);
   initialized=true;
   int bound=bindNativeViews();
   sync(manager.getActiveSessions(null));
   diagnostic("READY native event-driven controller\nbound_controls="+bound);
   Log.i(TAG,"READY native event-driven controller");
  }catch(RuntimeException e){diagnostic("ERROR "+Log.getStackTraceString(e));Log.e(TAG,"Media-session initialization failed",e);}
 }

 private int bindNativeViews(){
  MediaControllerCallback cb=callback.get();
  if(!(cb instanceof AbsMediaControl))return 0;
  View root=((AbsMediaControl)cb).rootView;
  return bindNativeViews(root);
 }
 public int bindNativeViews(View root){
  if(root==null)return 0;
  int bound=0;
  for(int id:new int[]{2131362342,2131362343,2131362345,0x7f0a0291,0x7f0a030f}){
   View v=root.findViewById(id);
   if(v!=null){v.setFocusableInTouchMode(false);v.setOnClickListener(nativeClick);v.setOnTouchListener(nativeTouch);if(id==2131362342||id==2131362343||id==2131362345)bound++;}
  }
  boundRoot=new WeakReference<View>(root);boundCount=bound;applyDashboardClearance(root);
  if(initialized)diagnostic("READY native event-driven controller\nbound_controls="+bound);
  return bound;
 }

 private void diagnostic(String value){
  try{FileOutputStream out=context.openFileOutput("native-music-status.txt",0);out.write((value+"\nuptime="+SystemClock.elapsedRealtime()+"\n").getBytes("UTF-8"));out.close();}catch(Exception ignored){}
 }

 private void schedule(){if(!released){handler.removeCallbacks(refresh);handler.post(refresh);}}
 private String launchPackage(String pkg){
  if("com.android.bluetooth".equals(pkg)||"com.suding.onstepbtphone".equals(pkg))return "com.suding.onstepbtmusic";
  return pkg;
 }
 private boolean launchable(String pkg){
  try{return pkg!=null&&context.getPackageManager().getLaunchIntentForPackage(launchPackage(pkg))!=null;}
  catch(RuntimeException e){return false;}
 }
 private String remembered(){
  String pkg=preferences.getString("last_package",FALLBACK);
  if(!launchable(pkg)){preferences.edit().remove("last_package").apply();pkg=FALLBACK;}
  return pkg;
 }
 private boolean excluded(String pkg){
  return "android".equals(pkg)||"com.android.server.telecom".equals(pkg)||
   "com.google.android.apps.maps".equals(pkg)||"com.google.android.dialer".equals(pkg)||
   "com.google.android.youtube".equals(pkg)||"com.netflix.mediaclient".equals(pkg)||
   "com.android.launcher3".equals(pkg);
 }
 private boolean eligible(Entry e){
  int s=e.state==null?0:e.state.getState();
  return !excluded(e.owner)&&launchable(e.owner)&&(e.usage==0||e.usage==1)&&
   (s==2||s==3||s==4||s==5||s==6||s==8||s==9||s==10||s==11);
 }

 private void sync(List<MediaController> controllers){
  if(released)return;
  Set<MediaSession.Token> seen=new HashSet<MediaSession.Token>();
  if(controllers!=null)for(MediaController c:controllers){
   MediaSession.Token token=c.getSessionToken();seen.add(token);
   if(entries.containsKey(token))continue;
   Entry entry=new Entry(c);entries.put(token,entry);
   try{c.registerCallback(entry.events,handler);}catch(RuntimeException e){entries.remove(token);}
  }
  for(MediaSession.Token token:new ArrayList<MediaSession.Token>(entries.keySet()))if(!seen.contains(token)){
   Entry e=entries.remove(token);try{e.controller.unregisterCallback(e.events);}catch(RuntimeException ignored){}
  }
  schedule();
 }

 private void chooseAndPublish(){
  if(released)return;
  MediaControllerCallback cb=callback.get();
  if(cb==null)return;
  Entry chosen=null;
  String last=remembered();
  for(Entry e:entries.values())if(eligible(e)&&e.state.getState()==PlaybackState.STATE_PLAYING){
   if(chosen==null||e.playingSince>chosen.playingSince)chosen=e;
  }
  if(chosen==null)for(Entry e:entries.values())if(eligible(e)&&last.equals(e.owner)){chosen=e;break;}
  selected=chosen;packageName=chosen==null?last:chosen.owner;
  boolean playing=chosen!=null&&chosen.state.getState()==PlaybackState.STATE_PLAYING;
  if(playing&&!packageName.equals(last))preferences.edit().putString("last_package",packageName).apply();
  MediaMetadata metadata=chosen==null?null:chosen.metadata;
  name=metadata==null?null:metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
  artist=metadata==null?null:metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
  bitmap=metadata==null?null:metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
  if(bitmap==null&&metadata!=null)bitmap=metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
  if(name==null||name.length()==0){
   try{name=context.getPackageManager().getApplicationLabel(context.getPackageManager().getApplicationInfo(launchPackage(packageName),0)).toString();}
   catch(Exception e){name="Music";}
  }
  if(artist==null)artist="";
  String key=packageName+"|"+playing+"|"+name+"|"+artist+"|"+(bitmap==null?0:bitmap.getGenerationId());
  if(key.equals(lastPublished))return;
  lastPublished=key;
  cb.updateMusic(name,artist,playing);
  if(cb instanceof AbsMediaControl){
   ((AbsMediaControl)cb).setTitle(name);((AbsMediaControl)cb).setArtist(artist);
  }
  Log.i(TAG,"SELECT package="+packageName+" state="+(chosen==null?0:chosen.state.getState()));
 }

 private void control(int command){
  diagnostic("READY native event-driven controller\nbound_controls="+boundCount+"\nACTION key="+command);
  Log.i(TAG,"ACTION key="+command);
  chooseAndPublish();
  if(selected==null){if(command==85||command==126)openMusicApp();return;}
  try{
   MediaController.TransportControls c=selected.controller.getTransportControls();
   if(command==87)c.skipToNext();
   else if(command==88)c.skipToPrevious();
   else if(command==127)c.pause();
   else if(command==126)c.play();
   else if(command==85){if(selected.state.getState()==PlaybackState.STATE_PLAYING)c.pause();else c.play();}
   Log.i(TAG,"COMMAND key="+command+" package="+selected.owner);
  }catch(RuntimeException e){Log.w(TAG,"Music action unavailable",e);}
 }
 @Override public void play(){control(126);}
 @Override public void pause(){control(127);}
 @Override public void playOrPause(){control(85);}
 @Override public void playNext(){control(87);}
 @Override public void playPrevious(){control(88);}
 public void simulateKeystroke(int code){control(code);}
 public static void SystemKey(int code){MediaSessionControl c=latest.get();if(c!=null)c.control(code);}
 public static void openCurrentMusicApp(){MediaSessionControl c=latest.get();if(c!=null)c.openMusicApp();}
 public static void applyDashboardClearance(View view){
  // OEM DecorView already consumes the navigation inset. Do not translate cons_root.
 }
 @Override public void openMusicApp(){
  chooseAndPublish();String pkg=launchPackage(packageName==null?remembered():packageName);
  diagnostic("READY native event-driven controller\nbound_controls="+boundCount+"\nOPEN request="+pkg);
  Intent intent=context.getPackageManager().getLaunchIntentForPackage(pkg);
  if(intent==null)intent=context.getPackageManager().getLaunchIntentForPackage(FALLBACK);
  if(intent!=null)try{intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);context.startActivity(intent);diagnostic("READY native event-driven controller\nbound_controls="+boundCount+"\nOPEN sent="+intent.getComponent());Log.i(TAG,"OPEN package="+pkg);}catch(RuntimeException e){diagnostic("OPEN ERROR "+Log.getStackTraceString(e));Log.w(TAG,"Music app unavailable",e);}
  else diagnostic("OPEN ERROR no launch intent for "+pkg);
 }
 @Override public void cleanCache(){} // Album hiding must not forget the selected app.
 @Override public void onDestroy(){release();}
 public void release(){
  if(released)return;released=true;
  handler.removeCallbacksAndMessages(null);
  if(initialized)try{manager.removeOnActiveSessionsChangedListener(sessionsChanged);}catch(RuntimeException ignored){}
  for(Entry e:entries.values())try{e.controller.unregisterCallback(e.events);}catch(RuntimeException ignored){}
  entries.clear();selected=null;bitmap=null;callback.clear();
 }

 private final class Entry {
  final MediaController controller;final String owner;
  PlaybackState state;MediaMetadata metadata;long playingSince;int usage;
  final MediaController.Callback events=new MediaController.Callback(){
   @Override public void onMetadataChanged(MediaMetadata m){metadata=m;schedule();}
   @Override public void onPlaybackStateChanged(PlaybackState s){
    int previous=state==null?0:state.getState();state=s;
    if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING&&previous!=PlaybackState.STATE_PLAYING)playingSince=SystemClock.elapsedRealtime();
    if(s==null||s.getState()!=previous)schedule();
   }
   @Override public void onAudioInfoChanged(MediaController.PlaybackInfo info){usage=info==null?0:info.getAudioAttributes().getUsage();schedule();}
   @Override public void onSessionDestroyed(){entries.remove(controller.getSessionToken());try{controller.unregisterCallback(this);}catch(RuntimeException ignored){}schedule();}
  };
  Entry(MediaController c){
   controller=c;owner=c.getPackageName();state=c.getPlaybackState();metadata=c.getMetadata();
   playingSince=state==null?0:state.getLastPositionUpdateTime();
   MediaController.PlaybackInfo info=c.getPlaybackInfo();usage=info==null?0:info.getAudioAttributes().getUsage();
  }
 }
}
