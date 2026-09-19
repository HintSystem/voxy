package me.cortex.voxy.client.mixin.sodium;

import me.cortex.voxy.commonImpl.abyss.AbyssLightZoneManager;
import me.cortex.voxy.commonImpl.abyss.AbyssUtil;
import net.caffeinemc.mods.sodium.client.model.light.data.LightDataAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LightDataAccess.class, remap = false)
public abstract class MixinLightDataAccess {
    @Inject(method = "compute", at = @At("RETURN"), cancellable = true)
    private void voxy$abyssSkyLight(int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        int skyLight = AbyssLightZoneManager.getZoneLightLevel(x, y, z);
        if (skyLight == -1) {
            if (!AbyssUtil.isDeepSection(x)) return;
            skyLight = 0;
        }
        cir.setReturnValue((cir.getReturnValue() & ~LightDataAccess.packSL(15)) | LightDataAccess.packSL(skyLight));
    }
}
