package dev.anarchy.fspatches.patches.asm.patches;

import dev.anarchy.fspatches.patches.asm.BasePatch;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public class FMLSplashProgressDontChangeColorOfImages extends BasePatch {
    @Override public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null)
            return null;

        if (!transformedName.startsWith("cpw.mods.fml.client.SplashProgress"))
            return basicClass;

        ClassNode node = new ClassNode();
        new ClassReader(basicClass).accept(node, 0);

        for (MethodNode method : node.methods) {
            if (method.name.equals("run")) {
                for (AbstractInsnNode inst : method.instructions.toArray()) {
                    if (inst instanceof MethodInsnNode) {
                        MethodInsnNode mNode = (MethodInsnNode) inst;
                        if (mNode.name.equals("setColor")) {
                            InsnList override = new InsnList();
                            override.add(new InsnNode(Opcodes.POP));
                            override.add(new LdcInsnNode(0xFFFFFF));
                            method.instructions.insertBefore(inst, override);
                        }
                    }
                }
            }
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
        node.accept(writer);
        return writer.toByteArray();
    }
}
