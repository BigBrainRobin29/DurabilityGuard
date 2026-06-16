package dev.bigbrainrobin29.durabilityguard;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
//? if >= 1.21.9
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ToggleKeyMapping;
import net.minecraft.network.chat.Component;
//? if >= 1.21.9
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class DurabilityGuard {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String MOD_ID = "durability_guard";

    public static void initialize() {
        LOGGER.info("Initializing Durability Guard...");
        DurabilityGuardConfig.HANDLER.load();
    }

    public static void toggle(Minecraft client) {
        DurabilityGuardConfig.active = !DurabilityGuardConfig.active;
        //? if < 26.1
        //client.player.displayClientMessage(Component.nullToEmpty("Durability Guard is now " + (DurabilityGuardConfig.active ? "enabled" : "disabled")), true);
        //? if >= 26.1
        client.player.sendOverlayMessage(Component.nullToEmpty("Durability Guard is now " + (DurabilityGuardConfig.active ? "enabled" : "disabled")));
    }

    public static int openConfig(Minecraft client) {
        client./*? if < 1.21.2 {*//*tell*//*?} else {*/ schedule /*?}*/ (() -> client./*? >= 26.2 {*/gui./*?}*/setScreen(DurabilityGuardConfig.getScreen(null)));
        return 0;
    }

    public static ToggleKeyMapping getKeyMapping() {
        //? if < 1.21.9
        //return new ToggleKeyMapping("key." + MOD_ID + ".toggle", InputConstants.UNKNOWN.getValue(), "Durability Guard", () -> DurabilityGuardConfig.active);
        //? if >= 1.21.9
        return new ToggleKeyMapping("key." + MOD_ID + ".toggle", InputConstants.UNKNOWN.getValue(), new KeyMapping.Category(Identifier.tryBuild(MOD_ID, MOD_ID)), () -> DurabilityGuardConfig.active, false);
    }
}
