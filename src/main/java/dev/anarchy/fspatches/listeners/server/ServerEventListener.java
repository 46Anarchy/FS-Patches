package dev.anarchy.fspatches.listeners.server;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import dev.anarchy.fspatches.registering.AnnotationScanner;
import fr.paladium.palaforgeutils.lib.item.ItemUtils;
import fr.paladium.palamod.api.ItemsRegister;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.world.BlockEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ServerEventListener {

    private final static Random random = new Random();

    private static final Random RANDOM = new Random();
    private static List<Potion> positiveEffects;
    private static final int[] POSITIVE_EFFECT_IDS = {1, 3, 5, 8, 10, 11, 12, 13, 14, 16, 21, 22, 23};

    private static List<Potion> getPositiveEffects() {
        if (positiveEffects == null) {
            positiveEffects = new ArrayList<Potion>();
            for (int id : POSITIVE_EFFECT_IDS) {
                if (id < Potion.potionTypes.length && Potion.potionTypes[id] != null) {
                    positiveEffects.add(Potion.potionTypes[id]);
                }
            }
        }
        return positiveEffects;
    }

    private void giveRandomEffects(EntityPlayerMP player) {
        List<Potion> pool = new ArrayList<Potion>(getPositiveEffects());
        Collections.shuffle(pool, RANDOM);

        int count = 1 + RANDOM.nextInt(5); // 1 to 5 effects, all distinct

        for (int i = 0; i < count && i < pool.size(); i++) {
            int duration = 1200 + RANDOM.nextInt(2401); // 1 to 3 minutes, in ticks (60 s to 180 s)
            int amplifier = RANDOM.nextInt(3);          // 0 to 2 => level 1 to 3
            player.addPotionEffect(new PotionEffect(pool.get(i).id, duration, amplifier));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        List<EntityPlayerMP> players =
                MinecraftServer.getServer().getConfigurationManager().playerEntityList;

        for (EntityPlayerMP player : players) {
            long time = player.getEntityData().getLong("BOUZELOUF_COOLDOWN");

            if (time != 0 && time < System.currentTimeMillis()) {
                giveRandomEffects(player);
                player.addChatComponentMessage(new ChatComponentText("bep"));
                player.getEntityData().setLong("BOUZELOUF_COOLDOWN", 0);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.isCanceled() && event.block == Blocks.stone) {
            if (random.nextFloat() * 100 <= 0.01f) {
                ItemUtils.spawnItemInWorld(event.world, event.x, event.y, event.z, new ItemStack(ItemsRegister.LEGENDARYSTONE_FORTUNE));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityKill(LivingDeathEvent event) {
        if (!event.isCanceled() && event.source.getEntity() != null && event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.source.getEntity();
            ItemStack stack = null;

            if (event.entity instanceof EntityPlayer) {
                event.entity.getEntityData().setLong("BOUZELOUF_COOLDOWN", 0);
            }

            if (random.nextFloat() * 100 <= 0.025f) {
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
