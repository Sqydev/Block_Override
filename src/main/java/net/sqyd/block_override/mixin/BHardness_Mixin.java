package net.sqyd.block_override.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.sqyd.block_override.Config;
import net.sqyd.block_override.VanillaHardness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BHardness_Mixin implements VanillaHardness {
    @Shadow
    private float destroySpeed;

    @Override
    public float vanillaDestroySpeed() {
        return this.destroySpeed;
    }

    @Inject(method = "getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F", at = @At("HEAD"), cancellable = true)
    private void overrideHardness(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        BlockBehaviour.BlockStateBase self = (BlockBehaviour.BlockStateBase) (Object) this;
        Config.Override override = Config.getOverride(self.getBlock());
        if(override != null && override.breaktime() != null) { cir.setReturnValue(override.breaktime()); }
    }
}
