/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.item

import net.minecraft.world.item.ItemStack
import com.cobblemon.mod.common.CobblemonSounds
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.SignApplicator
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.minecraft.world.level.block.entity.SignText
import net.minecraft.world.level.block.entity.SignTextSlot
import net.minecraft.sounds.SoundEvents

class GlowItem(block: Block, settings: Properties) : BlockItem(block, settings.useItemDescriptionPrefix()), SignApplicator {
    override fun tryApplyToSign(level: Level, sign: SignBlockEntity, slot: SignTextSlot, stack: ItemStack, player: Player): Boolean {
        if (sign.isWaxed) return false
        if (!sign.updateText({ it.withGlowingText(true) }, slot)) return false
        level.playSound(null, sign.blockPos, SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1f, 1f)
        if (!player.hasInfiniteMaterials()) stack.shrink(1)
        return true
    }
}