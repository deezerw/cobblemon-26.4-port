/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.gui

import com.cobblemon.mod.common.CobblemonMenuType
import com.cobblemon.mod.common.client.gui.cookingpot.CookingPotScreen
import com.cobblemon.mod.common.client.gui.tmmachine.TMMachineScreen
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.core.RegistrationInfo
import net.minecraft.core.WritableRegistry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey

/** Adds Cobblemon's menu screens to vanilla's screen registry while MenuScreens bootstraps. */
object CobblemonMenuScreens {
    @JvmStatic
    fun register(registry: WritableRegistry<MenuScreens.ScreenConstructor<*, *>>) {
        add(registry, CobblemonMenuType.COOKING_POT) { menu, inventory, title -> CookingPotScreen(menu, inventory, title) }
        add(registry, CobblemonMenuType.TM_MACHINE) { menu, inventory, title -> TMMachineScreen(menu, inventory, title) }
    }

    private fun <T : net.minecraft.world.inventory.AbstractContainerMenu, U> add(
        registry: WritableRegistry<MenuScreens.ScreenConstructor<*, *>>,
        menuType: net.minecraft.world.inventory.MenuType<T>,
        factory: (T, net.minecraft.world.entity.player.Inventory, net.minecraft.network.chat.Component) -> U
    ) where U : net.minecraft.client.gui.screens.Screen, U : net.minecraft.client.gui.screens.inventory.MenuAccess<T> {
        val key = ResourceKey.create(registry.key(), BuiltInRegistries.MENU.getKey(menuType)!!)
        registry.register(key, MenuScreens.ScreenConstructor<T, U> { menu, inventory, title -> factory(menu, inventory, title) }, RegistrationInfo.BUILT_IN)
    }
}
