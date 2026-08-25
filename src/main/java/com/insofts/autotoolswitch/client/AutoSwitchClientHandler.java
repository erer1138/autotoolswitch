package com.insofts.autotoolswitch.client;

import com.insofts.autotoolswitch.config.AutoSwitchConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.function.Predicate;

/**
 * Ties together mining/combat/use-action tool switching, replicating the practical
 * behaviour of the "AutoSwitch" Fabric mod (dexman545/Fabric-Autoswitch) on top of
 * Forge's own event bus, with a Forge-native config instead of that project's config engine.
 */
public final class AutoSwitchClientHandler {
    private static final int HOTBAR_SIZE = 9;

    private AutoSwitchClientHandler() {
    }

    // ---------------------------------------------------------------- mining

    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            return;
        }

        switch (event.getAction()) {
            case START -> tryMiningSwitch(player, event.getPos());
            case STOP, ABORT -> {
                if (SwitchState.swapped && SwitchState.source == SwitchState.Source.MINING) {
                    requestSwitchback();
                }
            }
            case CLIENT_HOLD -> {
                // Already switched on START.
            }
        }
    }

    private static void tryMiningSwitch(Player player, BlockPos pos) {
        if (SwitchState.swapped || !allowed(player) || !AutoSwitchConfig.SWITCH_FOR_MINING.get()) {
            return;
        }
        if (SwitchState.tickCounter - SwitchState.lastEntityAttackTick
                < AutoSwitchConfig.PREVENT_BLOCK_SWITCH_AFTER_ATTACK_TICKS.get()) {
            return;
        }

        BlockState state = player.level().getBlockState(pos);
        TagKey<Item> toolTag = ToolRules.matchingToolTag(state);
        if (toolTag == null) {
            return;
        }

        Inventory inventory = player.getInventory();
        if (inventory.getItem(inventory.selected).is(toolTag)) {
            return;
        }

        int best = -1;
        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            if (slot == inventory.selected) {
                continue;
            }
            ItemStack candidate = inventory.getItem(slot);
            if (candidate.isEmpty() || !candidate.is(toolTag) || !viableTool(candidate)) {
                continue;
            }
            if (state.requiresCorrectToolForDrops() && !ToolRules.canHarvest(player, state, slot)) {
                continue;
            }
            if (best < 0 || betterMiningCandidate(candidate, inventory.getItem(best))) {
                best = slot;
            }
        }

        if (best >= 0) {
            performSwitch(player, best, SwitchState.Source.MINING);
        }
    }

    private static boolean betterMiningCandidate(ItemStack candidate, ItemStack current) {
        boolean preferMinimum = AutoSwitchConfig.PREFER_MINIMUM_VIABLE_TOOL.get();
        int candidateTier = ToolRules.materialTier(candidate);
        int currentTier = ToolRules.materialTier(current);
        return preferMinimum ? candidateTier < currentTier : candidateTier > currentTier;
    }

    // ---------------------------------------------------------------- combat

    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            return;
        }

        SwitchState.lastEntityAttackTick = SwitchState.tickCounter;

        if (SwitchState.swapped || !allowed(player) || !AutoSwitchConfig.SWITCH_FOR_COMBAT.get()) {
            return;
        }

        Inventory inventory = player.getInventory();
        boolean includeEnchants = AutoSwitchConfig.WEAPON_RATING_INCLUDES_ENCHANTMENTS.get();
        double currentRating = WeaponRules.rate(player, inventory.selected, includeEnchants);

        int best = -1;
        double bestRating = currentRating;
        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            if (slot == inventory.selected) {
                continue;
            }
            ItemStack candidate = inventory.getItem(slot);
            if (candidate.isEmpty() || !WeaponRules.isWeapon(candidate) || !viableTool(candidate)) {
                continue;
            }
            double rating = WeaponRules.rate(player, slot, includeEnchants);
            if (rating > bestRating) {
                best = slot;
                bestRating = rating;
            }
        }

        if (best >= 0) {
            performSwitch(player, best, SwitchState.Source.COMBAT);
            SwitchState.switchbackCountdown = AutoSwitchConfig.SWITCHBACK_DELAY_TICKS.get();
        }
    }

    // ------------------------------------------------------------ use actions

    public static void onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() || SwitchState.swapped || !allowed(player)
                || !AutoSwitchConfig.SWITCH_FOR_USE_ACTIONS.get()) {
            return;
        }

        Predicate<ItemStack> matcher = UseActionRules.matchingToolForEntity(event.getTarget());
        applyUseActionSwitch(player, matcher);
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() || SwitchState.swapped || !allowed(player)
                || !AutoSwitchConfig.SWITCH_FOR_USE_ACTIONS.get()) {
            return;
        }

        BlockState state = player.level().getBlockState(event.getPos());
        Predicate<ItemStack> matcher = UseActionRules.matchingToolForBlock(state);
        applyUseActionSwitch(player, matcher);
    }

    private static void applyUseActionSwitch(Player player, Predicate<ItemStack> matcher) {
        if (matcher == null) {
            return;
        }

        Inventory inventory = player.getInventory();
        if (matcher.test(inventory.getItem(inventory.selected))) {
            return;
        }

        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            if (slot == inventory.selected) {
                continue;
            }
            ItemStack candidate = inventory.getItem(slot);
            if (candidate.isEmpty() || !matcher.test(candidate) || !viableTool(candidate)) {
                continue;
            }

            performSwitch(player, slot, SwitchState.Source.USE_ACTION);
            SwitchState.switchbackCountdown = AutoSwitchConfig.SWITCHBACK_DELAY_TICKS.get();
            return;
        }
    }

    // --------------------------------------------------------------- shared

    private static boolean viableTool(ItemStack stack) {
        if (AutoSwitchConfig.SKIP_DEPLETED_ITEMS.get() && ToolRules.isDepleted(stack)) {
            return false;
        }
        return !AutoSwitchConfig.PRESERVE_DAMAGED_TOOLS.get()
                || !ToolRules.isNearlyBroken(stack, AutoSwitchConfig.DAMAGE_THRESHOLD_PERCENT.get());
    }

    private static boolean allowed(Player player) {
        if (!SwitchState.modEnabled) {
            return false;
        }
        if (player.isShiftKeyDown() && AutoSwitchConfig.DISABLE_WHEN_CROUCHING.get()) {
            return false;
        }
        if (player.isCreative() && !AutoSwitchConfig.SWITCH_IN_CREATIVE.get()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isLocalServer() && !AutoSwitchConfig.SWITCH_IN_MULTIPLAYER.get()) {
            return false;
        }
        return true;
    }

    private static void performSwitch(Player player, int slot, SwitchState.Source source) {
        Inventory inventory = player.getInventory();
        int previous = inventory.selected;

        if (source == SwitchState.Source.USE_ACTION
                && AutoSwitchConfig.OFFHAND_FOR_USE_ACTIONS.get()
                && !AutoSwitchConfig.PRESERVE_OFFHAND_ITEM.get()) {
            swapToOffhand(player, slot);
            SwitchState.beginSwap(previous, previous, source);
            return;
        }

        SwitchState.beginSwap(previous, slot, source);
        setCarriedSlot(slot);
    }

    /** Client-tick heartbeat: advances timers and performs any pending switch-back. */
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        SwitchState.tickCounter++;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        while (AutoSwitchKeyBindings.TOGGLE.get().consumeClick()) {
            SwitchState.modEnabled = !SwitchState.modEnabled;
            if (!SwitchState.modEnabled) {
                SwitchState.clear();
            }
            if (player != null && AutoSwitchConfig.SHOW_TOGGLE_MESSAGE.get()) {
                player.displayClientMessage(Component.translatable(
                        SwitchState.modEnabled ? "msg.autotoolswitch.enabled" : "msg.autotoolswitch.disabled"), true);
            }
        }

        if (player == null || !SwitchState.swapped) {
            return;
        }

        if (player.getInventory().selected != SwitchState.swappedToSlot) {
            // Player manually changed slots — don't fight them. (Offhand-mode swaps never
            // touch the selected slot, so swappedToSlot == previousSlot and this never fires.)
            SwitchState.clear();
            return;
        }

        if (SwitchState.switchbackCountdown < 0) {
            return;
        }

        if (SwitchState.source == SwitchState.Source.COMBAT
                && AutoSwitchConfig.SWITCHBACK_WAITS_FOR_COMBAT.get()
                && player.getAttackStrengthScale(1.0F) < 1.0F) {
            return;
        }

        if (SwitchState.switchbackCountdown > 0) {
            SwitchState.switchbackCountdown--;
            return;
        }

        setCarriedSlot(SwitchState.previousSlot);
        SwitchState.clear();
    }

    private static void requestSwitchback() {
        if (SwitchState.switchbackCountdown < 0) {
            SwitchState.switchbackCountdown = AutoSwitchConfig.SWITCHBACK_DELAY_TICKS.get();
        }
    }

    private static void setCarriedSlot(int slot) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }
        player.getInventory().selected = slot;
        if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
        }
    }

    private static void swapToOffhand(Player player, int slot) {
        Inventory inventory = player.getInventory();
        ItemStack tool = inventory.getItem(slot);
        ItemStack offhand = player.getOffhandItem();
        inventory.setItem(slot, offhand);
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, tool);

        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundPlayerActionPacket(
                    ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
        }
    }
}
