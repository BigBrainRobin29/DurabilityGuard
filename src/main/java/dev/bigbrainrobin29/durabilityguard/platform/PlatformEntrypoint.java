package dev.bigbrainrobin29.durabilityguard.platform;

import dev.bigbrainrobin29.durabilityguard.DurabilityGuard;

//? if fabric {
import dev.bigbrainrobin29.durabilityguard.DurabilityGuardConfig;
import net.fabricmc.api.ClientModInitializer;
//? if < 26.1
//import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//? if >= 26.1
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;


public class PlatformEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping keyBinding = KeyMappingHelper.registerKeyMapping(
                DurabilityGuard.getKeyMapping()
        );

        DurabilityGuardConfig.HANDLER.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(/*? < 26.1 {*//*ClientCommandManager*//*?} else {*/ClientCommands/*?}*/.literal("durabilityguard")
                .executes((commandContext -> DurabilityGuard.openConfig(Minecraft.getInstance())))));


        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (keyBinding.consumeClick()) {
                DurabilityGuard.toggle(client);
            }
        });

        DurabilityGuard.initialize();
    }
}
//?} else {
/*import dev.bigbrainrobin29.durabilityguard.DurabilityGuardConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
//? >= 1.21.9
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.util.Lazy;

@Mod(value = DurabilityGuard.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = DurabilityGuard.MOD_ID, value = Dist.CLIENT)
public class PlatformEntrypoint {
    public static final Lazy<KeyMapping> TOGGLE_KEYBINDING = Lazy.of(DurabilityGuard::getKeyMapping);
    //? if >= 1.21.9
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.tryBuild(DurabilityGuard.MOD_ID, DurabilityGuard.MOD_ID));

    public PlatformEntrypoint(ModContainer container) {
        DurabilityGuard.initialize();
        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, screen) -> DurabilityGuardConfig.getScreen(screen));
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        //? if >= 1.21.9
        event.registerCategory(CATEGORY);
        event.register(TOGGLE_KEYBINDING.get());
    }

    @SubscribeEvent
    public static void onRegisterClientCommandManager(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("durabilityguard")
                .executes(context -> DurabilityGuard.openConfig(Minecraft.getInstance())));
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        while (TOGGLE_KEYBINDING.get().consumeClick()) {
            DurabilityGuard.toggle(Minecraft.getInstance());
        }
    }

}
*///?}