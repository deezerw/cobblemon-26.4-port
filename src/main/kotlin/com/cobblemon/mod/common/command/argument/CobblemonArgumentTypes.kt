/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.command.argument

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.mojang.serialization.MapCodec
import io.netty.buffer.ByteBuf
import java.util.concurrent.CompletableFuture
import kotlin.reflect.KClass
import net.minecraft.commands.ParseContext
import net.minecraft.commands.arguments.SerializableArgument
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.network.codec.StreamCodec

/**
 * Wraps one of Cobblemon's Brigadier argument types so 26.x can serialize it. The wrapped type is stateless, so the
 * registered type can hand out this same kind of instance for every command that uses it.
 */
class BrigadierArgumentBridge<T : Any>(val inner: ArgumentType<T>) : SerializableArgument<T> {
    override fun parse(reader: StringReader, context: ParseContext): T = inner.parse(reader)

    @Suppress("UNCHECKED_CAST")
    override fun listSuggestions(
        context: CommandContext<out SuggestionContext>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> = inner.listSuggestions(context as CommandContext<Any?>, builder)

    @Suppress("UNCHECKED_CAST")
    override fun type(): SerializableArgument.Type<out SerializableArgument<T>> =
        CobblemonArgumentTypes.typeFor(inner::class) as SerializableArgument.Type<out SerializableArgument<T>>

    override fun getExamples(): Collection<String> = inner.examples
}

/** The serializable argument types Cobblemon registers, keyed by the Brigadier class they wrap. */
object CobblemonArgumentTypes {
    private val types = mutableMapOf<KClass<*>, SerializableArgument.Type<*>>()

    /**
     * Builds the serializable type for [argumentClass]. [factory] makes a fresh instance: a Brigadier [ArgumentType] is
     * wrapped in [BrigadierArgumentBridge], a [SerializableArgument] is used as is.
     */
    @Suppress("UNCHECKED_CAST")
    fun createType(argumentClass: KClass<*>, factory: () -> Any): SerializableArgument.Type<*> {
        val prototype: SerializableArgument<Any> = when (val made = factory()) {
            is SerializableArgument<*> -> made as SerializableArgument<Any>
            is ArgumentType<*> -> BrigadierArgumentBridge(made as ArgumentType<Any>)
            else -> error("${argumentClass.simpleName} is neither a Brigadier nor a serializable argument")
        }
        // Not StreamCodec.unit: it only encodes the prototype itself, and every command holds its own instance.
        val streamCodec = StreamCodec.of<ByteBuf, SerializableArgument<Any>>({ _, _ -> }, { prototype })
        val type = SerializableArgument.Type(MapCodec.unit(prototype), streamCodec)
        types[argumentClass] = type
        return type
    }

    fun typeFor(argumentClass: KClass<*>): SerializableArgument.Type<*> =
        types[argumentClass] ?: error("No command argument type registered for ${argumentClass.simpleName}")
}
