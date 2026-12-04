package dev.anarchy.fspatches.listeners.server;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import dev.anarchy.fspatches.registering.AnnotationScanner;
import fr.paladium.palaforgeutils.lib.inventory.InventoryUtils;
import fr.paladium.palaforgeutils.lib.item.ItemUtils;
import fr.paladium.palaforgeutils.lib.scheduler.FMLServerScheduler;
import fr.paladium.palamod.api.ItemsRegister;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.world.BlockEvent;

import java.util.Random;

public class ServerEventListener {

    private final static Random random = new Random();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.isCanceled() && event.block == Blocks.stone) {
            if (random.nextFloat() * 100 <= 0.01f) {
                FMLServerScheduler.getInstance().add(() -> InventoryUtils.giveOrDropitems(event.getPlayer(), new ItemStack(ItemsRegister.LEGENDARYSTONE_FORTUNE)));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityKill(LivingDeathEvent event) {
        if (!event.isCanceled() && event.source.getEntity() != null && event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.source.getEntity();
            ItemStack stack = null;
            if (random.nextFloat() * 100 <= 0.05f) {
                if (event.entity instanceof EntityEnderman)
                    stack = new ItemStack(ItemsRegister.LEGENDARYSTONE_TELEPORTATION);
                else if (event.entity instanceof EntityCreeper)
                    stack = new ItemStack(ItemsRegister.LEGENDARYSTONE_CHAOS);
            }
            if (random.nextFloat() * 100 <= 5.0f) {
                if (event.entity instanceof EntityCow) {
                    // should drop between 1 and 4 ?
                    stack = new ItemStack(AnnotationScanner.getItem("bouzelouf"), (random.nextInt() % 3) + 1);
                }
            }
            if (random.nextFloat() * 100 <= 0.001f) {
                stack = new ItemStack(AnnotationScanner.getItem("legendary_stone_new_random"));
            }
            if (stack != null)
                ItemUtils.spawnItemAtEntity(event.entity, stack);
        }
    }
}
