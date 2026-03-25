package dev.bigbrainrobin29.durabilityguard;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ToggleKeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DurabilityGuard implements ClientModInitializer {
	public static final String MOD_ID = "durability-guard";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.info("Initializing Durability Guard...");

		KeyMapping keyBinding = KeyBindingHelper.registerKeyBinding(
                //? if < 1.21.9
				/*new ToggleKeyMapping("key.durability-guard.toggle", InputConstants.UNKNOWN.getValue(), "Durability Guard", () -> DurabilityGuardConfig.active)*/
                //? if >= 1.21.9
                new ToggleKeyMapping("key.durability-guard.toggle", InputConstants.UNKNOWN.getValue(), new KeyMapping.Category(ResourceLocation.tryBuild(MOD_ID, MOD_ID)), () -> DurabilityGuardConfig.active, false)
		);

		DurabilityGuardConfig.HANDLER.load();

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommandManager.literal("durabilityguard").executes((context -> {
				Minecraft client = Minecraft.getInstance();
				client./*? if < 1.21.2 {*//*tell*//*?} else {*/ schedule /*?}*/ (() -> client.setScreen(DurabilityGuardConfig.getScreen(null)));
                return 0;
            })));
		});


		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBinding.consumeClick()) {
				DurabilityGuardConfig.active = !DurabilityGuardConfig.active;
				client.player.displayClientMessage(Component.nullToEmpty("Durability Guard is now " + (DurabilityGuardConfig.active ? "enabled" : "disabled")), true);
			}
		});
	}
}