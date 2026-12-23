/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.render.texture

import com.mojang.blaze3d.platform.NativeImage
import java.io.IOException
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Supplier
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.MipmapStrategy
import net.minecraft.client.renderer.texture.TextureContents
import net.minecraft.client.renderer.texture.TextureProvider
import net.minecraft.client.renderer.texture.TextureResources
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager

/**
 * A runtime image. 26.x has no register-an-image call, so [register] gives the texture manager a provider that serves
 * the image under the identifier. shortcut: the image is copied per upload, so the texture manager may close its copy.
 */
class DynamicTexture(val name: Supplier<String>, val image: NativeImage) {
    companion object {
        private val textures = ConcurrentHashMap<Identifier, DynamicTexture>()

        fun register(id: Identifier, texture: DynamicTexture) {
            textures[id] = texture
            val manager = Minecraft.getInstance().textureManager
            manager.release(id)
            manager.registerProvider(id, Provider)
        }
    }

    private object Provider : TextureProvider<TextureContents, TextureResources> {
        override fun prepareState(resourceManager: ResourceManager, id: Identifier): TextureContents {
            val texture = textures[id] ?: throw IOException("No dynamic texture registered as $id")
            return TextureContents(texture.image.copy(), TextureMetadataSection(TextureMetadataSection.DEFAULT_BLUR, TextureMetadataSection.DEFAULT_CLAMP, MipmapStrategy.AUTO, TextureMetadataSection.DEFAULT_ALPHA_CUTOFF_BIAS))
        }

        override fun missingState(): TextureContents = TextureContents.createMissing()

        override fun createTexture(state: TextureContents, id: Identifier): TextureResources =
            TextureResources.from2dImage({ textures[id]?.name?.get() ?: id.toString() }, state.image())

        override fun dumpContents(id: Identifier, path: Path, handle: TextureResources) = handle.dumpContents(id, path)

        override fun releaseTexture(handle: TextureResources) = handle.close()
    }
}
