/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.util

import com.cobblemon.mod.common.util.textureDiffuseColor
import net.minecraft.world.InteractionResult

// Shims for helpers removed in Minecraft 26.x, so call sites keep their old shape.

/** Mth.clamp was removed in 26.x. */
fun <T : Comparable<T>> clamp(value: T, min: T, max: T): T = value.coerceIn(min, max)

/** InteractionResult.sidedSuccess was removed in 26.x. Client gets SUCCESS, server gets SUCCESS_SERVER. */
fun sidedSuccessCompat(isClient: Boolean): InteractionResult =
    if (isClient) InteractionResult.SUCCESS else InteractionResult.SUCCESS_SERVER

/** TamableAnimal.ownerUUID was replaced by an EntityReference in 26.x. shortcut: the reference is not checked for a live entity. */
var net.minecraft.world.entity.TamableAnimal.ownerUUID: java.util.UUID?
    get() = ownerReference?.uuid
    set(value) { ownerReference = value?.let { net.minecraft.world.entity.EntityReference.of<net.minecraft.world.entity.LivingEntity>(it) } }

/** SharedSuggestionProvider.suggest was removed in 26.x. Filters candidates by what the player has typed so far. */
fun suggestStrings(candidates: Iterable<String>, builder: com.mojang.brigadier.suggestion.SuggestionsBuilder): java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> {
    val typed = builder.remainingLowerCase
    candidates.filter { it.lowercase().startsWith(typed) }.forEach { builder.suggest(it) }
    return builder.buildFuture()
}

/** Block codec helpers were removed in 26.x. shortcut: codecs rebuild blocks with default properties, so a datapack cannot set them; Cobblemon blocks are registered in code, so this is only hit if something loads them by codec, upgrade to a real codec if that changes. */
fun propertiesCodec(): com.mojang.serialization.MapCodec<net.minecraft.world.level.block.state.BlockBehaviour.Properties> =
    com.mojang.serialization.MapCodec.unit { net.minecraft.world.level.block.state.BlockBehaviour.Properties.of() }

fun <T : net.minecraft.world.level.block.Block> simpleCodec(factory: (net.minecraft.world.level.block.state.BlockBehaviour.Properties) -> T): com.mojang.serialization.MapCodec<T> =
    com.mojang.serialization.MapCodec.unit { factory(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()) }

/** BlockPos.getBottomCenter was removed in 26.x; same value as Vec3.atBottomCenterOf. */
val net.minecraft.core.BlockPos.bottomCenter: net.minecraft.world.phys.Vec3
    get() = net.minecraft.world.phys.Vec3.atBottomCenterOf(this)

/** BlockPos.getCenter was removed in 26.x; same value as Vec3.atCenterOf. */
val net.minecraft.core.BlockPos.center: net.minecraft.world.phys.Vec3
    get() = net.minecraft.world.phys.Vec3.atCenterOf(this)

/** FormattedText.getString() no-arg was removed in 26.x; concatenates all content. shortcut: no length cap, add one if huge text shows up. */
val net.minecraft.network.chat.FormattedText.string: String
    get() = getString(Int.MAX_VALUE)

/**
 * A network codec for a value that has a [Codec], as ByteBufCodecs.fromCodec(codec) was in 1.21.1: the value travels as
 * an NBT tag. 26.x makes this a codec operation applied to the tag stream codec.
 */
fun <V : Any> codecStreamCodec(codec: com.mojang.serialization.Codec<V>): net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, V> =
    net.minecraft.network.codec.ByteBufCodecs.TAG.apply(net.minecraft.network.codec.ByteBufCodecs.fromCodec(net.minecraft.nbt.NbtOps.INSTANCE, codec))

/** The texture diffuse colour 1.21.1 kept on each dye colour; 26.x dropped it from DyeColor. */
val net.minecraft.world.item.DyeColor.textureDiffuseColor: Int
    get() = when (this) {
        net.minecraft.world.item.DyeColor.WHITE -> 0xF9FFFE
        net.minecraft.world.item.DyeColor.ORANGE -> 0xF9801D
        net.minecraft.world.item.DyeColor.MAGENTA -> 0xC74EBD
        net.minecraft.world.item.DyeColor.LIGHT_BLUE -> 0x3AB3DA
        net.minecraft.world.item.DyeColor.YELLOW -> 0xFED83D
        net.minecraft.world.item.DyeColor.LIME -> 0x80C71F
        net.minecraft.world.item.DyeColor.PINK -> 0xF38BAA
        net.minecraft.world.item.DyeColor.GRAY -> 0x474F52
        net.minecraft.world.item.DyeColor.LIGHT_GRAY -> 0x9D9D97
        net.minecraft.world.item.DyeColor.CYAN -> 0x169C9C
        net.minecraft.world.item.DyeColor.PURPLE -> 0x8932B8
        net.minecraft.world.item.DyeColor.BLUE -> 0x3C44AA
        net.minecraft.world.item.DyeColor.BROWN -> 0x835432
        net.minecraft.world.item.DyeColor.GREEN -> 0x5E7C16
        net.minecraft.world.item.DyeColor.RED -> 0xB02E26
        net.minecraft.world.item.DyeColor.BLACK -> 0x1D1D21
    }

/** LevelRenderer.getLightCoords was removed in 26.x; packs the block and sky light at [pos] as 1.21.1 did. */
fun getLightCoords(level: net.minecraft.world.level.BlockAndLightGetter, pos: net.minecraft.core.BlockPos): Int =
    net.minecraft.util.LightCoordsUtil.pack(
        level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos),
        level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos)
    )

/** A vanilla sound by its id. 26.x dropped many SoundEvents constants, so they are named here as they were in 1.21.1. */
fun vanillaSound(path: String): net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> =
    net.minecraft.core.Holder.direct(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.Identifier.withDefaultNamespace(path)))
