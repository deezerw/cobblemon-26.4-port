/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.world.placementmodifier

import java.util.function.Consumer
import net.minecraft.util.InclusiveRange
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.PrimitiveCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
import net.minecraft.world.level.levelgen.placement.PlacementContext
import net.minecraft.world.level.levelgen.placement.PlacementModifier
import java.util.stream.Stream

/**
 * It's like the count placement modifier, but conditional. If condition fails, doesn't alter the stream.
 *
 * @author Hiroku
 * @since September 23rd, 2023
 */
class ConditionalCountPlacementModifier(
    val predicate: BlockPredicate,
    val count: Int
) : PlacementModifier {
    companion object {
        val MODIFIER_CODEC: MapCodec<ConditionalCountPlacementModifier> = RecordCodecBuilder.mapCodec { instance ->
            instance
                .group(
                    BlockPredicate.CODEC.fieldOf("predicate").forGetter { it.predicate },
                    PrimitiveCodec.INT.fieldOf("count").forGetter { it.count }
                )
                .apply(instance, ::ConditionalCountPlacementModifier)
        }
    }

    override fun codec(): MapCodec<out PlacementModifier> = CobblemonPlacementModifierTypes.CONDITIONAL_COUNT

    override fun modify(context: PlacementContext, random: RandomSource, pos: BlockPos, consumer: Consumer<BlockPos>) {
        getPositions(context, random, pos).forEach(consumer)
    }

    override fun modifyXzDomain(domain: InclusiveRange<Int>): InclusiveRange<Int> = domain

    fun getPositions(context: PlacementContext, random: RandomSource, pos: BlockPos): Stream<BlockPos> {
        return if (predicate.test(context.level, pos)) {
            val new = mutableListOf<BlockPos>()
            repeat(times = count) { new.add(pos) }
            new.stream()
        } else {
            Stream.of(pos)
        }
    }
}