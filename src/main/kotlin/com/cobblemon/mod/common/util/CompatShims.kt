/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.util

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
