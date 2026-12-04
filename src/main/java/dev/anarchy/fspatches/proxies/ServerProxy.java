package dev.anarchy.fspatches.proxies;

import com.google.common.collect.Queues;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import dev.anarchy.fspatches.listeners.server.ServerEventListener;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

public class ServerProxy extends CommonProxy {

    private static final ServerEventListener server = new ServerEventListener();

    public ServerProxy() {
        FMLCommonHandler.instance().bus().register(server);
        MinecraftForge.EVENT_BUS.register(server);
    }

    public interface FSTask {
        boolean run();
    }

    public static final class FSScheduler {

        private final Queue<FSTask> scheduledTasks = Queues.newConcurrentLinkedQueue();

        public static final FSScheduler instance = new FSScheduler();

        public FSScheduler() {
            FMLCommonHandler.instance().bus().register(this);
            MinecraftForge.EVENT_BUS.register(this);
        }

        @SubscribeEvent
        public void onTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.END && !this.scheduledTasks.isEmpty()) {
                List<FSTask> toRemove = new ArrayList();
                this.scheduledTasks.forEach(toRemove::add);
                // tasks that return true will get cleared from our scheduler.
                // Something I wish I could do with Paladium's own scheduler
                toRemove.removeIf(FSTask::run);
                this.scheduledTasks.removeAll(toRemove);
            }
        }

        public FSScheduler add(FSTask... runnables) {
            if (runnables.length == 0) {
                return this;
            } else if (runnables.length == 1) {
                this.scheduledTasks.add(runnables[0]);
                return this;
            } else {
                this.scheduledTasks.addAll(Arrays.asList(runnables));
                return this;
            }
        }

    }
}
