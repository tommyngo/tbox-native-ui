import java.nio.file.*;import java.util.*;
import com.android.tools.smali.dexlib2.*;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.dexbacked.*;import com.android.tools.smali.dexlib2.immutable.*;import com.android.tools.smali.dexlib2.writer.pool.*;
public class PatchIcons{
 public static void main(String[]a)throws Exception{
  Opcodes op=Opcodes.forApi(33);DexBackedDexFile old=new DexBackedDexFile(op,Files.readAllBytes(Paths.get(a[0]))),patch=new DexBackedDexFile(op,Files.readAllBytes(Paths.get(a[1])));
  String tasks="Lcom/android/quickstep/TaskIconCache;";
  String icons="Lcom/android/launcher3/suding/recentTaskUtils/IconReplaceIconUtils;",cache="Lcom/android/launcher3/icons/IconCache;",helper="Lcom/android/launcher3/suding/recentTaskUtils/GlassIcons";
  Map<String,String> renames=new HashMap<>();renames.put(icons+"->getReplaceIconResource","getGlassOriginalIconResource");renames.put(cache+"->getIconSystemState","getGlassOriginalIconSystemState");renames.put(tasks+"->getCacheEntry","getGlassOriginalCacheEntry");
  Map<String,Method> replacements=new HashMap<>();for(ClassDef c:patch.getClasses())for(Method m:c.getMethods())if(renames.containsKey(c.getType()+"->"+m.getName()))replacements.put(c.getType()+"->"+m.getName(),m);
  List<ClassDef> result=new ArrayList<>();int wrapped=0,added=0;
  for(ClassDef c:old.getClasses()){
   if(!c.getType().equals(icons)&&!c.getType().equals(cache)&&!c.getType().equals(tasks)){result.add(c);continue;}
   List<Method> methods=new ArrayList<>();
   for(Method m:c.getMethods()){
    String key=c.getType()+"->"+m.getName();Method p=replacements.get(key);
    if(p==null){methods.add(m);continue;}
    if(!m.getParameterTypes().toString().equals(p.getParameterTypes().toString())||!m.getReturnType().equals(p.getReturnType()))throw new Exception("Signature mismatch");
    methods.add(new ImmutableMethod(c.getType(),renames.get(key),m.getParameters(),m.getReturnType(),c.getType().equals(tasks)?((m.getAccessFlags()&~5)|2):m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),m.getImplementation()));
    methods.add(new ImmutableMethod(c.getType(),m.getName(),m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),p.getImplementation()));wrapped++;
   }
   result.add(new ImmutableClassDef(c.getType(),c.getAccessFlags(),c.getSuperclass(),c.getInterfaces(),c.getSourceFile(),c.getAnnotations(),c.getFields(),methods));
  }
  Set<String> names=new HashSet<>();for(ClassDef c:result)names.add(c.getType());
  for(ClassDef c:patch.getClasses())if(c.getType().equals(helper+";")||c.getType().startsWith(helper+"$")){
   if(!names.add(c.getType()))throw new Exception("Duplicate helper class");result.add(c);added++;
  }
  if(wrapped!=3||added!=1)throw new Exception("Unexpected patch counts "+wrapped+","+added);
  DexPool.writeTo(a[2],new ImmutableDexFile(op,result));System.out.println("Wrapped three icon methods; all "+old.getClasses().size()+" original classes and original method bodies retained; added "+added+" native renderer class");
 }
}
