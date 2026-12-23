/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin.client;

import com.cobblemon.mod.common.client.render.item.CobblemonItemRegistries;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla bootstraps this registry; Cobblemon's entries are added at the end of that pass. */
@Mixin(RangeSelectItemModelProperties.class)
public abstract class RangeSelectItemPropertiesMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void cobblemon$fill(WritableRegistry<?> registry, CallbackInfo ci) {
        CobblemonItemRegistries.INSTANCE.fillRangeProperties(registry);
    }
}
