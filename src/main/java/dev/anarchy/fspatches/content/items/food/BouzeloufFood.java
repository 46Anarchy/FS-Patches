package dev.anarchy.fspatches.content.items.food;

import dev.anarchy.fspatches.registering.annotation.RegisterItem;
import fr.paladium.palamod.util.DurationConverter;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import java.util.Random;

@RegisterItem("bouzelouf")
public class BouzeloufFood extends ItemFood {

    private static final Random rng = new Random();

    public BouzeloufFood() {
        super(5, 6.0f, false);
        this.setUnlocalizedName("bouzelouf");
        this.setTextureName("fspatches:bouzelouf");
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    @Override protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);

        if (!world.isRemote) {
            int ticks = (int) (rng.nextFloat() * 300);
            ticks = Math.max(60, ticks);

            long time = System.currentTimeMillis() + (ticks * 1000);

            if (player.getEntityData().getLong("BOUZELOUF_COOLDOWN") != 0)
                return;

            player.addChatComponentMessage(new ChatComponentText("[FSPatch] votre bouzelouf sera digere dans " + DurationConverter.fromMillisToString(time - System.currentTimeMillis())));

            player.getEntityData().setLong("BOUZELOUF_COOLDOWN", time);
        }
    }
}
