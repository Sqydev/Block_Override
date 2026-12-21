package net.sqyd.block_override;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Block_Override.MODID)
public class Block_Override_Events {
    @SubscribeEvent
    static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        Config.Override override = Config.getOverride(event.getTargetBlock().getBlock());
        if(override == null || override.tool() == null) { return; }
        event.setCanHarvest(event.getEntity().getMainHandItem().getItem() == override.tool());
    }
}
