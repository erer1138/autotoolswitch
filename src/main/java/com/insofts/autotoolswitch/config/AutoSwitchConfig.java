package com.insofts.autotoolswitch.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Client-side settings modeled on the real AutoSwitch mod's feature set
 * (see the FeatureConfig class in dexman545/Fabric-Autoswitch), ported to
 * Forge's native ForgeConfigSpec instead of that project's own config engine.
 */
public final class AutoSwitchConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue SWITCH_FOR_MINING;
    public static final ForgeConfigSpec.BooleanValue SWITCH_FOR_COMBAT;
    public static final ForgeConfigSpec.BooleanValue SWITCH_FOR_USE_ACTIONS;

    public static final ForgeConfigSpec.BooleanValue DISABLE_WHEN_CROUCHING;
    public static final ForgeConfigSpec.BooleanValue SWITCH_IN_CREATIVE;
    public static final ForgeConfigSpec.BooleanValue SWITCH_IN_MULTIPLAYER;
    public static final ForgeConfigSpec.BooleanValue DISABLE_ON_STARTUP;

    public static final ForgeConfigSpec.BooleanValue PREFER_MINIMUM_VIABLE_TOOL;
    public static final ForgeConfigSpec.BooleanValue SKIP_DEPLETED_ITEMS;
    public static final ForgeConfigSpec.BooleanValue PRESERVE_DAMAGED_TOOLS;
    public static final ForgeConfigSpec.IntValue DAMAGE_THRESHOLD_PERCENT;

    public static final ForgeConfigSpec.IntValue SWITCH_DELAY_TICKS;
    public static final ForgeConfigSpec.IntValue SWITCHBACK_DELAY_TICKS;
    public static final ForgeConfigSpec.BooleanValue SWITCHBACK_WAITS_FOR_COMBAT;
    public static final ForgeConfigSpec.IntValue PREVENT_BLOCK_SWITCH_AFTER_ATTACK_TICKS;

    public static final ForgeConfigSpec.BooleanValue WEAPON_RATING_INCLUDES_ENCHANTMENTS;
    public static final ForgeConfigSpec.BooleanValue OFFHAND_FOR_USE_ACTIONS;
    public static final ForgeConfigSpec.BooleanValue PRESERVE_OFFHAND_ITEM;

    public static final ForgeConfigSpec.BooleanValue SHOW_TOGGLE_MESSAGE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("actions");
        SWITCH_FOR_MINING = builder
                .comment("Switch to the correct tool (axe/pickaxe/shovel/hoe) when you start mining a block.")
                .define("switchForMining", true);
        SWITCH_FOR_COMBAT = builder
                .comment("Switch to your best weapon before attacking an entity.")
                .define("switchForCombat", true);
        SWITCH_FOR_USE_ACTIONS = builder
                .comment("Switch tools for right-click interactions (shearing, milking, saddling, tilling, stripping logs).")
                .define("switchForUseActions", true);
        builder.pop();

        builder.push("gating");
        DISABLE_WHEN_CROUCHING = builder
                .comment("Disable all switching while sneaking, so you can mine/attack by hand or with a held item on purpose.")
                .define("disableWhenCrouching", false);
        SWITCH_IN_CREATIVE = builder
                .comment("Whether to switch tools while in creative mode.")
                .define("switchInCreative", false);
        SWITCH_IN_MULTIPLAYER = builder
                .comment("Whether to switch tools while connected to a (non-local) multiplayer server.")
                .define("switchInMultiplayer", true);
        DISABLE_ON_STARTUP = builder
                .comment("If true, the mod starts disabled; toggle it back on with the keybind.")
                .define("disableOnStartup", false);
        builder.pop();

        builder.push("tool_selection");
        PREFER_MINIMUM_VIABLE_TOOL = builder
                .comment("Prefer the lowest-tier tool in your hotbar that can still harvest the block, to save your better tools' durability.")
                .define("preferMinimumViableTool", true);
        SKIP_DEPLETED_ITEMS = builder
                .comment("Never switch to a tool that has zero uses left.")
                .define("skipDepletedItems", true);
        PRESERVE_DAMAGED_TOOLS = builder
                .comment("Skip tools that are about to break (see damageThresholdPercent) if another candidate is available.")
                .define("preserveDamagedTools", true);
        DAMAGE_THRESHOLD_PERCENT = builder
                .comment("Remaining-durability percentage below which a tool is considered 'about to break'.")
                .defineInRange("damageThresholdPercent", 5, 0, 100);
        builder.pop();

        builder.push("timing");
        SWITCH_DELAY_TICKS = builder
                .comment("Delay (in ticks) before switching forward to the matched tool. 0 = instant.")
                .defineInRange("switchDelayTicks", 0, 0, 100);
        SWITCHBACK_DELAY_TICKS = builder
                .comment("Delay (in ticks) after an action ends before switching back to your original slot.")
                .defineInRange("switchbackDelayTicks", 1, 0, 100);
        SWITCHBACK_WAITS_FOR_COMBAT = builder
                .comment("After a combat switch, wait for your attack cooldown to fully recharge before switching back, so it doesn't interrupt your combo.")
                .define("switchbackWaitsForCombat", true);
        PREVENT_BLOCK_SWITCH_AFTER_ATTACK_TICKS = builder
                .comment("Ticks after attacking an entity during which mining-switch is suppressed.")
                .defineInRange("preventBlockSwitchAfterAttackTicks", 5, 0, 200);
        builder.pop();

        builder.push("combat");
        WEAPON_RATING_INCLUDES_ENCHANTMENTS = builder
                .comment("When picking the best weapon, factor in the Sharpness enchantment level.")
                .define("weaponRatingIncludesEnchantments", true);
        builder.pop();

        builder.push("offhand");
        OFFHAND_FOR_USE_ACTIONS = builder
                .comment("Put the matched use-action tool (shears/bucket/saddle) in the offhand instead of the main hand.")
                .define("offhandForUseActions", false);
        PRESERVE_OFFHAND_ITEM = builder
                .comment("Never touch the offhand slot at all (overrides offhandForUseActions).")
                .define("preserveOffhandItem", false);
        builder.pop();

        builder.push("feedback");
        SHOW_TOGGLE_MESSAGE = builder
                .comment("Show an action-bar message when the mod is toggled on/off with the keybind.")
                .define("showToggleMessage", true);
        builder.pop();

        SPEC = builder.build();
    }

    private AutoSwitchConfig() {
    }
}
