/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin.client;

import com.cobblemon.mod.common.client.render.CobblemonRendererRegistrations;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds Cobblemon's block entity renderers to the map vanilla builds at startup. */
@Mixin(BlockEntityRenderers.class)
public class BlockEntityRenderersMixin {
    @Inject(method = "createEntityRenderers", at = @At("RETURN"), cancellable = true)
    private static void cobblemon$addBlockEntityRenderers(
            BlockEntityRendererProvider.Context context,
            CallbackInfoReturnable<Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>>> cir
    ) {
        Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> renderers = new HashMap<>(cir.getReturnValue());
        for (var entry : CobblemonRendererRegistrations.INSTANCE.getBlockEntityRenderers()) {
            renderers.put(entry.getFirst(), entry.getSecond().create(context));
        }
        cir.setReturnValue(renderers);
    }
}
