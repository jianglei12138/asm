package jdk27;

import java.io.FileOutputStream;
import java.io.IOException;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Generates classes with implicit and explicit early larval stack map frames.
 * TODO: generate them instead with javac, from a Java source file, when and if possible. Otherwise
 * generate them with the OpenJDK asmtools, when possible.
 *
 * @author Eric Bruneton
 */
public class DumpAllFrames implements Opcodes {

  public static void main(final String[] args) throws IOException {
    FileOutputStream fileOutputStream = new FileOutputStream("SmallFrames.class");
    fileOutputStream.write(dump("jdk27/SmallFrames", 0));
    fileOutputStream.close();

    fileOutputStream = new FileOutputStream("LargeFrames.class");
    fileOutputStream.write(dump("jdk27/LargeFrames", 33));
    fileOutputStream.close();
  }

  public static byte[] dump(String className, int copiesPerField) {
    String[] gCopies = new String[copiesPerField];
    String[] fCopies = new String[copiesPerField];
    for (int i = 0; i < copiesPerField; ++i) {
      gCopies[i] = "g" + String.format("%02d", i);
      fCopies[i] = "f" + String.format("%02d", i);
    }

    ClassWriter classWriter = new ClassWriter(0);
    classWriter.visit(V27, ACC_PUBLIC | ACC_SUPER, className, null, "java/lang/Object", null);

    classWriter.visitField(ACC_STATIC, "S", "Ljava/lang/String;", null, null).visitEnd();
    classWriter.visitField(0, "h", "J", null, null).visitEnd();
    classWriter.visitField(ACC_STRICT_INIT, "g", "I", null, null).visitEnd();
    for (int i = 0; i < copiesPerField; ++i) {
      classWriter.visitField(ACC_STRICT_INIT, gCopies[i], "I", null, null).visitEnd();
    }
    classWriter.visitField(ACC_STRICT_INIT, "f", "I", null, null).visitEnd();
    for (int i = 0; i < copiesPerField; ++i) {
      classWriter.visitField(ACC_STRICT_INIT, fCopies[i], "I", null, null).visitEnd();
    }

    // ClassName(int x) {
    //   this(x > 0 ? 1 : -1, x > 0 ? x : -x);
    // }
    MethodVisitor methodVisitor;
    methodVisitor = classWriter.visitMethod(0, "<init>", "(I)V", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), early larval, with all strict init fields unset.
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitVarInsn(ILOAD, 1);
    Label label0 = new Label();
    methodVisitor.visitJumpInsn(IFLE, label0);
    methodVisitor.visitInsn(ICONST_1);
    Label label1 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label1);
    methodVisitor.visitLabel(label0);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(F_SAME1, 0, null, 1, new Object[] {UNINITIALIZED_THIS}, null);
    methodVisitor.visitInsn(ICONST_M1);
    methodVisitor.visitLabel(label1);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(
        F_FULL,
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        null);
    methodVisitor.visitVarInsn(ILOAD, 1);
    Label label2 = new Label();
    methodVisitor.visitJumpInsn(IFLE, label2);
    methodVisitor.visitVarInsn(ILOAD, 1);
    Label label3 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label3);
    methodVisitor.visitLabel(label2);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(
        F_FULL,
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        null);
    methodVisitor.visitVarInsn(ILOAD, 1);
    methodVisitor.visitInsn(INEG);
    methodVisitor.visitLabel(label3);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(
        F_FULL,
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        3,
        new Object[] {UNINITIALIZED_THIS, INTEGER, INTEGER},
        null);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, className, "<init>", "(II)V", false);
    methodVisitor.visitInsn(RETURN);
    methodVisitor.visitMaxs(3, 2);
    methodVisitor.visitEnd();

    // ClassName(short x) {
    //   if (x > 0) {
    //     this.f = 0;
    //     goto L0;
    //   } else {
    //     this.g = 0;
    //     goto L1;
    //   }
    //  L0:
    //   goto L2;
    //  L1:
    //   goto L2;
    //  L2:
    //   this(0);
    // }
    if (copiesPerField == 0) {
      methodVisitor = classWriter.visitMethod(0, "<init>", "(S)V", null, null);
      methodVisitor.visitCode();
      // Implicit first frame (not visited), early larval, with all strict init fields unset.
      methodVisitor.visitVarInsn(ILOAD, 1);
      label3 = new Label();
      methodVisitor.visitJumpInsn(IFLE, label3);
      methodVisitor.visitVarInsn(ALOAD, 0);
      methodVisitor.visitInsn(ICONST_0);
      methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
      label0 = new Label();
      methodVisitor.visitJumpInsn(GOTO, label0);
      methodVisitor.visitLabel(label3);
      // Implicit early larval frame, with unset fields identical to those of the previous frame.
      methodVisitor.visitFrame(F_SAME, 0, null, 0, null, null);
      methodVisitor.visitVarInsn(ALOAD, 0);
      methodVisitor.visitInsn(ICONST_0);
      methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
      label1 = new Label();
      methodVisitor.visitJumpInsn(GOTO, label1);
      methodVisitor.visitLabel(label0);
      // Explicit early larval frame.
      methodVisitor.visitFrame(F_SAME, 0, null, 0, null, new String[] {"g", "I"});
      label2 = new Label();
      methodVisitor.visitJumpInsn(GOTO, label2);
      methodVisitor.visitLabel(label1);
      // Explicit early larval frame with same number of unset fields as previous one.
      methodVisitor.visitFrame(F_SAME, 0, null, 0, null, new String[] {"f", "I"});
      methodVisitor.visitJumpInsn(GOTO, label2);
      methodVisitor.visitLabel(label2);
      // Explicit early larval frame with different number of unset fields than previous one.
      methodVisitor.visitFrame(F_SAME, 0, null, 0, null, new String[] {"g", "I", "f", "I"});
      methodVisitor.visitVarInsn(ALOAD, 0);
      methodVisitor.visitInsn(ICONST_0);
      methodVisitor.visitMethodInsn(INVOKESPECIAL, className, "<init>", "(I)V", false);
      methodVisitor.visitInsn(RETURN);
      methodVisitor.visitMaxs(2, 2);
      methodVisitor.visitEnd();
    }

    // ClassName(int f, int g) {
    //   this.f = f > 0 ? f : g;
    //   this.g = f > 0 ? g : f;
    //   super();
    // }
    methodVisitor = classWriter.visitMethod(0, "<init>", "(II)V", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), early larval, with all strict init fields unset.
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitVarInsn(ILOAD, 1);
    label0 = new Label();
    methodVisitor.visitJumpInsn(IFLE, label0);
    methodVisitor.visitVarInsn(ILOAD, 1);
    label1 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label1);
    methodVisitor.visitLabel(label0);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(F_SAME1, 0, null, 1, new Object[] {UNINITIALIZED_THIS}, null);
    methodVisitor.visitVarInsn(ILOAD, 2);
    methodVisitor.visitLabel(label1);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(
        F_FULL,
        3,
        new Object[] {UNINITIALIZED_THIS, INTEGER, INTEGER},
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        null);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, fCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitVarInsn(ILOAD, 1);
    label2 = new Label();
    methodVisitor.visitJumpInsn(IFLE, label2);
    methodVisitor.visitVarInsn(ILOAD, 2);
    label3 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label3);
    methodVisitor.visitLabel(label2);
    String[] unsetFields = new String[2 * (1 + copiesPerField)];
    for (int i = 0; i < 1 + copiesPerField; ++i) {
      unsetFields[2 * i] = i == 0 ? "g" : gCopies[i - 1];
      unsetFields[2 * i + 1] = "I";
    }
    // Explicit early larval frame.
    methodVisitor.visitFrame(F_SAME1, 0, null, 1, new Object[] {UNINITIALIZED_THIS}, unsetFields);
    methodVisitor.visitVarInsn(ILOAD, 1);
    methodVisitor.visitLabel(label3);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(
        F_FULL,
        3,
        new Object[] {UNINITIALIZED_THIS, INTEGER, INTEGER},
        2,
        new Object[] {UNINITIALIZED_THIS, INTEGER},
        null);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, gCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    methodVisitor.visitInsn(RETURN);
    methodVisitor.visitMaxs(copiesPerField == 0 ? 2 : 4, 3);
    methodVisitor.visitEnd();

    // ClassName(long x) {
    //   goto L0;
    //  L2:
    //   return;
    //  L1:
    //   super();
    //   goto L2;
    //  L0:
    //   this.f = 0;
    //   this.g = 0;
    //   goto L1;
    // }
    if (copiesPerField == 0) {
      methodVisitor = classWriter.visitMethod(0, "<init>", "(J)V", null, null);
      methodVisitor.visitCode();
      // Implicit first frame (not visited), early larval, with all strict init fields unset.
      label0 = new Label();
      methodVisitor.visitJumpInsn(GOTO, label0);
      label2 = new Label();
      methodVisitor.visitLabel(label2);
      // Unrestricted frame (locals do not contain UINITIALIZED_THIS).
      methodVisitor.visitFrame(F_FULL, 2, new Object[] {className, LONG}, 0, null, null);
      methodVisitor.visitInsn(RETURN);
      label1 = new Label();
      methodVisitor.visitLabel(label1);
      // Implicit early larval frame, with no unset fields since the previous frame is unrestricted.
      methodVisitor.visitFrame(F_FULL, 2, new Object[] {UNINITIALIZED_THIS, LONG}, 0, null, null);
      methodVisitor.visitVarInsn(ALOAD, 0);
      methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
      methodVisitor.visitJumpInsn(GOTO, label2);
      methodVisitor.visitLabel(label0);
      // Explicit early larval frame.
      methodVisitor.visitFrame(F_SAME, 0, null, 0, null, new String[] {"g", "I", "f", "I"});
      methodVisitor.visitVarInsn(ALOAD, 0);
      methodVisitor.visitInsn(ICONST_0);
      methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
      methodVisitor.visitVarInsn(ALOAD, 0);
      methodVisitor.visitInsn(ICONST_0);
      methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
      methodVisitor.visitJumpInsn(GOTO, label1);
      methodVisitor.visitMaxs(2, 3);
      methodVisitor.visitEnd();
    }

    // ClassName(int f, int g, int h) {
    //   try {
    //     this.f = f;
    //     this.g = g;
    //     super();
    //   } catch (Error e) {
    //     throw e;
    //   }
    // }
    methodVisitor = classWriter.visitMethod(0, "<init>", "(III)V", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), early larval, with all strict init fields unset.
    label0 = new Label();
    label1 = new Label();
    methodVisitor.visitTryCatchBlock(label0, label1, label1, null);
    methodVisitor.visitLabel(label0);
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitVarInsn(ILOAD, 1);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, fCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitVarInsn(ILOAD, 2);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, gCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    methodVisitor.visitInsn(RETURN);
    methodVisitor.visitLabel(label1);
    // Erroneous frame.
    methodVisitor.visitFrame(
        F_FULL,
        4,
        new Object[] {TOP, INTEGER, INTEGER, INTEGER},
        1,
        new Object[] {"java/lang/Throwable"},
        null);
    methodVisitor.visitInsn(ATHROW);
    methodVisitor.visitMaxs(copiesPerField == 0 ? 2 : 4, 4);
    methodVisitor.visitEnd();

    // ClassName() {
    //   goto L0
    //  L1:
    //   super();
    //   return;
    //  L0:
    //   this.f = 0;
    //   this.g = 0;
    //   goto L1
    // }
    methodVisitor = classWriter.visitMethod(0, "<init>", "()V", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), early larval, with all strict init fields unset.
    label0 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label0);
    label1 = new Label();
    methodVisitor.visitLabel(label1);
    // Explicit early larval frame with no unset fields.
    methodVisitor.visitFrame(F_SAME, 0, null, 0, null, new String[0]);
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    methodVisitor.visitInsn(RETURN);
    methodVisitor.visitLabel(label0);
    unsetFields = new String[4 * (1 + copiesPerField)];
    for (int i = 0; i < 1 + copiesPerField; ++i) {
      unsetFields[2 * i] = i == 0 ? "g" : gCopies[i - 1];
      unsetFields[2 * i + 1] = "I";
      unsetFields[2 * i + 2 * (1 + copiesPerField)] = i == 0 ? "f" : fCopies[i - 1];
      unsetFields[2 * i + 1 + 2 * (1 + copiesPerField)] = "I";
    }
    // Explicit early larval frame.
    methodVisitor.visitFrame(F_SAME, 0, null, 0, null, unsetFields);
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ICONST_0);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, fCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ICONST_0);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, gCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitJumpInsn(GOTO, label1);
    methodVisitor.visitMaxs(copiesPerField == 0 ? 2 : 4, 1);
    methodVisitor.visitEnd();

    // ClassName(boolean b) {
    //   goto L0
    //  L1:
    //   return;
    //  L0:
    //   this.f = 0;
    //   this.g = 0;
    //   super();
    //   goto L1
    // }
    methodVisitor = classWriter.visitMethod(0, "<init>", "(Z)V", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), early larval, with all strict init fields unset.
    label0 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label0);
    label1 = new Label();
    methodVisitor.visitLabel(label1);
    // Unrestricted frame.
    methodVisitor.visitFrame(F_FULL, 2, new Object[] {className, INTEGER}, 0, null, null);
    methodVisitor.visitInsn(RETURN);
    methodVisitor.visitLabel(label0);
    unsetFields = new String[4 * (1 + copiesPerField)];
    for (int i = 0; i < 1 + copiesPerField; ++i) {
      unsetFields[2 * i] = i == 0 ? "g" : gCopies[i - 1];
      unsetFields[2 * i + 1] = "I";
      unsetFields[2 * i + 2 * (1 + copiesPerField)] = i == 0 ? "f" : fCopies[i - 1];
      unsetFields[2 * i + 1 + 2 * (1 + copiesPerField)] = "I";
    }
    // Explicit early larval frame.
    methodVisitor.visitFrame(
        F_FULL, 2, new Object[] {UNINITIALIZED_THIS, INTEGER}, 0, null, unsetFields);
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ICONST_0);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, fCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ICONST_0);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, gCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    methodVisitor.visitJumpInsn(GOTO, label1);
    methodVisitor.visitMaxs(copiesPerField == 0 ? 2 : 4, 2);
    methodVisitor.visitEnd();

    // ClassName(byte b) {
    //   goto L0
    //  L1:
    //   this.f = 0;
    //   this.g = 0;
    //   super();
    //   return;
    //  L0:
    //   ClassName other = new ClassName();
    //   other.f = 1;
    //   other.g = 1;
    //   goto L1
    // }
    methodVisitor = classWriter.visitMethod(0, "<init>", "(B)V", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), early larval, with all strict init fields unset.
    label0 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label0);
    label1 = new Label();
    methodVisitor.visitLabel(label1);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(F_SAME, 0, null, 0, null, null);
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ICONST_0);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, fCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ICONST_0);
    for (int i = 0; i < copiesPerField; ++i) {
      methodVisitor.visitInsn(DUP2);
      methodVisitor.visitFieldInsn(PUTFIELD, className, gCopies[i], "I");
    }
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    methodVisitor.visitInsn(RETURN);
    methodVisitor.visitLabel(label0);
    // Implicit early larval frame, with unset fields identical to those of the previous frame.
    methodVisitor.visitFrame(F_SAME, 0, null, 0, null, null);
    methodVisitor.visitTypeInsn(NEW, className);
    methodVisitor.visitInsn(DUP);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, className, "<init>", "()V", false);
    methodVisitor.visitInsn(DUP);
    methodVisitor.visitInsn(ICONST_1);
    // Put field instructions on a target different from UNINITIALIZED_THIS.
    // This test that they do remove fields from the unset fields.
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitInsn(ICONST_1);
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitJumpInsn(GOTO, label1);
    methodVisitor.visitMaxs(copiesPerField == 0 ? 3 : 4, 2);
    methodVisitor.visitEnd();

    // static ClassName new() {
    //   ClassName other;
    //   goto L0
    //  L1:
    //   return other;
    //  L0:
    //   other = new ClassName();
    //   other.f = 1;
    //   other.g = 1;
    //   goto L1
    // }
    methodVisitor = classWriter.visitMethod(ACC_STATIC, "new", "()L" + className + ";", null, null);
    methodVisitor.visitCode();
    // Implicit first frame (not visited), unrestricted (this is method, not a constructor).
    label0 = new Label();
    methodVisitor.visitJumpInsn(GOTO, label0);
    label1 = new Label();
    methodVisitor.visitLabel(label1);
    // Unrestricted frame.
    methodVisitor.visitFrame(F_APPEND, 1, new Object[] {className}, 0, null, null);
    methodVisitor.visitVarInsn(ALOAD, 0);
    methodVisitor.visitInsn(ARETURN);
    methodVisitor.visitLabel(label0);
    // Unrestricted frame.
    methodVisitor.visitFrame(F_CHOP, 1, null, 0, null, null);
    methodVisitor.visitTypeInsn(NEW, className);
    methodVisitor.visitInsn(DUP);
    methodVisitor.visitMethodInsn(INVOKESPECIAL, className, "<init>", "()V", false);
    methodVisitor.visitInsn(DUP);
    methodVisitor.visitInsn(ICONST_1);
    methodVisitor.visitFieldInsn(PUTFIELD, className, "f", "I");
    methodVisitor.visitInsn(DUP);
    methodVisitor.visitInsn(ICONST_1);
    methodVisitor.visitFieldInsn(PUTFIELD, className, "g", "I");
    methodVisitor.visitVarInsn(ASTORE, 0);
    methodVisitor.visitJumpInsn(GOTO, label1);
    methodVisitor.visitMaxs(3, 1);
    methodVisitor.visitEnd();

    classWriter.visitEnd();
    return classWriter.toByteArray();
  }
}
