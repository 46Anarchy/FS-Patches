package dev.anarchy.fspatches.proxies;

import lombok.SneakyThrows;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class ClientProxy extends CommonProxy {

    public static boolean firstLaunch() {
        return new File(".fs_game_was_started_before").exists();
    }

    @SneakyThrows
    public static void applyResourcePack() {
        File faithful = new File("resourcepacks/faithfull_paladium_officiel.zip");
        System.out.println("FirstLaunch: " + firstLaunch() + "(true if the game has been started before)");
        System.out.println("Does faithful exists ? " + faithful.exists());
        if (!firstLaunch() && faithful.exists() && !((List<String>) Minecraft.getMinecraft().gameSettings.resourcePacks).contains("faithfull_paladium_officiel.zip")) {
            Minecraft.getMinecraft().gameSettings.resourcePacks.add("faithfull_paladium_officiel.zip");
            Minecraft.getMinecraft().gameSettings.saveOptions();
            Minecraft.getMinecraft().refreshResources();
            FileWriter writer = new FileWriter(".fs_game_was_started_before");
            writer.write("Merci de ne pas supprimer ce fichier, ou le jeu va considerer que c'est la premiere fois que vous lancez le jeu !");
            writer.flush();
            writer.close();
        }
    }

    @Override public void init() {
        super.init();
        MinecraftForge.EVENT_BUS.register(this);
    }
}
