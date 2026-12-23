/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Renderable

/**
 * Widgets that draw but take no input. 26.x Screen dropped addRenderableOnly, so the owning screen calls [render]
 * itself, right after the vanilla pass.
 */
class RenderOnlyWidgets {
    private val widgets = mutableListOf<Renderable>()

    fun add(widget: Renderable) {
        widgets.add(widget)
    }

    fun render(graphics: GuiGraphicsExtractor) = widgets.forEach { it.extractRenderState(graphics) }
}
