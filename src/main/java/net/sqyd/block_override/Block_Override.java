package net.sqyd.block_override;

//? if <1.21.4 {
    import net.neoforged.neoforge.event.AddReloadListenerEvent;
    import net.minecraft.resources.ResourceLocation;
//?} elif <1.21.11 {
    /*import net.neoforged.neoforge.event.AddServerReloadListenersEvent;*/
    /*import net.minecraft.resources.ResourceLocation;*/
//?} else {
    /*import net.neoforged.neoforge.event.AddServerReloadListenersEvent;*/
    /*import net.minecraft.resources.Identifier;*/
//?}

import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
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

    //? if <1.21.4 {
    private static void onAddReloadListeners(AddReloadListenerEvent event) {
        ResourceManagerReloadListener reloadListener = resourceManager -> Config.load();
        event.addListener(reloadListener);
    }
    //?} elif <1.21.11 {
    /*
        private static void onAddReloadListeners(AddServerReloadListenersEvent event) {
            ResourceManagerReloadListener reloadListener = resourceManager -> Config.load();
            event.addListener(ResourceLocation.fromNamespaceAndPath(MODID, "config"), reloadListener);
        }
    */
    //?} else {
    /*
        private static void onAddReloadListeners(AddServerReloadListenersEvent event) {
            ResourceManagerReloadListener reloadListener = resourceManager -> Config.load();
            event.addListener(Identifier.fromNamespaceAndPath(MODID, "config"), reloadListener);
        }
    */
    //?}

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Hey!");
    }
}
