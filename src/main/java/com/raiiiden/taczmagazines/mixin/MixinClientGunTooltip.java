package com.raiiiden.taczmagazines.mixin;

import com.tacz.guns.util.AttachmentDataUtils;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = com.tacz.guns.client.gui.overlay.GunHudOverlay.class, remap = false)
public abstract class MixinClientGunTooltip {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRender(CallbackInfo ci) {
        // Logic here if needed
    }

    // This method is part of the logic for tooltips.
    // It's being used in MixinClientGunTooltip to calculate the ammo count.
    private static boolean isAnimating(int seconds) {
        return (GunTime.nowMillis() / (seconds * 1000L)) % 2 == 0;
    }
}