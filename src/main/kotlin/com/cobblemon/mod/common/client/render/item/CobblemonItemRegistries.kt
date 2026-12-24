/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.render.item

import com.cobblemon.mod.common.client.render.color.*
import com.cobblemon.mod.common.util.cobblemonResource
import com.mojang.serialization.MapCodec
import net.minecraft.client.color.item.ItemTintSource
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty
import net.minecraft.client.renderer.special.SpecialModelRenderer
import net.minecraft.core.Registry
import net.minecraft.core.RegistrationInfo
import net.minecraft.core.WritableRegistry
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey

/**
 * Cobblemon's client item registrations. In 26.x these registries are only written while vanilla bootstraps them, so
 * the mixins in mixin/client call the fill functions at the end of each bootstrap. The maps are filled by the
 * declarations, which run first.
 */
object CobblemonItemRegistries {
    val tintSources = LinkedHashMap<Identifier, MapCodec<out ItemTintSource>>()
    val rangeProperties = LinkedHashMap<Identifier, MapCodec<out RangeSelectItemModelProperty>>()
    val selectProperties = LinkedHashMap<Identifier, SelectItemModelProperty.Type<*, *>>()
    val specialRenderers = LinkedHashMap<Identifier, MapCodec<out SpecialModelRenderer.Unbaked<*>>>()

    private var declared = false

    private fun declare() {
        if (declared) return
        declared = true
        CobblemonModelPredicateRegistry.registerPredicates()
        ItemColorTintSource.register(cobblemonResource("aprijuice"), AprijuiceItemColorProvider)
        ItemColorTintSource.register(cobblemonResource("poke_snack"), PokeSnackItemColorProvider)
        ItemColorTintSource.register(cobblemonResource("poke_bait"), PokeBaitItemColorProvider)
        ItemColorTintSource.register(cobblemonResource("ponigiri"), PonigiriItemColorProvider)
        ItemColorTintSource.register(cobblemonResource("sinister_tea"), SinisterTeaItemColorProvider)
    }

    @JvmStatic
    fun fillTintSources(registry: WritableRegistry<*>) {
        declare()
        fill(registry, tintSources)
    }

    @JvmStatic
    fun fillRangeProperties(registry: WritableRegistry<*>) {
        declare()
        fill(registry, rangeProperties)
    }

    @JvmStatic
    fun fillSelectProperties(registry: WritableRegistry<*>) {
        declare()
        fill(registry, selectProperties)
    }

    @JvmStatic
    fun fillSpecialRenderers(registry: WritableRegistry<*>) {
        declare()
        fill(registry, specialRenderers)
    }

    @Suppress("UNCHECKED_CAST")
    private fun fill(registry: WritableRegistry<*>, entries: Map<Identifier, Any>) {
        val writable = registry as WritableRegistry<Any>
        val key = registry.key() as ResourceKey<out Registry<Any>>
        entries.forEach { (id, value) -> writable.register(ResourceKey.create(key, id), value, RegistrationInfo.BUILT_IN) }
    }
}
