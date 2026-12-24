/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.fabric.mixin;

import com.cobblemon.mod.common.client.CobblemonClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks into the HUD to draw the party overlay below the chat and the Pokédex scanner.
 * Hud replaced Gui's layer code in 26.x, so the hooks target Hud.
 *
 * @author Qu
 * @since 2022-02-22
 */
@Mixin(Hud.class)
public class GuiMixin {
    private Long lastTimeMillis = null;

    @Inject(method = "extractCameraOverlays", at = @At("HEAD"))
    private void beforeChatHook(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (lastTimeMillis != null) {
            CobblemonClient.INSTANCE.beforeChatRender(context, (System.currentTimeMillis() - lastTimeMillis) / 1000F * 20);
        }
        lastTimeMillis = System.currentTimeMillis();
    }

    // While the Pokédex scanner is open in first person, the HUD is hidden: draw only the scanner and skip the rest.
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void cobblemon$dontRenderUiInPokedex(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (CobblemonClient.INSTANCE.getPokedexUsageContext().getScanningGuiOpen() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            CobblemonClient.INSTANCE.renderPokedexScanner(context, context.deltaTracker());
            ci.cancel();
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void cobblemon$renderPokedexScanner(GuiGraphicsExtractor context, CallbackInfo ci) {
        CobblemonClient.INSTANCE.renderPokedexScanner(context, context.deltaTracker());
    }
}
