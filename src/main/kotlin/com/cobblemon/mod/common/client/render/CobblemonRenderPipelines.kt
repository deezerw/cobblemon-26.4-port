/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package com.cobblemon.mod.common.client.render

import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import java.util.function.Function
import net.minecraft.client.renderer.feature.ItemFeatureRenderer
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.TextureTransform
import net.minecraft.resources.Identifier
import net.minecraft.util.Util

/**
 * Entity render types with a state vanilla has no equivalent for. In 1.21.1 Cobblemon's layers were always culled and
 * depth writing, and emissive layers ignored the lightmap; vanilla's only emissive entity type does neither.
 */
object CobblemonRenderPipelines {
    private fun variant(
        name: String,
        color: ColorTargetState,
        lighting: EntityRenderPipelineVariant.Lighting,
        oit: Boolean = false,
        overlay: Boolean = true,
        cull: Boolean = true,
        glint: Boolean = false,
        emissive: Boolean = false
    ) = EntityRenderPipelineVariant("cobblemon_$name", color, DepthStencilState.DEFAULT, lighting, oit, overlay, true, cull, glint, emissive, false, false, false)

    private val EMISSIVE_VARIANT = variant("layer_emissive", ColorTargetState.DEFAULT, EntityRenderPipelineVariant.Lighting.PER_FACE, emissive = true)
    private val EMISSIVE_TRANSLUCENT_VARIANT = variant("layer_emissive_translucent", ColorTargetState(BlendFunction.TRANSLUCENT), EntityRenderPipelineVariant.Lighting.PER_FACE, oit = true, emissive = true)
    private val PLAYER_ICON_VARIANT = variant("player_icon", ColorTargetState(BlendFunction.TRANSLUCENT), EntityRenderPipelineVariant.Lighting.NONE, oit = true, overlay = false, cull = false, emissive = true)
    private val CUTOUT_GLINT_VARIANT = variant("cutout_cull_glint", ColorTargetState.DEFAULT, EntityRenderPipelineVariant.Lighting.DEFAULT, glint = true)

    private fun setup(variant: EntityRenderPipelineVariant, texture: Identifier) =
        RenderSetup.builder { stage -> RenderPipelines.entity(RenderPipelines.EntityParameters(variant, stage)) }
            .withTexture("Sampler0", texture)

    /** A glowing layer without blending. */
    @JvmField
    val LAYER_EMISSIVE: Function<Identifier, RenderType> = Util.memoize { texture: Identifier ->
        RenderType.create("cobblemon_layer_emissive", setup(EMISSIVE_VARIANT, texture).useOverlay().affectsCrumbling().createRenderSetup())
    }

    /** A glowing, blended layer. */
    @JvmField
    val LAYER_EMISSIVE_TRANSLUCENT: Function<Identifier, RenderType> = Util.memoize { texture: Identifier ->
        RenderType.create("cobblemon_layer_emissive_translucent", setup(EMISSIVE_TRANSLUCENT_VARIANT, texture).useOverlay().affectsCrumbling().sortOnUpload().createRenderSetup())
    }

    /** An unlit, blended icon in the level that is seen from both sides. */
    @JvmField
    val PLAYER_ICON: Function<Identifier, RenderType> = Util.memoize { texture: Identifier ->
        RenderType.create("cobblemon_player_icon", setup(PLAYER_ICON_VARIANT, texture).createRenderSetup())
    }

    /** Vanilla's culled entity cutout with the enchantment glint on top. */
    @JvmField
    val ENTITY_CUTOUT_GLINT: Function<Identifier, RenderType> = Util.memoize { texture: Identifier ->
        RenderType.create(
            "cobblemon_entity_cutout_glint",
            setup(CUTOUT_GLINT_VARIANT, texture)
                .withTexture("GlintSampler", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                .setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
                .useLightmap().useOverlay().affectsCrumbling()
                .createRenderSetup()
        )
    }
}
