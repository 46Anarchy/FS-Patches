package dev.anarchy.fspatches.patches.asm;

import lombok.SneakyThrows;
import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;
import org.reflections.Reflections;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PatchDispatcher implements net.minecraft.launchwrapper.IClassTransformer {

    private static volatile List<IClassTransformer> transformers;

    public static Set<Class<? extends BasePatch>> findAll() {
        Reflections reflections = new Reflections(
                "dev.anarchy.fspatches.patches.asm.patches"
        );

        return reflections.getSubTypesOf(BasePatch.class);
    }

    @SneakyThrows
    private static void overrideForgeSplashScreen() {
        Launch.blackboard.put("optifine.ForgeSplashCompatible", true);

        File configDir = new File("config");
        File configFile = new File("config/splash.properties");

        if (!configDir.exists())
            configDir.mkdir();
        if (configFile.exists())
            configFile.delete();

        FileWriter writer = new FileWriter(configFile);
        writer.write("logoTexture=fspatches\\:textures/widgets/splash/logo_custom.png\n" +
                "background=0x2D132C\n" +
                "font=0xEE4540\n" +
                "barBackground=0x510A32\n" +
                "barBorder=0xC72B40\n" +
                "rotate=false\n" +
                "bar=0x7F1437\n" +
                "enabled=true\n" +
                "resourcePackPath=resources\n" +
                "logoOffset=0\n" +
                "forgeTexture=fspatches\\:textures/widgets/splash/logo_small.png\n" +
                "fontTexture=textures/font/ascii.png");
        writer.flush();
        writer.close();
    }

    private static void init() {
        if (transformers != null) return;

        overrideForgeSplashScreen();

        transformers = new ArrayList<>();

        Set<Class<? extends BasePatch>> found = PatchDispatcher.findAll();

        for (Class<? extends BasePatch> c : found) {
            try {
                BasePatch patch = c.newInstance();
                transformers.add(patch);
                System.out.println("[FSASM] Loaded patch: " + c.getName());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        init();

        byte[] data = basicClass;

        for (IClassTransformer t : transformers) {
            data = t.transform(name, transformedName, data);
        }

        return data;
    }
}
