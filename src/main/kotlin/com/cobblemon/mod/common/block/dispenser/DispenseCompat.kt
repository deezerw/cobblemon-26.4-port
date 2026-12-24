/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.block.dispenser

import com.mojang.serialization.MapCodec
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseBehavior
import net.minecraft.world.item.ItemStack

/** A behaviour that answers [DispenseBehavior.DispenseResult.failure] when it does not apply, so the dispenser tries its next one. */
fun dispenseBehavior(block: (BlockSource, ItemStack) -> DispenseBehavior.DispenseResult): DispenseBehavior =
    object : DispenseBehavior {
        override fun execute(source: BlockSource, stack: ItemStack) = block(source, stack)

        // shortcut: behaviours are registered in code and never saved or synced, so the codec is unused.
        override fun codec(): MapCodec<out DispenseBehavior> =
            throw UnsupportedOperationException("Cobblemon dispense behaviours are not serialized")
    }
