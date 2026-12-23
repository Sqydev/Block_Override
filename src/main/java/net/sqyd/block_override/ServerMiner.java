package net.sqyd.block_override;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Block_Override.MODID)
public class ServerMiner {
    private static final int CRACK_ID = Integer.MAX_VALUE;
    private static final Map<UUID, Session> sessions = new HashMap<>();

    private record Session(BlockPos pos, BlockState state, float progress, int stage) {}

    private static boolean isSimulated(BlockState state) {
        Config.Override override = Config.getOverride(state.getBlock());
        return override != null && override.breaktime() != null && ((VanillaHardness) state).vanillaDestroySpeed() == -1.0F;
    }

    private static boolean canReach(ServerPlayer player, BlockPos pos) {
        double reach = player.blockInteractionRange() + 1.0;
        return new AABB(pos).distanceToSqr(player.getEyePosition()) < reach * reach;
    }

    private static void clear(ServerPlayer player, Session session) {
        sessions.remove(player.getUUID());
        player.connection.send(new ClientboundBlockDestructionPacket(CRACK_ID, session.pos(), -1));
    }

    @SubscribeEvent
    static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player)) { return; }

        BlockPos pos = event.getPos();
        BlockState state = player.level().getBlockState(pos);
        Session session = sessions.get(player.getUUID());

        if(event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            if(!isSimulated(state)) { return; }
            if(player.getAbilities().instabuild || player.blockActionRestricted(player.level(), pos, player.gameMode.getGameModeForPlayer()) || !canReach(player, pos) || !player.level().mayInteract(player, pos)) { return; }

            event.setCanceled(true);
            if(session != null) { clear(player, session); }
            state.attack(player.level(), pos, player);
            float progress = state.getDestroyProgress(player, player.level(), pos);
            player.connection.send(new ClientboundBlockDestructionPacket(CRACK_ID, pos, 0));

            if(progress >= 1.0F) {
                player.connection.send(new ClientboundBlockDestructionPacket(CRACK_ID, pos, -1));
                player.gameMode.destroyBlock(pos);
            }
            else {
                sessions.put(player.getUUID(), new Session(pos.immutable(), state, 0.0F, 0));
            }
            return;
        }

        if(session == null || !session.pos().equals(pos) || !isSimulated(session.state())) { return; }

        event.setCanceled(true);
        if(event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.STOP && session.progress() >= 0.7F) {
            clear(player, session);
            player.gameMode.destroyBlock(pos);
        }
        else {
            clear(player, session);
        }
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player)) { return; }

        Session session = sessions.get(player.getUUID());
        if(session == null) { return; }

        BlockPos pos = session.pos();
        if(!player.isAlive() || player.isSpectator() || !canReach(player, pos) || player.blockActionRestricted(player.level(), pos, player.gameMode.getGameModeForPlayer()) || !player.level().getBlockState(pos).equals(session.state()) || !isSimulated(session.state())) {
            clear(player, session);
            return;
        }

        float progress = session.progress() + session.state().getDestroyProgress(player, player.level(), pos);
        int stage = Math.min(9, (int)(progress * 10.0F));
        if(stage != session.stage()) {
            player.connection.send(new ClientboundBlockDestructionPacket(CRACK_ID, pos, stage));
        }

        if(progress >= 1.0F) {
            clear(player, session);
            player.gameMode.destroyBlock(pos);
        }
        else {
            sessions.put(player.getUUID(), new Session(pos, session.state(), progress, stage));
        }
    }

    @SubscribeEvent
    static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        sessions.remove(event.getEntity().getUUID());
    }
}
