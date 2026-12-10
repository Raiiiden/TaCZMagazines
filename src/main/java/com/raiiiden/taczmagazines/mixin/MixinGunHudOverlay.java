package com.raiiiden.taczmagazines.mixin;

import com.raiiiden.taczmagazines.client.MagazineAmmoHudOverlay;
import com.raiiiden.taczmagazines.magazine.SplitReloadGuns;
import com.raiiiden.taczmagazines.item.MagazineItem;
import com.raiiiden.taczmagazines.magazine.MagazineFamilySystem;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import net.minecraft.client.player.LocalPlayer;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.FeedType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(value = GunHudOverlay.class, remap = false)
public class MixinGunHudOverlay {

    @Shadow
    private static int cacheInventoryAmmoCount;

    @Redirect(
        method = "handleCacheCount",
        at = @At(
            value = "INVOKE",
            target = "Lcom/tacz/guns/client/gameplay/ClientAmmoCount;getCached(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/IGun;)I"
        )
    )
    private static int redirectCacheCount(LocalPlayer player, ItemStack stack, IGun iGun) {
        if (iGun.useInventoryAmmo(stack)) {
            return ClientAmmoCount.getCached(player, stack, iGun);
        }

        int total = 0;
        boolean splitReload = SplitReloadGuns.isSplitReload(iGun.getGunId(stack));
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (slot.getItem() instanceof MagazineItem) {
                IAmmoBox iAmmoBox = (IAmmoBox) slot.getItem();
                if (!iAmmoBox.isAmmoBoxOfGun(stack, slot)) continue;
                int ammoPerMag = iAmmoBox.getAmmoCount(slot);
                if (ammoPerMag > 0) total += ammoPerMag * slot.getCount();
            } else if (splitReload && slot.getItem() instanceof IAmmo ammo
                    && ammo.isAmmoOfGun(stack, slot)) {
                total += slot.getCount();
            }
        }
        cacheInventoryAmmoCount = total;
        return total;
    }

    // When override_ammo_hud is on, blank the current-ammo "30" text (ordinal 0).
    // Passing "" to drawString renders nothing; the loaded-mag silhouette replaces it.
    @ModifyArg(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I",
            ordinal = 0
        ),
        index = 1,
        remap = false
    )
    private String taczMag$blankCurrentAmmoText(String text) {
        return isMagHudActive() ? "" : text;
    }

    // When override_ammo_hud is on, blank the reserve-ammo "/90" text (ordinal 1).
    // The reserve-mag silhouettes replace it visually.
    @ModifyArg(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I",
            ordinal = 1
        ),
        index = 1,
        remap = false
    )
    private String taczMag$blankReserveAmmoText(String text) {
        return isMagHudActive() ? "" : text;
    }

    private static boolean isMagHudActive() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        return MagazineAmmoHudOverlay.overridesHudFor(mc.player.getMainHandItem());
    }
}