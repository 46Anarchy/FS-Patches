package dev.anarchy.fspatches.content.items.stones;

import dev.anarchy.fspatches.content.items.AbstractCustomLegendaryStone;
import dev.anarchy.fspatches.patches.utils.BukkitUtils;
import dev.anarchy.fspatches.registering.FSRecipe;
import dev.anarchy.fspatches.registering.annotation.RegisterItem;
import dev.anarchy.fspatches.registering.annotation.RequiresMod;
import fr.paladium.palamod.api.ItemsRegister;
import fr.paladium.palamod.modules.luckyblock.utils.EventUtils;
import fr.paladium.palamod.util.DurationConverter;
import glm.vec._3.d.Vec3d;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Random;

@RequiresMod("palamod")
@RegisterItem("legendary_stone_spawn_stone")
public class SpawnLegendaryStone extends AbstractCustomLegendaryStone {
    public SpawnLegendaryStone() {
        super("SPAWN", Effect.TELEPORTATION);
    }

    @Override
    protected long getCooldown() {
        return 1000 * 60 * 20; // 10 minutes
    }

    @Override
    protected ItemStack onLGPop(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        Random r = world.rand;

        double posX = r.nextInt(1000) - 500;
        double posZ = r.nextInt(1000) - 500;
        double posY = getIntTopBlock(world, (int) posX, (int) posZ);

        Player player = Bukkit.getPlayer(entityPlayer.getUniqueID());
        double cooldown = entityPlayer.getEntityData().getDouble("UNIVERSAL_TP_COOLDOWN");
        if (!player.isOp() && System.currentTimeMillis() < cooldown + (1000 * 60 * 20)) {
            entityPlayer.addChatComponentMessage(new ChatComponentText("Tu dois attendre encore " + DurationConverter.fromMillisToString((long) ((cooldown + (1000 * 60 * 20)) - System.currentTimeMillis())) + " avant de pouvoir utiliser une stone de lit / spawn"));
            itemStack.getTagCompound().setBoolean("BYPASS_COOLDOWN", true);
            return itemStack;
        }

        try {
            boolean canInteract = false;

            for (int tryCount = 0; tryCount < 10; ++tryCount) {
                if (EventUtils.canInteract(entityPlayer, (int) posX, (int) posY, (int) posZ)) {
                    canInteract = true;
                    entityPlayer.getEntityData().setDouble("UNIVERSAL_TP_COOLDOWN", System.currentTimeMillis());
                    break;
                }

                posX = r.nextInt(500) + -250;
                posZ = r.nextInt(500) + -250;
                posY = getIntTopBlock(world, (int) posX, (int) posZ);
            }

            if (!canInteract) {
                // Bounded to 10 attempts. The old loop re-rolled forever and
                // spammed this message once per iteration (plus forced chunk loads).
                entityPlayer.addChatComponentMessage(new ChatComponentText("§8[§6Paladium§8] §7Une chose étrange est arrivée, la téléportation n'a pas fonctionné !"));
                return itemStack;
            }
        } catch (Exception ignored) {
            // Legacy behaviour: on API errors, fall through and teleport anyway.
        }

        BukkitUtils.teleportPlayer(entityPlayer, new Vec3d(posX, posY, posZ));

        entityPlayer.addChatComponentMessage(new ChatComponentText("[FSPATCHES] : LG de Spawn !"));
        return itemStack;
    }

    @Override public FSRecipe getRecipe() {
        return new FSRecipe().setRecipe(new ItemStack[][]{
                {new ItemStack(ItemsRegister.PALADIUM_INGOT), new ItemStack(ItemsRegister.PALADIUM_CORE), new ItemStack(ItemsRegister.PALADIUM_INGOT)},
                {new ItemStack(Items.gold_ingot), new ItemStack(Items.ender_eye), new ItemStack(Items.gold_ingot)},
                {new ItemStack(ItemsRegister.PALADIUM_INGOT), new ItemStack(Items.diamond), new ItemStack(ItemsRegister.PALADIUM_INGOT)}
        });
    }
}
