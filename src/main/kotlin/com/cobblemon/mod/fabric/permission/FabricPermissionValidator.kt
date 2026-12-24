/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.fabric.permission

import net.minecraft.resources.Identifier
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner
import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.permission.Permission
import com.cobblemon.mod.common.api.permission.PermissionValidator
import net.minecraft.server.permissions.PermissionLevel
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.level.ServerPlayer

class FabricPermissionValidator : PermissionValidator {
    override fun initialize() {
        Cobblemon.LOGGER.info("Booting FabricPermissionValidator, permissions will be checked using the Fabric permission api")
    }

    override fun hasPermission(player: ServerPlayer, permission: Permission) = check(player, permission.literal, permission.level.numericalValue)

    override fun hasPermission(source: CommandSourceStack, permission: Permission) = check(source, permission.literal, permission.level.numericalValue)

    override fun hasPermission(player: ServerPlayer, permission: String, level: Int) = check(player, permission, level)

    override fun hasPermission(source: CommandSourceStack, permission: String, level: Int) = check(source, permission, level)

    override fun hasPermission(context: PermissionContextOwner, permission: Permission) = check(context, permission.literal, permission.level.numericalValue)

    /** Asks permission mods for the node (cobblemon.command.x is cobblemon:command.x in Fabric's api), falling back to the operator [level]. */
    private fun check(owner: PermissionContextOwner, permission: String, level: Int): Boolean {
        val node = Identifier.tryParse(permission.replaceFirst('.', ':'))
        val fallback = PermissionLevel.byId(level)
        return if (node != null) owner.checkPermission(node, fallback) else owner.permissionContext.permissionLevel().isEqualOrHigherThan(fallback)
    }
}
