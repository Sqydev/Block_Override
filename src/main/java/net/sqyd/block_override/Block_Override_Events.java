package net.sqyd.block_override;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Block_Override.MODID)
public class Block_Override_Events {
    @SubscribeEvent
    static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        Config.Override override = Config.getOverride(event.getTargetBlock().getBlock());

        if(override == null || override.tools() == null) {
            return;
        }

        if(override.tools().isEmpty()) {
            event.setCanHarvest(true);
            return;
        }

        event.setCanHarvest(override.tools().contains(event.getEntity().getMainHandItem().getItem()));
    }
}
