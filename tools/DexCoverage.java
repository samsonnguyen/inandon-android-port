import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import org.jf.dexlib2.AccessFlags;
import org.jf.dexlib2.DexFileFactory;
import org.jf.dexlib2.Opcode;
import org.jf.dexlib2.Opcodes;
import org.jf.dexlib2.iface.ClassDef;
import org.jf.dexlib2.iface.Method;
import org.jf.dexlib2.iface.instruction.Instruction;
import org.jf.dexlib2.iface.instruction.ReferenceInstruction;
import org.jf.dexlib2.iface.reference.MethodReference;
import org.jf.dexlib2.iface.reference.Reference;
import org.jf.dexlib2.util.ReferenceUtil;

/** Inventory a build and enumerate explicit bytecode call sites into missing code. */
public final class DexCoverage {
    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("Usage: DexCoverage APK-or-DEX output-dir");
        var dex = DexFileFactory.loadDexFile(new File(args[0]), Opcodes.forDexVersion(37));
        Map<String, String> status = new TreeMap<>();
        Map<String, TreeSet<String>> calledBy = new TreeMap<>();
        for (ClassDef cls : dex.getClasses()) {
            for (Method method : cls.getMethods()) {
                String caller = ReferenceUtil.getMethodDescriptor(method);
                var body = method.getImplementation();
                if (body == null) {
                    int flags = method.getAccessFlags();
                    String label = AccessFlags.NATIVE.isSet(flags) ? "native" :
                        AccessFlags.ABSTRACT.isSet(flags) ? "abstract" : "no-code";
                    status.put(caller, label);
                    continue;
                }
                boolean nonzero = false;
                for (Instruction op : body.getInstructions()) {
                    nonzero |= op.getOpcode() != Opcode.NOP;
                    if (op instanceof ReferenceInstruction && op.getOpcode().name.startsWith("invoke-")) {
                        Reference ref = ((ReferenceInstruction) op).getReference();
                        if (ref instanceof MethodReference) {
                            String callee = ReferenceUtil.getMethodDescriptor((MethodReference) ref);
                            calledBy.computeIfAbsent(callee, k -> new TreeSet<>()).add(caller);
                        }
                    }
                }
                status.put(caller, nonzero ? "nonzero" : "zero");
            }
        }
        Path out = Files.createDirectories(Path.of(args[1]));
        Map<String, Integer> counts = new TreeMap<>();
        List<String> inventory = new ArrayList<>(List.of("state\tmethod"));
        List<String> gaps = new ArrayList<>(List.of("zero_method\tcaller_with_code"));
        for (var entry : status.entrySet()) {
            String name = entry.getKey(), state = entry.getValue();
            counts.merge(state, 1, Integer::sum);
            inventory.add(state + "\t" + name);
            if ("zero".equals(state) && calledBy.containsKey(name)) {
                for (String caller : calledBy.get(name)) gaps.add(name + "\t" + caller);
            }
        }
        Files.write(out.resolve("methods.tsv"), inventory);
        Files.write(out.resolve("calls-to-zero.tsv"), gaps);
        System.out.printf("%d declared methods %s; %d distinct caller/callee pairs into zero bodies%n",
                          status.size(), counts, gaps.size() - 1);
    }
}
