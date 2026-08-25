package com.insofts.autotoolswitch.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.util.Lazy;

public final class AutoSwitchKeyBindings {
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.parse("autotoolswitch:autotoolswitch"));

    public static final Lazy<KeyMapping> TOGGLE = Lazy.of(() -> new KeyMapping(
            "key.autotoolswitch.toggle",
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY));

    private AutoSwitchKeyBindings() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE.get());
    }
}
