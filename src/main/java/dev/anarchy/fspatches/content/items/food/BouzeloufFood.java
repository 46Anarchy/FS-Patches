package dev.anarchy.fspatches.content.items.food;

import dev.anarchy.fspatches.proxies.ServerProxy;
import dev.anarchy.fspatches.registering.annotation.RegisterItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Random;

@RegisterItem("bouzelouf")
public class BouzeloufFood extends ItemFood {

    private static final Random rng = new Random();

    public BouzeloufFood() {
        super(10, 6.0f, false);
        this.setUnlocalizedName("bouzelouf");
        this.setTextureName("fspatches:bouzelouf");
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    @Override protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);

        if (!world.isRemote) {
            int ticks = (int) (rng.nextFloat() * 300) * 20;
            ticks = Math.max(60 * 20, ticks); // <-- at least one minute of cooldown

            if (player.getEntityData().getInteger("BOUZELOUF_COOLDOWN") != 0)
                return;

            player.getEntityData().setInteger("BOUZELOUF_COOLDOWN", ticks);

            ServerProxy.FSScheduler.instance.add(() -> {
                int currentTick = player.getEntityData().getInteger("BOUZELOUF_COOLDOWN");
                if (--currentTick <= 0) {
                    // apply all effects

                    return true;
                }
                player.getEntityData().setInteger("BOUZELOUF_COOLDOWN", currentTick);
                return false;
            });
        }
    }
}
