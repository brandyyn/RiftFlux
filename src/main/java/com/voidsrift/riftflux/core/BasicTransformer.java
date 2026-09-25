package com.voidsrift.riftflux.core;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import java.io.File;

public class BasicTransformer implements IClassTransformer {
    private static final String LITELOADER_CLASS_TRANSFORMER =
            "com.mumfrey.liteloader.transformers.ClassTransformer";
    private static final String OBJECTWEB_CLASS_WRITER = "org/objectweb/asm/ClassWriter";
    private static final String RIFTFLUX_SAFE_CLASS_WRITER =
            "com/voidsrift/riftflux/core/BasicTransformer$SafeClassWriter";


    public static final Logger LOG = LogManager.getLogger("RiftCore");

    public static Side side = FMLLaunchHandler.side();

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) {
            return null;
        }

        if (LITELOADER_CLASS_TRANSFORMER.equals(transformedName)) {
            return patchLiteLoaderClassWriter(basicClass);
        }

        ensureConfigLoaded();
        byte[] transformed = basicClass;
        if (ModConfig.disableFalseCrashImprover
                && transformedName.equals("net.minecraft.crash.CrashReport")) {
            transformed = transformCrashReport(transformedName, transformed);
        }
        if (ModConfig.enableIsModLoadedCachingTransformer) {
            transformed = transformIsModLoadedCalls(transformedName, transformed);
        }
        if (transformedName.equals("cpw.mods.fml.common.Loader")) {
            transformed = transformRuntimeDisableInvalidation(transformed);
        }
        if (ModConfig.disableDragonAPILogging) {
            if (transformedName.equals("Reika.DragonAPI.DragonAPICore")) {
                transformed = transformDragonAPICoreLogging(transformedName, transformed);
            }
            if (transformedName.equals("Reika.DragonAPI.Instantiable.IO.ModLogger")) {
                transformed = transformDragonAPIModLogger(transformedName, transformed);
            }
            if (transformedName.equals("Reika.DragonAPI.Libraries.Java.ReikaJavaLibrary")) {
                transformed = transformReikaJavaLibraryLogging(transformedName, transformed);
            }
            if (transformedName.startsWith("Reika.DragonAPI.")) {
                transformed = stripDragonAPIDirectDebugOutput(transformedName, transformed);
            }
        }
        if(transformedName.equals("Reika.DragonAPI.Auxiliary.DragonAPIEventWatcher"))
            transformed = transformDragonAPI(transformedName, transformed);
        return transformed;
    }

    private static byte[] transformIsModLoadedCalls(String name, byte[] classBytes) {
        if (name == null
                || name.startsWith("com.voidsrift.riftflux.")
                || name.equals("cpw.mods.fml.common.Loader")) {
            return classBytes;
        }

        if (!containsLiteralIsModLoadedCall(classBytes)) {
            return classBytes;
        }

        ClassNode classNode = readClass(classBytes);
        boolean modified = false;
        for (MethodNode method : classNode.methods) {
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
                if (!(instruction instanceof MethodInsnNode)) {
                    continue;
                }
                MethodInsnNode methodInsn = (MethodInsnNode) instruction;
                if (methodInsn.getOpcode() != Opcodes.INVOKESTATIC
                        || !methodInsn.owner.equals("cpw/mods/fml/common/Loader")
                        || !methodInsn.name.equals("isModLoaded")
                        || !methodInsn.desc.equals("(Ljava/lang/String;)Z")) {
                    continue;
                }
                AbstractInsnNode previous = instruction.getPrevious();
                if (!(previous instanceof LdcInsnNode)
                        || !(((LdcInsnNode) previous).cst instanceof String)) {
                    continue;
                }
                methodInsn.owner = "com/voidsrift/riftflux/util/ModPresence";
                methodInsn.name = "isLoaded";
                modified = true;
            }
        }
        return modified ? writeClass(classNode) : classBytes;
    }

    private static boolean containsLiteralIsModLoadedCall(byte[] classBytes) {
        final boolean[] found = new boolean[1];
        new ClassReader(classBytes).accept(new ClassVisitor(Opcodes.ASM5) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM5) {
                    private boolean previousInstructionWasStringLiteral;

                    @Override
                    public void visitLdcInsn(Object value) {
                        previousInstructionWasStringLiteral = value instanceof String;
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String name, String descriptor) {
                        if (previousInstructionWasStringLiteral
                                && opcode == Opcodes.INVOKESTATIC
                                && "cpw/mods/fml/common/Loader".equals(owner)
                                && "isModLoaded".equals(name)
                                && "(Ljava/lang/String;)Z".equals(descriptor)) {
                            found[0] = true;
                        }
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitInsn(int opcode) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitIntInsn(int opcode, int operand) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitVarInsn(int opcode, int var) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitTypeInsn(int opcode, String type) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle,
                                                        Object... bootstrapMethodArguments) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitJumpInsn(int opcode, Label label) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitIincInsn(int var, int increment) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label... labels) {
                        previousInstructionWasStringLiteral = false;
                    }

                    @Override
                    public void visitMultiANewArrayInsn(String descriptor, int dims) {
                        previousInstructionWasStringLiteral = false;
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return found[0];
    }

    private static byte[] transformRuntimeDisableInvalidation(byte[] classBytes) {
        ClassNode classNode = readClass(classBytes);
        boolean modified = false;
        for (MethodNode method : classNode.methods) {
            if (!method.name.equals("runtimeDisableMod")
                    || !method.desc.equals("(Ljava/lang/String;)V")) {
                continue;
            }
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
                if (instruction.getOpcode() == Opcodes.RETURN) {
                    method.instructions.insertBefore(instruction, new MethodInsnNode(
                            Opcodes.INVOKESTATIC,
                            "com/voidsrift/riftflux/util/ModPresence",
                            "invalidate",
                            "()V",
                            false
                    ));
                    modified = true;
                }
            }
        }
        return modified ? writeClass(classNode) : classBytes;
    }

    /**
     * LiteLoader's event transformer uses ClassWriter.COMPUTE_FRAMES. Its default
     * common-superclass lookup can recursively load a class while that same class
     * is being transformed, which produces ClassCircularityError. Keep LiteLoader
     * intact, but make its writer use the safe lookup already used by RiftFlux.
     */
    private static byte[] patchLiteLoaderClassWriter(byte[] classBytes) {
        ClassNode classNode = new ClassNode();
        new ClassReader(classBytes).accept(classNode, 0);

        boolean modified = false;
        for (MethodNode method : classNode.methods) {
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction.getOpcode() == Opcodes.NEW && instruction instanceof TypeInsnNode) {
                    TypeInsnNode typeInstruction = (TypeInsnNode) instruction;
                    if (OBJECTWEB_CLASS_WRITER.equals(typeInstruction.desc)) {
                        typeInstruction.desc = RIFTFLUX_SAFE_CLASS_WRITER;
                        modified = true;
                    }
                } else if (instruction.getOpcode() == Opcodes.INVOKESPECIAL
                        && instruction instanceof MethodInsnNode) {
                    MethodInsnNode methodInstruction = (MethodInsnNode) instruction;
                    if (OBJECTWEB_CLASS_WRITER.equals(methodInstruction.owner)
                            && "<init>".equals(methodInstruction.name)) {
                        methodInstruction.owner = RIFTFLUX_SAFE_CLASS_WRITER;
                        modified = true;
                    }
                }
            }
        }

        if (!modified) {
            return classBytes;
        }

        ClassWriter writer = new ClassWriter(0);
        classNode.accept(writer);
        LOG.info("Patched LiteLoader ClassTransformer to use RiftFlux SafeClassWriter");
        return writer.toByteArray();
    }

    private static void ensureConfigLoaded() {
        if (ModConfig.config == null) {
            ModConfig.init(new File("config/riftflux.cfg"));
        }
    }

    public static byte[] transformCrashReport(String name, byte[] classBytes) {
        ClassNode classNode = new ClassNode();
        ClassReader reader = new ClassReader(classBytes);
        reader.accept(classNode, 0);

        boolean modified = false;

        for (MethodNode method : classNode.methods) {
            if (!method.name.equals("saveToFile") && !method.name.equals("func_147149_a")) {
                continue;
            }

            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; ) {
                AbstractInsnNode next = insn.getNext();
                if (insn instanceof MethodInsnNode) {
                    MethodInsnNode methodInsn = (MethodInsnNode) insn;
                    if (methodInsn.getOpcode() == Opcodes.INVOKESTATIC
                            && methodInsn.owner.equals("com/falsepattern/lib/internal/logging/CrashImprover")
                            && methodInsn.name.equals("injectLatest")
                            && methodInsn.desc.equals("(Ljava/io/FileWriter;)V")) {
                        AbstractInsnNode previous = insn.getPrevious();
                        if (previous != null && previous.getOpcode() == Opcodes.DUP) {
                            method.instructions.remove(previous);
                        }
                        method.instructions.remove(insn);
                        modified = true;
                    }
                }
                insn = next;
            }
        }

        if (!modified) {
            return classBytes;
        }

        LOG.info("Removed FalsePatternLib crash log append hook from {}", name);
        ClassWriter writer = new ClassWriter(0);
        classNode.accept(writer);
        return writer.toByteArray();
    }

    public static byte[] transformDragonAPI(String name, byte[] classBytes) {
        if (side == Side.SERVER)
            return classBytes;
        LOG.info("Adding DragonAPI startup jingle config gate to {}", name);
        ClassNode classNode = new ClassNode();
        ClassReader reader = new ClassReader(classBytes);
        reader.accept(classNode, 0);
        String methodName = "onGameLoaded";
        MethodNode mn = null;
        for (MethodNode node : classNode.methods) {
            if (node.name.equals(methodName)) {
                mn = node;
                break;
            }
        }
        if (mn == null) {
            throw new RuntimeException("Could not find method with name " + methodName);
        }
        AbstractInsnNode min = getMethodCall(mn,
                "Reika/DragonAPI/Auxiliary/Trackers/ReflectiveFailureTracker",
                "print",
                "print",
                "()V");
        LabelNode playJingle = new LabelNode();
        InsnList jingleGate = new InsnList();
        jingleGate.add(new FieldInsnNode(
                Opcodes.GETSTATIC,
                "com/voidsrift/riftflux/ModConfig",
                "playDragonAPIStartupJingle",
                "Z"
        ));
        jingleGate.add(new JumpInsnNode(Opcodes.IFNE, playJingle));
        jingleGate.add(new InsnNode(Opcodes.RETURN));
        jingleGate.add(playJingle);
        mn.instructions.insert(min, jingleGate);
        ClassWriter writer = new SafeClassWriter(ClassWriter.COMPUTE_FRAMES);
        classNode.accept(writer);
        return writer.toByteArray();
    }

    public static byte[] transformDragonAPICoreLogging(String name, byte[] classBytes) {
        ClassNode classNode = readClass(classBytes);
        boolean modified = false;
        modified |= replaceVoidMethodBody(classNode, "debugPrint", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "debug", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "log", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "logError", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "logError", "(Ljava/lang/Object;Lcpw/mods/fml/relauncher/Side;)V");
        if (!modified) {
            return classBytes;
        }
        LOG.info("Disabled DragonAPI core log entry points in {}", name);
        return writeClass(classNode);
    }

    public static byte[] transformDragonAPIModLogger(String name, byte[] classBytes) {
        ClassNode classNode = readClass(classBytes);
        boolean modified = false;
        modified |= replaceVoidMethodBody(classNode, "debug", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "log", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "logError", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "warn", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "write", "(Lorg/apache/logging/log4j/Level;Ljava/lang/String;)V");
        if (!modified) {
            return classBytes;
        }
        LOG.info("Disabled DragonAPI shared mod logger output in {}", name);
        return writeClass(classNode);
    }

    public static byte[] transformReikaJavaLibraryLogging(String name, byte[] classBytes) {
        ClassNode classNode = readClass(classBytes);
        boolean modified = false;
        modified |= replaceVoidMethodBody(classNode, "pConsole", "(Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "pConsole", "(Lorg/apache/logging/log4j/Level;Ljava/lang/Object;)V");
        modified |= replaceVoidMethodBody(classNode, "dumpStack", "()V");
        modified |= replaceVoidMethodBody(classNode, "writeLineToConsoleAndLogs", "(Lorg/apache/logging/log4j/Level;Ljava/lang/String;)V");
        if (!modified) {
            return classBytes;
        }
        LOG.info("Disabled DragonAPI console/log sink in {}", name);
        return writeClass(classNode);
    }

    public static byte[] stripDragonAPIDirectDebugOutput(String name, byte[] classBytes) {
        ClassNode classNode = readClass(classBytes);
        boolean modified = false;
        for (MethodNode method : classNode.methods) {
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; ) {
                AbstractInsnNode next = insn.getNext();
                if (insn instanceof MethodInsnNode) {
                    MethodInsnNode methodInsn = (MethodInsnNode)insn;
                    if (isThreadDumpStack(methodInsn) || isThrowablePrintStackTrace(methodInsn)) {
                        replaceInvocationWithPops(method, methodInsn);
                        modified = true;
                    }
                }
                insn = next;
            }
        }
        if (!modified) {
            return classBytes;
        }
        LOG.info("Disabled DragonAPI direct stack dump/printStackTrace calls in {}", name);
        return writeClass(classNode);
    }

    private static ClassNode readClass(byte[] classBytes) {
        ClassNode classNode = new ClassNode();
        ClassReader reader = new ClassReader(classBytes);
        reader.accept(classNode, 0);
        return classNode;
    }

    private static byte[] writeClass(ClassNode classNode) {
        ClassWriter writer = new SafeClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        classNode.accept(writer);
        return writer.toByteArray();
    }

    /**
     * DragonAPI classes can reference optional mod APIs (for example Mystcraft). When those APIs are absent,
     * ASM frame recomputation can throw while resolving common supertypes. Fall back to Object in that case.
     */
    public static final class SafeClassWriter extends ClassWriter {
        public SafeClassWriter(int flags) {
            super(flags);
        }

        public SafeClassWriter(ClassReader classReader, int flags) {
            super(classReader, flags);
        }

        @Override
        protected String getCommonSuperClass(String type1, String type2) {
            try {
                return super.getCommonSuperClass(type1, type2);
            } catch (Throwable ignored) {
                return "java/lang/Object";
            }
        }
    }

    private static boolean replaceVoidMethodBody(ClassNode classNode, String methodName, String desc) {
        for (MethodNode method : classNode.methods) {
            if (!method.name.equals(methodName) || !method.desc.equals(desc)) {
                continue;
            }
            method.instructions.clear();
            method.tryCatchBlocks.clear();
            method.instructions.add(new InsnNode(Opcodes.RETURN));
            method.maxStack = 0;
            return true;
        }
        return false;
    }

    private static boolean isThreadDumpStack(MethodInsnNode methodInsn) {
        return methodInsn.getOpcode() == Opcodes.INVOKESTATIC
                && methodInsn.owner.equals("java/lang/Thread")
                && methodInsn.name.equals("dumpStack")
                && methodInsn.desc.equals("()V");
    }

    private static boolean isThrowablePrintStackTrace(MethodInsnNode methodInsn) {
        return methodInsn.getOpcode() != Opcodes.INVOKESTATIC
                && methodInsn.name.equals("printStackTrace")
                && (methodInsn.desc.equals("()V")
                || methodInsn.desc.equals("(Ljava/io/PrintStream;)V")
                || methodInsn.desc.equals("(Ljava/io/PrintWriter;)V"));
    }

    private static void replaceInvocationWithPops(MethodNode method, MethodInsnNode methodInsn) {
        InsnList replacement = new InsnList();
        Type[] args = Type.getArgumentTypes(methodInsn.desc);
        for (int i = args.length - 1; i >= 0; i--) {
            replacement.add(new InsnNode(args[i].getSize() == 2 ? Opcodes.POP2 : Opcodes.POP));
        }
        if (methodInsn.getOpcode() != Opcodes.INVOKESTATIC) {
            replacement.add(new InsnNode(Opcodes.POP));
        }
        method.instructions.insertBefore(methodInsn, replacement);
        method.instructions.remove(methodInsn);
    }

    public static MethodInsnNode getMethodCall(MethodNode mn, String owner, String nameDeobf, String nameObf, String sig) {
        for (int i = 0; i < mn.instructions.size(); i++) {
            AbstractInsnNode ain = mn.instructions.get(i);
            if (ain instanceof MethodInsnNode) {
                MethodInsnNode min = (MethodInsnNode)ain;
                if (min.owner.equals(owner) && (min.name.equals(nameDeobf) || min.name.equals(nameObf)) && min.desc.equals(sig)) {
                    return min;
                }
            }
        }
        throw new RuntimeException("Could not find method call " +nameDeobf);
    }
}
