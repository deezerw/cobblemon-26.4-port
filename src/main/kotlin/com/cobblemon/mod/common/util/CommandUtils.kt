/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.util

import com.mojang.brigadier.builder.ArgumentBuilder
import java.util.function.Predicate
import net.fabricmc.fabric.impl.permission.FabricPermissionCommandCheck
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import net.minecraft.commands.CommandSourceStack

/**
 * Wraps a check in a requirement that 26.x's command tree accepts. Plain lambdas are rejected by the server.
 * Runs [check] for a [CommandSourceStack]. Parsing a function file passes a parse context with no source, so it is allowed
 * there and the check runs again when the command executes.
 * shortcut: uses Fabric's impl [FabricPermissionCommandCheck] because the public PermissionPredicates.custom takes a constant fallback,
 * and CommandSourceStack is not a PermissionContextOwner in 26.4. Revisit if Fabric exposes a predicate fallback.
 */
fun commandRequirement(check: (CommandSourceStack) -> Boolean): Predicate<CommandSourceStack> {
    val test = { candidate: Any? -> candidate !is CommandSourceStack || check(candidate) }
    return FabricPermissionCommandCheck(Predicate { test(it) }, Predicate { test(it) })
}

fun <T : ArgumentBuilder<CommandSourceStack, T>> ArgumentBuilder<CommandSourceStack, T>.appendRequirement(requirement: (src: CommandSourceStack) -> Boolean): T {
    val previous = this.requirement
    return this.requires(commandRequirement { previous.test(it) && requirement(it) })
}

// Taken from the Velocity project
/**
 * Clones this node into a new one with the given alias.
 *
 * @param S The type of the command source.
 * @param alias The alias for the command.
 * @return A [LiteralArgumentBuilder] for the cloned command.
 */
fun <S : Any> LiteralCommandNode<S>.alias(alias: String): LiteralArgumentBuilder<S> {
    val builder = LiteralArgumentBuilder.literal<S>(alias.lowercase())
        .requires(this.requirement)
        .forward(this.redirect, this.redirectModifier, this.isFork)
        .executes(this.command)
    this.children.forEach { child ->
        builder.then(child)
    }
    return builder
}