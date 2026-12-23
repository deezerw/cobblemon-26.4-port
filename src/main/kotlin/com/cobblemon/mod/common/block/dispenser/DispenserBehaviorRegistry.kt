/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.block.dispenser

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.block.SaccharineLeafBlock
import com.cobblemon.mod.common.block.SaccharineLogBlock
import com.cobblemon.mod.common.block.SaccharineLogSlatheredBlock
import net.minecraft.core.dispenser.DispenseBehavior
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.DispenserBlock

object DispenserBehaviorRegistry {
    private val providers = mutableMapOf<Item, MutableList<DispenseBehavior>>()

    fun register(items: List<Item>, behaviorProvider: (Item) -> DispenseBehavior) {
        register(behaviorProvider, items = items)
    }

    fun register(vararg behaviorProviders: (Item) -> DispenseBehavior, items: List<Item>) {
        for (item in items) {
            providers.getOrPut(item) { mutableListOf() }.addAll(behaviorProviders.map { provider -> provider(item) })
        }
    }

    /**
     * The behaviours a dispenser uses for [item]. Items Cobblemon registered for get their behaviours chained on top of
     * the vanilla one; the rest keep the vanilla list. Called from the DispenserBlock getDispenseMethods mixin, because
     * 26.x keeps dispense behaviours on the item rather than in a map this code could write to.
     */
    fun behaviorsFor(item: Item, vanilla: List<DispenseBehavior>): List<DispenseBehavior> {
        val extras = providers[item] ?: return vanilla
        val chained = ChainedDispenseItemBehavior(vanilla.firstOrNull() ?: dispenseBehavior { _, stack -> stack })
        extras.forEach { chained.add(it) }
        return listOf(chained)
    }

    fun registerDispenserBehaviors() {
        register(
            { SaccharineLogSlatheredBlock.createBehavior() },
            items = listOf(
                Items.POTION
            )
        )
        register(
            { SaccharineLogBlock.createBehavior() },
            items = listOf(Items.HONEY_BOTTLE)
        )
        register(
            { item -> SaccharineLeafBlock.createBehavior(item) },
            items = listOf(
                Items.HONEY_BOTTLE,
                Items.POTION
            )
        )
    }
}