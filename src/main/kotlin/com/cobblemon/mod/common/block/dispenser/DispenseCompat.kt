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

/**
 * A dispense behaviour written the 1.21.1 way: [dispense] returns the stack left over. 26.x asks for an execute result
 * and a codec instead; this bridges both.
 */
abstract class CobblemonDispenseBehavior : DispenseBehavior {
    abstract fun dispense(source: BlockSource, stack: ItemStack): ItemStack

    override fun execute(source: BlockSource, stack: ItemStack): DispenseBehavior.DispenseResult =
        DispenseBehavior.DispenseResult.success(dispense(source, stack))

    // shortcut: behaviours are registered in code and never saved or synced, so the codec is unused.
    override fun codec(): MapCodec<out DispenseBehavior> =
        throw UnsupportedOperationException("Cobblemon dispense behaviours are not serialized")
}

/** A 1.21.1-style dispense behaviour from a lambda that returns the leftover stack. */
fun dispenseBehavior(block: (BlockSource, ItemStack) -> ItemStack): DispenseBehavior =
    object : CobblemonDispenseBehavior() {
        override fun dispense(source: BlockSource, stack: ItemStack): ItemStack = block(source, stack)
    }

/** Runs [this] behaviour and returns the leftover stack, as 1.21.1's `dispense` did. */
fun DispenseBehavior.dispense(source: BlockSource, stack: ItemStack): ItemStack =
    when (val result = execute(source, stack)) {
        is DispenseBehavior.DispenseResult.Success -> result.remaining()
        else -> stack
    }
