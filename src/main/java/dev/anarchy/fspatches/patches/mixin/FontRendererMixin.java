package dev.anarchy.fspatches.patches.mixin;

import cpw.mods.fml.client.SplashProgress;
import lombok.SneakyThrows;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(FontRenderer.class)
public abstract class FontRendererMixin {

    @Shadow public abstract int drawString(String p_78276_1_, int p_78276_2_, int p_78276_3_, int p_78276_4_);

    @SneakyThrows
    private static boolean isSplashProgressDone() {
        Field field = SplashProgress.class.getDeclaredField("done");
        field.setAccessible(true);
        return (boolean) field.get(null);
    }

    // correct a stupid bug in the loader.
    // it use a custom color, but make a FontRenderer.drawString() in black...
    // so it does not work.
    @Inject(method = "drawString(Ljava/lang/String;III)I", at = @At("HEAD"), cancellable = true)
    public void onDrawString(String p_78276_1_, int p_78276_2_, int p_78276_3_, int p_78276_4_, CallbackInfoReturnable<Integer> cir) {
        if (p_78276_4_ == 0x000000 && !isSplashProgressDone()) {
            cir.setReturnValue(drawString(p_78276_1_, p_78276_2_, p_78276_3_, 0xEE4540));
            cir.cancel();
        }
    }

}
