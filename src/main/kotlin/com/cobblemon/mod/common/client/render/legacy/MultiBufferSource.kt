/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.render.legacy

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.rendertype.RenderType

/**
 * The buffer source that immediate-mode render code asks for vertex consumers from. 26.x removed the vanilla
 * MultiBufferSource, so this is the Cobblemon equivalent; [DeferredBufferSource] implements it on top of the
 * submit-node pipeline.
 */
interface MultiBufferSource {
    fun getBuffer(renderType: RenderType): VertexConsumer

    /** Flushes the batch. Deferred sources flush with the frame, so this does nothing for them. */
    fun endBatch() {}

    /** The 1.21.1 name for the batching source, kept so the render code keeps its signatures. */
    interface BufferSource : MultiBufferSource
}
