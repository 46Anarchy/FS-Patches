package dev.anarchy.fspatches.content.items.stones;

import dev.anarchy.fspatches.content.items.AbstractCustomLegendaryStone;
import dev.anarchy.fspatches.registering.FSRecipe;
import dev.anarchy.fspatches.registering.annotation.RegisterItem;
import dev.anarchy.fspatches.registering.annotation.RequiresMod;
import fr.paladium.palaforgeutils.lib.inventory.InventoryUtils;
import fr.paladium.palaforgeutils.lib.scheduler.FMLServerScheduler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

@RequiresMod("palamod")
@RegisterItem("legendary_stone_kamikaze_stone")
public class KamikazeLegendaryStone extends AbstractCustomLegendaryStone {
    public KamikazeLegendaryStone() {
        super("KAMIKAZE", Effect.CHAOS);
    }

    @Override
    protected long getCooldown() {
        return 1000 * 60 * 60; // one hour
    }

    @Override
    protected ItemStack onLGPop(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        --itemStack.stackSize;
        FMLServerScheduler.getInstance().add(() -> InventoryUtils.removeItems(entityPlayer, itemStack, 1));

        entityPlayer.addChatComponentMessage(new ChatComponentText("[FSPATCHES] : la LG de kamikaze n'existe plus :)"));
        return itemStack;
    }

    @Override public FSRecipe getRecipe() {
        return null;
    }
}
