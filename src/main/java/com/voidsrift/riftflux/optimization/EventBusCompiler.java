package com.voidsrift.riftflux.optimization;

import com.voidsrift.riftflux.mixinhooks.CompiledEventDispatcher;
import com.voidsrift.riftflux.mixinhooks.FastListenerListInst;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventExceptionHandler;
import cpw.mods.fml.common.eventhandler.IEventListener;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/**
 * Lazily compiles hot Forge {@code ListenerListInst} dispatch chains into small straight-line
 * bytecode classes with typed concrete handler fields. This replaces one megamorphic
 * {@code IEventListener.invoke} loop across hundreds of generated {@code ASMEventHandler_*}
 * classes with monomorphic {@code invokevirtual} callsites that the JIT can inline directly.
 */
public final class EventBusCompiler {
    public static final int COMPILE_THRESHOLD = 16;
    private static final int MAX_COMPILED_ENTRIES = 160;

    private static final String DISPATCHER_IFACE = Type.getInternalName(CompiledEventDispatcher.class);
    private static final String EVENT_INTERNAL = Type.getInternalName(Event.class);
    private static final String EVENT_DESC = "L" + EVENT_INTERNAL + ";";
    private static final String PRIORITY_INTERNAL = Type.getInternalName(EventPriority.class);
    private static final String PRIORITY_DESC = "L" + PRIORITY_INTERNAL + ";";
    private static final String LISTENER_INTERNAL = Type.getInternalName(IEventListener.class);
    private static final String LISTENER_DESC = "L" + LISTENER_INTERNAL + ";";
    private static final String EX_HANDLER_INTERNAL = Type.getInternalName(IEventExceptionHandler.class);
    private static final String FAST_STATE_INTERNAL = Type.getInternalName(FastEventBusState.class);
    private static final String SET_PHASE_FAST_DESC = "(" + EVENT_DESC + PRIORITY_DESC + ")V";
    private static final String DISPATCH_DESC = "("
            + EVENT_DESC
            + Type.getDescriptor(EventBus.class)
            + "[" + LISTENER_DESC
            + "L" + EX_HANDLER_INTERNAL + ";)V";
    private static final String HANDLE_EX_DESC = "("
            + Type.getDescriptor(EventBus.class)
            + EVENT_DESC
            + "[" + LISTENER_DESC
            + "ILjava/lang/Throwable;)V";

    public static final CompiledEventDispatcher EMPTY = new CompiledEventDispatcher() {
        @Override
        public void dispatch(Event event, EventBus bus, IEventListener[] listeners, IEventExceptionHandler handler) {
        }

        @Override
        public void dispatchCancelable(Event event, EventBus bus, IEventListener[] listeners, IEventExceptionHandler handler) {
        }
    };

    private static final AtomicInteger NEXT_ID = new AtomicInteger(0);
    private static final DispatcherClassLoader LOADER = new DispatcherClassLoader(EventBus.class.getClassLoader());

    private EventBusCompiler() {
    }

    public static CompiledEventDispatcher compile(IEventListener[] direct, byte[] kinds) {
        if (direct == null || kinds == null || direct.length != kinds.length) {
            return null;
        }
        int len = direct.length;
        if (len == 0) {
            return EMPTY;
        }
        if (len > MAX_COMPILED_ENTRIES) {
            return null;
        }
        String[] fieldInternal = new String[len];
        boolean[] isInterface = new boolean[len];
        for (int i = 0; i < len; i++) {
            if (kinds[i] == FastListenerListInst.KIND_PRIORITY) {
                if (!(direct[i] instanceof EventPriority)) {
                    return null;
                }
                continue;
            }
            IEventListener listener = direct[i];
            if (listener == null) {
                return null;
            }
            Class<?> cls = listener.getClass();
            if (canUseConcreteVirtual(cls)) {
                LOADER.registerConcreteClass(cls);
                fieldInternal[i] = Type.getInternalName(cls);
                isInterface[i] = false;
            } else {
                fieldInternal[i] = LISTENER_INTERNAL;
                isInterface[i] = true;
            }
        }

        int id = NEXT_ID.incrementAndGet();
        String className = "com.voidsrift.riftflux.optimization.generated.RFEventDispatch$" + id;
        String internalName = className.replace('.', '/');

        try {
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_SUPER,
                    internalName, null, "java/lang/Object", new String[]{ DISPATCHER_IFACE });

            for (int i = 0; i < len; i++) {
                if (kinds[i] != FastListenerListInst.KIND_PRIORITY) {
                    cw.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL, "h" + i,
                            "L" + fieldInternal[i] + ";", null, null).visitEnd();
                }
            }

