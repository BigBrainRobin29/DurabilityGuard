package dev.bigbrainrobin29.durabilityguard.mixin;

import dev.bigbrainrobin29.durabilityguard.DurabilityGuardConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.toasts.SystemToast;
//? if >= 1.21.2 <= 26.1.2
//import net.minecraft.client.gui.components.toasts.ToastManager;
//? if < 1.21.2
//import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.regex.Pattern;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow @Nullable public LocalPlayer player;
    @Unique
    //? >= 1.21 {
    SystemToast.SystemToastId durabilityGuard$systemToastId = new SystemToast.SystemToastId(500);
    //?} else {
    /*SystemToast.SystemToastId durabilityGuard$systemToastId = SystemToast.SystemToastId.PERIODIC_NOTIFICATION;
    *///?}

    @Shadow @Nullable public HitResult hitResult;

    //? >= 26.2 {
    @Shadow
    @Final
    public Gui gui;
    //?} else >= 1.21.2 {
    /*@Shadow public abstract ToastManager getToastManager();
    *///?} else {
    /*@Shadow public abstract ToastComponent getToasts();
    *///?}

    @Inject(method = "startAttack", at = @At(value = "HEAD"), cancellable = true)
    void check(CallbackInfoReturnable<Boolean> cir) {
        durabilityGuard$checkDamage(() -> cir.setReturnValue(false));
    }

    @Inject(method = "continueAttack", at = @At(value = "HEAD"), cancellable = true)
    void check(boolean bl, CallbackInfo ci) {
        if (bl && this.hitResult != null && this.hitResult.getType() == HitResult.Type.BLOCK) {
            durabilityGuard$checkDamage(ci::cancel);
        }
    }

    @Inject(method = "startUseItem", at = @At(value = "HEAD"), cancellable = true)
    void check(CallbackInfo ci) {
        durabilityGuard$checkDamage(ci::cancel);
    }

    @Unique
    void durabilityGuard$checkDamage(Runnable cancel) {
        if (!player.getMainHandItem().isEmpty()) {
            boolean damageable = player.getMainHandItem().isDamageableItem();
            boolean shouldStop = damageable && !player/*? >= 1.21 {*/.hasInfiniteMaterials()/*?} else {*//*.isCreative()*//*?}*/ && DurabilityGuardConfig.active && !durabilityGuard$isIgnored() &&
                switch (DurabilityGuardConfig.limitType) {
                    case PERCENTAGE -> (float)(player.getMainHandItem().getMaxDamage() - (player.getMainHandItem().getDamageValue() + 1)) / (float)player.getMainHandItem().getMaxDamage() * 100f < DurabilityGuardConfig.minPercentage;
                    case NUMBER -> player.getMainHandItem().getMaxDamage() - (player.getMainHandItem().getDamageValue() + 1) < DurabilityGuardConfig.minDurability;
                    case BOTH -> (float)(player.getMainHandItem().getMaxDamage() - (player.getMainHandItem().getDamageValue() + 1)) / (float)player.getMainHandItem().getMaxDamage() * 100f < DurabilityGuardConfig.minPercentage || player.getMainHandItem().getMaxDamage() - (player.getMainHandItem().getDamageValue() + 1) < DurabilityGuardConfig.minDurability;
                };
            if (shouldStop) {
                SystemToast.addOrUpdate(this./*? >= 26.2 {*/gui.toastManager/*?} else if >= 1.21.2 {*//*getToastManager*//*?} else {*//*getToasts*//*?}*/(), durabilityGuard$systemToastId, Component.literal("Durability Guard"), Component.literal("Your tool has low durability!").withStyle(ChatFormatting.RED));
                cancel.run();
            }
        }
    }

    @Unique
    private boolean durabilityGuard$isIgnored() {
        boolean isIgnored = false;

        String id = BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()).toString();

        if (DurabilityGuardConfig.ignoredItems.contains(id)) {
            isIgnored = true;
        }

        for (String ignoredItem : DurabilityGuardConfig.ignoredItems) {
            Pattern pattern = Pattern.compile(ignoredItem.replace("*", ".*"), Pattern.CASE_INSENSITIVE);
            if (pattern.matcher(id).matches()) {
                isIgnored = true;
                break;
            }
        }

        return DurabilityGuardConfig.useIgnoredAsWhitelist != isIgnored || (!player.getMainHandItem().isEnchanted() && DurabilityGuardConfig.ignoreUnenchanted);
    }
}
