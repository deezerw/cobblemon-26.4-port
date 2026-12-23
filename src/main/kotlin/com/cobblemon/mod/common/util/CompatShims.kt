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
