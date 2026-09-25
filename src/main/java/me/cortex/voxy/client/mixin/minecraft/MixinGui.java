package me.cortex.voxy.client.mixin.minecraft;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import me.cortex.voxy.client.VoxyMiaSetupScreen;

import java.util.List;
import java.util.function.Function;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Gui.class)
public class MixinGui {
    @Inject(method = "addInitialScreens", at = @At("TAIL"))
    public void voxy_mia$addSetupScreen(List<Function<Runnable, Screen>> screens, CallbackInfoReturnable<Boolean> cir) {
        if (!VoxyMiaSetupScreen.shouldShow()) return;

        screens.add(VoxyMiaSetupScreen::new);
    }
}
