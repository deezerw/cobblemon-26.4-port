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
import com.cobblemon.mod.common.mixin.accessor.DispenserBlockAccessor
import net.minecraft.core.dispenser.DispenseBehavior
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.DispenserBlock

object DispenserBehaviorRegistry {
    private val behaviors = mutableMapOf<Item, DispenseBehavior>()

    fun register(items: List<Item>, behaviorProvider: (Item) -> DispenseBehavior) {
        register(behaviorProvider, items = items)
    }

    fun register(vararg behaviorProviders: (Item) -> DispenseBehavior, items: List<Item>) {
        for (item in items) {
            val providedBehaviors = behaviorProviders.map { provider -> provider(item) }

            val existingLocal = behaviors[item]
            if (existingLocal is ChainedDispenseItemBehavior) {
                providedBehaviors.forEach { existingLocal.add(it) }
                continue
            }

            val currentRegistered = getCurrentRegisteredBehavior(item)
            if (currentRegistered is ChainedDispenseItemBehavior) {
                behaviors[item] = currentRegistered
                providedBehaviors.forEach { currentRegistered.add(it) }
                continue
            }

            val base = currentRegistered ?: dispenseBehavior { _, stack -> stack }
            val chained = ChainedDispenseItemBehavior(base)
            providedBehaviors.forEach { chained.add(it) }

            behaviors[item] = chained
            // shortcut: 26.x has no registerBehavior; write the vanilla dispenser map directly
            (DispenserBlockAccessor.getItemBehaviors() as MutableMap<Item, DispenseBehavior>)[item] = chained
        }
    }

    private fun getCurrentRegisteredBehavior(item: Item): DispenseBehavior? {
        return try {
            val map = DispenserBlockAccessor.getItemBehaviors()
            map[item]
        } catch (t: Throwable) {
            Cobblemon.LOGGER.error("Failed to read existing dispenser behaviors via mixin accessor", t)
            null
        }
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