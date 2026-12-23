/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin.client;

import com.cobblemon.mod.common.client.gui.CobblemonMenuScreens;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla bootstraps its menu screens into a registry; Cobblemon adds its own at the end of that pass. */
@Mixin(MenuScreens.class)
public abstract class MenuScreensMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void cobblemon$registerMenuScreens(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry, CallbackInfo ci) {
        CobblemonMenuScreens.register(registry);
    }
}
