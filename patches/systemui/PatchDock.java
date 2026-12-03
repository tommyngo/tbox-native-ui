import java.nio.file.*;import java.util.*;import java.util.zip.*;import java.io.*;
import com.android.tools.smali.dexlib2.*;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.dexbacked.*;import com.android.tools.smali.dexlib2.immutable.*;import com.android.tools.smali.dexlib2.immutable.reference.*;import com.android.tools.smali.dexlib2.writer.pool.*;import com.android.tools.smali.dexlib2.builder.*;import com.android.tools.smali.dexlib2.builder.instruction.*;
public class PatchDock{
 public static void main(String[]a)throws Exception{
  Opcodes op=Opcodes.forApi(33);ZipFile apk=new ZipFile(a[0]);String type="Lcom/android/systemui/statusbar/phone/SdNavigationBarView;";int hits=0;
  for(ZipEntry e:Collections.list(apk.entries())){
   if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
   DexBackedDexFile orig=DexBackedDexFile.fromInputStream(op,new BufferedInputStream(apk.getInputStream(e)));
   boolean found=false;for(ClassDef c:orig.getClasses())if(c.getType().equals(type))found=true;
   if(!found)continue;
   List<ClassDef> result=new ArrayList<>();
   for(ClassDef c:orig.getClasses()){
    if(!c.getType().equals(type)){result.add(c);continue;}
    List<Method> ms=new ArrayList<>();
    for(Method m:c.getMethods()){
     if(!m.getName().equals("initLeftTaskIcon")){ms.add(m);continue;}
     if(m.getParameterTypes().size()!=0||!m.getReturnType().equals("V"))throw new Exception("Wrong method signature");
     MutableMethodImplementation body=new MutableMethodImplementation(m.getImplementation());
     body.addInstruction(0,new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,body.getRegisterCount()-1,1,new ImmutableMethodReference("Lcom/android/systemui/statusbar/phone/CarplayDockPolicy;","apply",Arrays.asList("Landroid/view/View;"),"V")));
     ms.add(new ImmutableMethod(m.getDefiningClass(),m.getName(),m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),body));hits++;
    }
    result.add(new ImmutableClassDef(c.getType(),c.getAccessFlags(),c.getSuperclass(),c.getInterfaces(),c.getSourceFile(),c.getAnnotations(),c.getFields(),ms));
   }
   DexBackedDexFile extra=new DexBackedDexFile(op,Files.readAllBytes(Paths.get(a[1])));
   Set<String> names=new HashSet<>();for(ClassDef c:result)names.add(c.getType());
   for(ClassDef c:extra.getClasses()){if(!names.add(c.getType()))throw new Exception("Duplicate class");result.add(c);}
   DexPool.writeTo(a[2],new ImmutableDexFile(op,result));Files.write(Paths.get(a[3]),e.getName().getBytes("UTF-8"));
   System.out.println("Patched "+e.getName()+": one task-refresh hook, "+extra.getClasses().size()+" native class added, "+orig.getClasses().size()+" original classes retained");
  }
  apk.close();if(hits!=1)throw new Exception("Expected exactly one hook, got "+hits);
 }
}
