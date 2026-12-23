/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.fabric.permission

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.permission.Permission
import com.cobblemon.mod.common.api.permission.PermissionValidator
import net.minecraft.server.permissions.Permission as VanillaPermission
import net.minecraft.server.permissions.PermissionLevel
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.level.ServerPlayer

class FabricPermissionValidator : PermissionValidator {
    override fun initialize() {
        Cobblemon.LOGGER.info("Booting FabricPermissionValidator, permissions will be checked using fabric-permissions-api, see https://github.com/lucko/fabric-permissions-api")
    }

    // shortcut: the node-based check (fabric-permissions-api) is gone in 26.x, so this uses the operator level alone.
    override fun hasPermission(player: ServerPlayer, permission: Permission) = player.permissions().hasPermission(permission.level.numericalValue.toVanillaPermission())

    override fun hasPermission(source: CommandSourceStack, permission: Permission) = source.permissions().hasPermission(permission.level.numericalValue.toVanillaPermission())

    override fun hasPermission(player: ServerPlayer, permission: String, level: Int) = player.permissions().hasPermission(level.toVanillaPermission())

    override fun hasPermission(source: CommandSourceStack, permission: String, level: Int) = source.permissions().hasPermission(level.toVanillaPermission())

    private fun Int.toVanillaPermission(): VanillaPermission = VanillaPermission.HasCommandLevel(PermissionLevel.byId(this))
}