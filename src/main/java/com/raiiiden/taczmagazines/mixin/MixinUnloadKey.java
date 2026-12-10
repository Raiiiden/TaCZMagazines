package com.raiiiden.taczmagazines.mixin;

import com.raiiiden.taczmagazines.capability.GunMagazineProvider;
import com.raiiiden.taczmagazines.capability.GunMagazineCapability;
import com.raiiiden.taczmagazines.item.MagazineItem;
import com.raiiiden.taczmagazines.magazine.MagazineFamilySystem;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.raiiiden.taczmagazines.network.PacketHandler;
import com.raiiiden.taczmagazines.network.UnloadGunMagPacket;
import com.tacz.guns.client.input.UnloadKey;
import com.tacz.guns.util.InputExtraCheck;

@Mixin(value = UnloadKey.class, remap = false)
public abstract class MixinUnloadKey {
    @Inject(method = "onUnloadPress", at = @At("HEAD"), cancellable = true)
    private static void interceptUnloadPress(CallbackInfo ci) {
        if (!InputExtraCheck.isInGame()) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive() || player.isSpectator()) return;

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof IGun iGun)) return;

        ResourceLocation gunId = iGun.getGunId(stack);
        if (MagazineFamilySystem.getFamilyForGun(gunId) != null) {
            // It's a magazine gun
            if (stack.getCapability(GunMagazineProvider.GUN_MAGAZINE).map(GunMagazineCapability::hasMagazine).orElse(false)) {
                PacketHandler.CHANNEL.sendToServer(new UnloadGunMagPacket());
                ci.cancel();
            }
        }
    }
}