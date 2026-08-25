package com.insofts.autotoolswitch;

import com.insofts.autotoolswitch.client.AutoSwitchClientHandler;
import com.insofts.autotoolswitch.client.AutoSwitchCommand;
import com.insofts.autotoolswitch.client.AutoSwitchKeyBindings;
import com.insofts.autotoolswitch.config.AutoSwitchConfig;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(AutoToolSwitch.MODID)
public final class AutoToolSwitch {
    public static final String MODID = "autotoolswitch";
    private static final Logger LOGGER = LogUtils.getLogger();

    public AutoToolSwitch(FMLJavaModLoadingContext context) {
        LOGGER.info("Auto Tool Switch loaded");
        context.registerConfig(ModConfig.Type.CLIENT, AutoSwitchConfig.SPEC);
    }

    // Gated to Dist.CLIENT so this class (and anything it references) is never loaded on a dedicated server.
    @Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            PlayerInteractEvent.LeftClickBlock.BUS.addListener(AutoSwitchClientHandler::onLeftClickBlock);
            PlayerInteractEvent.RightClickBlock.BUS.addListener(AutoSwitchClientHandler::onRightClickBlock);
            PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(AutoSwitchClientHandler::onEntityInteract);
            AttackEntityEvent.BUS.addListener(AutoSwitchClientHandler::onAttackEntity);
            TickEvent.ClientTickEvent.Post.BUS.addListener(AutoSwitchClientHandler::onClientTick);
        }

        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            AutoSwitchKeyBindings.register(event);
        }

        @SubscribeEvent
        public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
            AutoSwitchCommand.register(event);
        }
    }
}