            // Constructor: (IEventListener[] direct)
            MethodVisitor ctor = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "([" + LISTENER_DESC + ")V", null, null);
            ctor.visitCode();
            ctor.visitVarInsn(Opcodes.ALOAD, 0);
            ctor.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
            for (int i = 0; i < len; i++) {
                if (kinds[i] != FastListenerListInst.KIND_PRIORITY) {
                    ctor.visitVarInsn(Opcodes.ALOAD, 0);
                    ctor.visitVarInsn(Opcodes.ALOAD, 1);
                    pushInt(ctor, i);
                    ctor.visitInsn(Opcodes.AALOAD);
                    if (!isInterface[i]) {
                        ctor.visitTypeInsn(Opcodes.CHECKCAST, fieldInternal[i]);
                    }
                    ctor.visitFieldInsn(Opcodes.PUTFIELD, internalName, "h" + i, "L" + fieldInternal[i] + ";");
                }
            }
            ctor.visitInsn(Opcodes.RETURN);
            ctor.visitMaxs(0, 0);
            ctor.visitEnd();

            emitDispatch(cw, "dispatch", false, internalName, direct, kinds, fieldInternal, isInterface);
            emitDispatch(cw, "dispatchCancelable", true, internalName, direct, kinds, fieldInternal, isInterface);
            cw.visitEnd();

            Class<?> generated = LOADER.define(className, cw.toByteArray());
            return (CompiledEventDispatcher) generated.getConstructor(IEventListener[].class)
                    .newInstance((Object) direct);
        } catch (Throwable ignored) {
            // Fall back safely to the array loop if any classloader/verifier boundary rejects generation.
            return null;
        }
    }

    private static void emitDispatch(ClassWriter cw, String methodName, boolean cancelable,
            String internalName, IEventListener[] direct, byte[] kinds,
            String[] fieldInternal, boolean[] isInterface) {
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, methodName, DISPATCH_DESC, null, null);
        mv.visitCode();

        // local 5 = int idx, local 6 = Throwable ex
        mv.visitInsn(Opcodes.ICONST_0);
        mv.visitVarInsn(Opcodes.ISTORE, 5);

        Label tryStart = new Label();
        Label tryEnd = new Label();
        Label catchLabel = new Label();
        mv.visitTryCatchBlock(tryStart, tryEnd, catchLabel, "java/lang/Throwable");

        mv.visitLabel(tryStart);
        int len = direct.length;
        // Precompute jump targets for canceled events: jump directly to RETURN when no
        // receiveCanceled / generic listener follows, or jump straight to the next such
        // listener (updating phase only if the priority changed in between).
        int[] nextAfterCancel = null;
        EventPriority[] priorityAt = null;
        Label[] entryLabels = null;
        Label returnLabel = new Label();
        if (cancelable) {
            nextAfterCancel = new int[len];
            priorityAt = new EventPriority[len];
            entryLabels = new Label[len];
            EventPriority curPrio = null;
            for (int i = 0; i < len; i++) {
                if (kinds[i] == FastListenerListInst.KIND_PRIORITY) {
                    curPrio = (EventPriority) direct[i];
                }
                priorityAt[i] = curPrio;
                entryLabels[i] = new Label();
            }
            int nextSpecial = -1;
            for (int i = len - 1; i >= 0; i--) {
                nextAfterCancel[i] = nextSpecial;
                byte k = kinds[i];
                if (k != FastListenerListInst.KIND_PRIORITY && k != FastListenerListInst.KIND_ASM_NORMAL) {
                    nextSpecial = i;
                }
            }
        }
        for (int i = 0; i < len; i++) {
            if (entryLabels != null) {
                mv.visitLabel(entryLabels[i]);
            }
            byte kind = kinds[i];
            if (kind == FastListenerListInst.KIND_PRIORITY) {
                pushInt(mv, i);
                mv.visitVarInsn(Opcodes.ISTORE, 5);
                EventPriority priority = (EventPriority) direct[i];
                mv.visitVarInsn(Opcodes.ALOAD, 1);
                mv.visitFieldInsn(Opcodes.GETSTATIC, PRIORITY_INTERNAL, priority.name(), PRIORITY_DESC);
                mv.visitMethodInsn(Opcodes.INVOKESTATIC, FAST_STATE_INTERNAL, "setPhaseFast",
                        SET_PHASE_FAST_DESC, false);
            } else {
                if (cancelable && kind == FastListenerListInst.KIND_ASM_NORMAL) {
                    int targetIdx = nextAfterCancel[i];
                    mv.visitVarInsn(Opcodes.ALOAD, 1);
                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, EVENT_INTERNAL, "isCanceled", "()Z", false);
                    if (targetIdx < 0) {
                        // No receiveCanceled/generic listener follows: exit immediately.
                        mv.visitJumpInsn(Opcodes.IFNE, returnLabel);
                    } else if (priorityAt[targetIdx] == priorityAt[i]) {
                        // Same priority bucket: jump directly to next receiveCanceled/generic listener.
                        mv.visitJumpInsn(Opcodes.IFNE, entryLabels[targetIdx]);
                    } else {
                        // Priority changed between i and targetIdx: jump to the EventPriority sentinel
                        // immediately preceding targetIdx so Event.setPhase stays exact.
                        int prioIdx = targetIdx;
                        while (prioIdx > i && kinds[prioIdx] != FastListenerListInst.KIND_PRIORITY) {
                            prioIdx--;
                        }
                        mv.visitJumpInsn(Opcodes.IFNE, entryLabels[prioIdx]);
                    }
                }
                pushInt(mv, i);
                mv.visitVarInsn(Opcodes.ISTORE, 5);
                mv.visitVarInsn(Opcodes.ALOAD, 0);
                mv.visitFieldInsn(Opcodes.GETFIELD, internalName, "h" + i, "L" + fieldInternal[i] + ";");
                mv.visitVarInsn(Opcodes.ALOAD, 1);
                if (isInterface[i]) {
                    mv.visitMethodInsn(Opcodes.INVOKEINTERFACE, LISTENER_INTERNAL, "invoke",
                            "(" + EVENT_DESC + ")V", true);
                } else {
                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, fieldInternal[i], "invoke",
                            "(" + EVENT_DESC + ")V", false);
                }
            }
        }
        mv.visitLabel(returnLabel);
        mv.visitLabel(tryEnd);
        mv.visitInsn(Opcodes.RETURN);

        mv.visitLabel(catchLabel);
        mv.visitVarInsn(Opcodes.ASTORE, 6);
        mv.visitVarInsn(Opcodes.ALOAD, 4);
        mv.visitVarInsn(Opcodes.ALOAD, 2);
        mv.visitVarInsn(Opcodes.ALOAD, 1);
        mv.visitVarInsn(Opcodes.ALOAD, 3);
        mv.visitVarInsn(Opcodes.ILOAD, 5);
        mv.visitVarInsn(Opcodes.ALOAD, 6);
        mv.visitMethodInsn(Opcodes.INVOKEINTERFACE, EX_HANDLER_INTERNAL, "handleException",
                HANDLE_EX_DESC, true);
        mv.visitVarInsn(Opcodes.ALOAD, 6);
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, "com/google/common/base/Throwables", "propagate",
                "(Ljava/lang/Throwable;)Ljava/lang/RuntimeException;", false);
        mv.visitInsn(Opcodes.ATHROW);

        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }

    private static boolean canUseConcreteVirtual(Class<?> cls) {
        if (cls.isInterface() || cls.isArray() || cls.isPrimitive() || cls.isAnonymousClass()
                || !Modifier.isPublic(cls.getModifiers())) {
            return false;
        }
        // Hidden/VM-anonymous lambda classes cannot be referenced symbolically in bytecode.
        String name = cls.getName();
        if (name.indexOf('/') >= 0 || name.contains("$$Lambda")) {
            return false;
        }
        try {
            Method invoke = cls.getMethod("invoke", Event.class);
            return Modifier.isPublic(invoke.getModifiers()) && !Modifier.isStatic(invoke.getModifiers());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void pushInt(MethodVisitor mv, int value) {
        if (value >= 0 && value <= 5) {
            mv.visitInsn(Opcodes.ICONST_0 + value);
        } else if (value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.BIPUSH, value);
        } else {
            mv.visitIntInsn(Opcodes.SIPUSH, value);
        }
    }

    private static final class DispatcherClassLoader extends ClassLoader {
        // ConcurrentHashMap allows safe concurrent lookups across client/server threads when defining
        // dispatchers referencing Forge's child ASMClassLoader handler classes.
        private final ConcurrentHashMap<String, Class<?>> extraClasses = new ConcurrentHashMap<String, Class<?>>();

        DispatcherClassLoader(ClassLoader parent) {
            super(parent);
        }

        void registerConcreteClass(Class<?> cls) {
            if (cls.getClassLoader() != null && cls.getClassLoader() != getParent()) {
                extraClasses.putIfAbsent(cls.getName(), cls);
            }
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            Class<?> extra = extraClasses.get(name);
            if (extra != null) {
                return extra;
            }
            return super.findClass(name);
        }

        Class<?> define(String name, byte[] bytecode) {
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }
}
