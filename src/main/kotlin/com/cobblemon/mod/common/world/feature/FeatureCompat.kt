/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.world.feature

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.WorldGenLevel
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.levelgen.feature.Feature

/**
 * The 1.21.1 placement context, kept so feature bodies read the same. In 26.x a feature receives its config through
 * the instance instead of the context.
 */
class FeaturePlaceContext<C>(
    private val level: WorldGenLevel,
    private val chunkGenerator: ChunkGenerator,
    private val random: RandomSource,
    private val origin: BlockPos,
    private val config: C,
) {
    fun level(): WorldGenLevel = level
    fun chunkGenerator(): ChunkGenerator = chunkGenerator
    fun random(): RandomSource = random
    fun origin(): BlockPos = origin
    fun config(): C = config
}

/** The 1.21.1 `BlockStateConfiguration`: a single block state, read from the `state` field. */
data class BlockStateConfiguration(val state: BlockState) {
    companion object {
        val MAP_CODEC: MapCodec<BlockStateConfiguration> =
            BlockState.CODEC.fieldOf("state").xmap(::BlockStateConfiguration, BlockStateConfiguration::state)
    }
}

/** The 1.21.1 `NoneFeatureConfiguration`: a feature with no config fields. */
object NoneFeatureConfiguration {
    val MAP_CODEC: MapCodec<NoneFeatureConfiguration> = MapCodec.unit(NoneFeatureConfiguration)
}

/**
 * A feature type that carries its config on the instance. The 26.x registry stores the type's codec and builds one of
 * these per configured feature from data; [placeWith] keeps the 1.21.1 body shape.
 */
abstract class ConfiguredCobblemonFeature<C : Any>(val config: C) : Feature {
    abstract fun placeWith(context: FeaturePlaceContext<C>): Boolean

    override fun place(level: WorldGenLevel, chunkGenerator: ChunkGenerator, random: RandomSource, origin: BlockPos): Boolean =
        placeWith(FeaturePlaceContext(level, chunkGenerator, random, origin, config))
}
