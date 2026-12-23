/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.render

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

/**
 * Renderers Cobblemon registers before the client builds its renderer maps. The mixins in
 * `mixin.client.EntityRenderersMixin` and `mixin.client.BlockEntityRenderersMixin` add these to vanilla's maps, since
 * 26.x has no Fabric registry for them.
 */
object CobblemonRendererRegistrations {
    val entityRenderers = mutableListOf<Pair<EntityType<*>, EntityRendererProvider<*>>>()
    val blockEntityRenderers = mutableListOf<Pair<BlockEntityType<*>, BlockEntityRendererProvider<*, *>>>()

    fun <T : Entity> addEntityRenderer(type: EntityType<out T>, provider: EntityRendererProvider<T>) {
        entityRenderers.add(type to provider)
    }

    fun <T : BlockEntity> addBlockEntityRenderer(type: BlockEntityType<out T>, provider: BlockEntityRendererProvider<T, *>) {
        blockEntityRenderers.add(type to provider)
    }
}
