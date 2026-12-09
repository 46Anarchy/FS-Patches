package dev.anarchy.fspatches;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.relauncher.Side;
import dev.anarchy.fspatches.content.command.DiscordCommand;
import dev.anarchy.fspatches.content.luckyblocks.EventRegistry;
import dev.anarchy.fspatches.patches.asm.FSAsm;
import dev.anarchy.fspatches.patches.listener.ZephyrGlDrainHandler;
import dev.anarchy.fspatches.patches.misc.FSTranslater;
import dev.anarchy.fspatches.patches.utils.JobCustomizer;
import dev.anarchy.fspatches.proxies.CommonProxy;
import dev.anarchy.fspatches.registering.AnnotationScanner;
import dev.anarchy.fspatches.updater.CDNSTATUS;
import dev.anarchy.fspatches.updater.UpdaterTickHandler;
import fr.paladium.palaforgeutils.lib.command.annotated.registry.CommandRegistry;
import fr.paladium.palamod.modules.back2future.Back2Future;


@Mod(modid = Fspatches.MODID, version = Fspatches.VERSION)
public class Fspatches {

    public static final org.apache.logging.log4j.Logger LOG =
            org.apache.logging.log4j.LogManager.getLogger("fspatches");

    public static final String MODID = "fspatches";
    public static final String VERSION = "@VERSION@";
    public static Side SIDE;

    @SidedProxy(clientSide = "dev.anarchy.fspatches.proxies.ClientProxy", serverSide = "dev.anarchy.fspatches.proxies.ServerProxy")
    public static CommonProxy clientProxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOG.info("CTRLF FSPatches Version " + Fspatches.VERSION);
        Fspatches.SIDE = event.getSide();
        AnnotationScanner.scanAll();
        clientProxy.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        boolean valid = true;

        LOG.info("Currently, everything is fine");
        try {
            Class.forName("fr.paladium.palamod.PalaMod");
        } catch (ClassNotFoundException e) {
            valid = false;
            LOG.info("Whoops, modpack is not installed yet :x");
        }
        LOG.info("if no error shows, everything is fine: " + valid);

        if (valid) {
            LOG.info("if this shows up, we're allegedly good");
            EventRegistry.init();
            FSTranslater.inject();
        }
        LOG.info("idk");
        if (event.getSide() == Side.CLIENT) {
            cpw.mods.fml.common.FMLCommonHandler.instance().bus()
                    .register(new ZephyrGlDrainHandler());
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (FSAsm.status != CDNSTATUS.OK) {
            LOG.info("[Fspatches] FSPatches updating mods!");
            if (event.getSide() == Side.CLIENT && !System.getProperties().containsKey("bypass-cdn-need"))
                cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new UpdaterTickHandler());
        }

        if (event.getSide() == Side.SERVER)
            Back2Future.enableFrostWalker = false;

        if (FSAsm.status == CDNSTATUS.CDN_FAILURE) {
            LOG.info("[FSPatches] CDN unavailable :(");
        }
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        JobCustomizer.clearAllBlacklists();
        CommandRegistry.register(new DiscordCommand());
    }

}
