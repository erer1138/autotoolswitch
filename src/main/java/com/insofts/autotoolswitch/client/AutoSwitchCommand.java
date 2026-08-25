package com.insofts.autotoolswitch.client;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;

/** "/autotoolswitch toggle" — a client-only command, works offline and on any server. */
public final class AutoSwitchCommand {
    private AutoSwitchCommand() {
    }

    public static void register(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("autotoolswitch")
                .then(Commands.literal("toggle").executes(ctx -> {
                    SwitchState.modEnabled = !SwitchState.modEnabled;
                    if (!SwitchState.modEnabled) {
                        SwitchState.clear();
                    }
                    ctx.getSource().sendSuccess(() -> Component.translatable(
                            SwitchState.modEnabled ? "msg.autotoolswitch.enabled" : "msg.autotoolswitch.disabled"), false);
                    return 1;
                })));
    }
}
