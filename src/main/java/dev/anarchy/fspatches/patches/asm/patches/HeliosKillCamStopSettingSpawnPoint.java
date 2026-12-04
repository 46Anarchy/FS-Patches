package dev.anarchy.fspatches.patches.asm.patches;

import dev.anarchy.fspatches.patches.asm.BasePatch;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

public class HeliosKillCamStopSettingSpawnPoint extends BasePatch {

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;
        if (!transformedName.equals("fr.paladium.helios.module.killcam.server.manager.KillCamManager")) {
            return basicClass;
        }

        ClassReader cr = new ClassReader(basicClass);
        ClassNode cn = new ClassNode();
        cr.accept(cn, 0);

        for (MethodNode mn : cn.methods) {
            if (mn.name.equals("start")) {
                mn.instructions.clear();
                mn.tryCatchBlocks.clear();
                mn.instructions.add(new InsnNode(Opcodes.ACONST_NULL));
                mn.instructions.add(new InsnNode(Opcodes.ARETURN));
            } else if (mn.name.equals("stop")) {
                mn.instructions.clear();
                mn.tryCatchBlocks.clear();
                mn.instructions.add(new InsnNode(Opcodes.RETURN));
            }
        }

        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }
}
