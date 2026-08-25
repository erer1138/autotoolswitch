package com.insofts.autotoolswitch.client;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Helpers for rating candidate weapons before an attack. */
final class WeaponRules {
    private WeaponRules() {
    }

    static boolean isWeapon(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)
                || stack.is(Items.TRIDENT) || stack.is(Items.MACE);
    }

    /**
     * Higher is better. Reads the live attack-damage attribute for the given hotbar slot by briefly
     * selecting it (safe: synchronous, no yields in between), optionally adding a Sharpness bonus.
     */
    static double rate(Player player, int hotbarSlot, boolean includeEnchantments) {
        Inventory inventory = player.getInventory();
        int original = inventory.selected;
        inventory.selected = hotbarSlot;

        double damage = 0.0;
        var attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attribute != null) {
            damage = attribute.getValue();
        }

        if (includeEnchantments) {
            damage += sharpnessBonus(player, inventory.getItem(hotbarSlot));
        }

        inventory.selected = original;
        return damage;
    }

    private static double sharpnessBonus(Player player, ItemStack stack) {
        try {
            Holder<Enchantment> sharpness = player.level().registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.SHARPNESS);
            int level = EnchantmentHelper.getItemEnchantmentLevel(sharpness, stack);
            return level * 1.25;
        } catch (RuntimeException e) {
            // Enchantment registry lookup failed unexpectedly; fall back to no bonus rather than crash.
            return 0.0;
        }
    }
}
