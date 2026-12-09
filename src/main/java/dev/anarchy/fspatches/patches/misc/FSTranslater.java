package dev.anarchy.fspatches.patches.misc;

import dev.anarchy.fspatches.Fspatches;
import fr.paladium.translate.common.controller.TranslateController;
import fr.paladium.translate.common.texttotranslate.TTTDefault;
import lombok.SneakyThrows;
import net.minecraft.util.StatCollector;

import java.lang.reflect.Field;

public class FSTranslater extends TTTDefault {

    @Override public String translate(String key, Object... args) {
        String result = TranslateController.getInstance().getDefaultTranslation().translate(key, args);

        if (result.equalsIgnoreCase(key)) {
            result = StatCollector.translateToLocalFormatted(key, args);
        }

        if (result.equalsIgnoreCase(key) || result.startsWith("Format error: ")) {
            // Fspatches.LOG.info("Could not translate key {}", key);
        }

        return result;
    }

    @SneakyThrows
    public static void inject() {
        Fspatches.LOG.info("Trying to override TTTDefault");

        Field field = TTTDefault.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, new FSTranslater());
    }
}
