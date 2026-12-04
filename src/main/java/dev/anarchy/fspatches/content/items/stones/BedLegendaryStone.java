package dev.anarchy.fspatches.content.items.stones;

import dev.anarchy.fspatches.content.items.AbstractCustomLegendaryStone;
import dev.anarchy.fspatches.patches.utils.BukkitUtils;
import dev.anarchy.fspatches.registering.FSRecipe;
import dev.anarchy.fspatches.registering.annotation.RegisterItem;
import fr.paladium.palamod.api.ItemsRegister;
import fr.paladium.palamod.util.DurationConverter;
import glm.vec._3.d.Vec3d;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@RegisterItem("legendary_stone_bed_stone")
public class BedLegendaryStone extends AbstractCustomLegendaryStone {
    public BedLegendaryStone() {
        super("BED", Effect.POWER);
    }

    @Override protected long getCooldown() {
        return 1000 * 60 * 20; // 20 minutes
    }

    @Override protected ItemStack onLGPop(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        ChunkCoordinates pos = entityPlayer.getBedLocation(world.provider.dimensionId);

        if (entityPlayer.getBedLocation(world.provider.dimensionId) == null || world.getSpawnPoint().equals(pos) || world.getBlock(pos.posX, pos.posY, pos.posZ) != Blocks.bed) {
            entityPlayer.addChatComponentMessage(new ChatComponentText("Tu n'a pas de lit !"));
            itemStack.getTagCompound().setBoolean("BYPASS_COOLDOWN", true);
            return itemStack;
        }

        Player player = Bukkit.getPlayer(entityPlayer.getUniqueID());
        double cooldown = entityPlayer.getEntityData().getDouble("UNIVERSAL_TP_COOLDOWN");
        if (!player.isOp() && System.currentTimeMillis() < cooldown + (1000 * 60 * 20)) {
            entityPlayer.addChatComponentMessage(new ChatComponentText("Tu dois attendre encore " + DurationConverter.fromMillisToString((long) ((cooldown + (1000 * 60 * 20)) - System.currentTimeMillis())) + " avant de pouvoir utiliser une stone de lit / spawn"));
            itemStack.getTagCompound().setBoolean("BYPASS_COOLDOWN", true);
            return itemStack;
        }
        pos.posY = getIntTopBlock(world, pos.posX, pos.posZ);

        BukkitUtils.teleportPlayer(entityPlayer, new Vec3d(pos.posX + 0.5d, pos.posY + 0.8d, pos.posZ + 0.5d));
        entityPlayer.addChatComponentMessage(new ChatComponentText("[FSPATCHES] : LG de Lit !"));
        entityPlayer.getEntityData().setDouble("UNIVERSAL_TP_COOLDOWN", System.currentTimeMillis());

        return itemStack;
    }

    @Override public FSRecipe getRecipe() {
        return new FSRecipe().setRecipe(new ItemStack[][]{
                {new ItemStack(ItemsRegister.PALADIUM_INGOT), new ItemStack(ItemsRegister.PALADIUM_CORE), new ItemStack(ItemsRegister.PALADIUM_INGOT)},
                {new ItemStack(Items.gold_ingot), new ItemStack(Items.bed), new ItemStack(Items.gold_ingot)},
                {new ItemStack(ItemsRegister.PALADIUM_INGOT), new ItemStack(Items.diamond), new ItemStack(ItemsRegister.PALADIUM_INGOT)}
        });
    }
}
