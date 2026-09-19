package me.cortex.voxy.client.mixin.minecraft;

import me.cortex.voxy.commonImpl.abyss.AbyssLightZoneManager;
import me.cortex.voxy.commonImpl.abyss.AbyssUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.SkyLightSectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Vanilla sky light is also overridden, otherwise entities in the deep sections are lit differently from the terrain
@Mixin(SkyLightSectionStorage.class)
public abstract class MixinSkyLightSectionStorage {
    @Inject(method = "getLightValue(J)I", at = @At("HEAD"), cancellable = true)
    private void voxy$abyssSkyLight(long packedPos, CallbackInfoReturnable<Integer> cir) {
        int x = BlockPos.getX(packedPos);
        int zoneLight = AbyssLightZoneManager.getZoneLightLevel(x, BlockPos.getY(packedPos), BlockPos.getZ(packedPos));
        if (zoneLight != -1) {
            cir.setReturnValue(zoneLight);
        } else if (AbyssUtil.isDeepSection(x)) {
            cir.setReturnValue(1);
        }
    }
}
