package com.insofts.autotoolswitch.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Helpers for matching hotbar tools to the block being mined. */
final class ToolRules {
    private ToolRules() {
    }

    /** Returns the item tag matching the tool category needed to mine this block, or null if none apply. */
    static TagKey<Item> matchingToolTag(BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return ItemTags.AXES;
        }
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return ItemTags.PICKAXES;
        }
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return ItemTags.SHOVELS;
        }
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return ItemTags.HOES;
        }
        return null;
    }

    static boolean isDepleted(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    /** True if the stack's remaining durability percentage is at/below the "about to break" threshold. */
    static boolean isNearlyBroken(ItemStack stack, int thresholdPercent) {
        if (!stack.isDamageableItem()) {
            return false;
        }
        int max = stack.getMaxDamage();
        if (max <= 0) {
            return false;
        }
        long remaining = max - stack.getDamageValue();
        return (remaining * 100L) / max <= thresholdPercent;
    }

    /**
     * True if a player holding the item in the given hotbar slot could actually harvest drops from the block
     * (respects tier/harvest-level requirements). Briefly switches the selected slot to check, then restores it;
     * safe because this runs synchronously on the client thread with no yields in between.
     */
    static boolean canHarvest(Player player, BlockState state, int hotbarSlot) {
        Inventory inventory = player.getInventory();
        int original = inventory.selected;
        inventory.selected = hotbarSlot;
        boolean result = player.hasCorrectToolForDrops(state);
        inventory.selected = original;
        return result;
    }

    /**
     * Rough material-tier ranking for vanilla tools, used only to pick a "minimum viable" candidate
     * when several matching tools are available. Unknown/modded tools rank as mid-tier (iron-equivalent).
     */
    static int materialTier(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.startsWith("wooden_")) {
            return 0;
        }
        if (path.startsWith("golden_")) {
            return 1;
        }
        if (path.startsWith("stone_")) {
            return 2;
        }
        if (path.startsWith("iron_")) {
            return 3;
        }
        if (path.startsWith("diamond_")) {
            return 4;
        }
        if (path.startsWith("netherite_")) {
            return 5;
        }
        return 3;
    }
}
