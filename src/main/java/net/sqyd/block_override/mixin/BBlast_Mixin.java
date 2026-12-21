package net.sqyd.block_override.mixin;

import net.minecraft.world.level.block.Block;
import net.sqyd.block_override.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class BBlast_Mixin {
    @Inject(method = "getExplosionResistance()F", at = @At("HEAD"), cancellable = true)
    private void overrideBlast(CallbackInfoReturnable<Float> cir) {
        Config.Override override = Config.getOverride((Block) (Object) this);
        if(override != null && override.blast() != null) { cir.setReturnValue(override.blast()); }
    }
}
