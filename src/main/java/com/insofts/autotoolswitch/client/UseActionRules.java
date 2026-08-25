package com.insofts.autotoolswitch.client;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * Curated (not fully generic) right-click "use action" suggestions, covering the common,
 * unambiguous cases: shearing, tilling and log stripping. Milking/saddling were left out
 * because this MC version's exact entity class locations for Cow/Goat/Saddleable couldn't
 * be verified without a compiler; better to skip than guess and break the build.
 * Cases with more than one equally valid tool (e.g. mooshroom: bowl vs bucket vs shears)
 * are also deliberately left alone rather than guessing.
 */
final class UseActionRules {
    private UseActionRules() {
    }

    static Predicate<ItemStack> matchingToolForEntity(Entity target) {
        if (target instanceof Sheep sheep && !sheep.isSheared()) {
            return stack -> stack.is(Items.SHEARS);
        }

        return null;
    }

    static Predicate<ItemStack> matchingToolForBlock(BlockState state) {
        if (isTillable(state)) {
            return stack -> stack.is(ItemTags.HOES);
        }

        if (state.is(BlockTags.LOGS)) {
            return stack -> stack.is(ItemTags.AXES);
        }

        return null;
    }

    private static boolean isTillable(BlockState state) {
        return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH)
                || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT);
    }
}
