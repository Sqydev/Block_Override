package net.sqyd.block_override;

import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(Block_Override.MODID)
public class Block_Override {
    public static final String MODID = "block_override";

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);

    public Block_Override(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(Block_Override::onAddReloadListeners);

        Config.load();
    }

    private static void onAddReloadListeners(AddReloadListenerEvent event) {
        ResourceManagerReloadListener reloadListener = (ResourceManager resourceManager) -> Config.load();
        event.addListener(reloadListener);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Hey!");
    }
}