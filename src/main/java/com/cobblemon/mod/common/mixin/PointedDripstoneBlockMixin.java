/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin;

import com.cobblemon.mod.common.api.tags.CobblemonBlockTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Lets dripstone also grow from moon stone ore. The base block check lives in SpeleothemBlock in 26.x. */
@Mixin(SpeleothemBlock.class)
public abstract class PointedDripstoneBlockMixin {
    @WrapOperation(
            method = "canGrow",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z")
    )
    private boolean cobblemon$validateMoonStoneDripstone(BlockState instance, Object block, Operation<Boolean> original) {
        return original.call(instance, block) || (block == Blocks.DRIPSTONE_BLOCK && instance.is(CobblemonBlockTags.DRIPSTONE_GROWABLE));
    }
}
