/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.mixin.brewing;

import com.cobblemon.mod.common.CobblemonRecipeTypes;
import com.cobblemon.mod.common.item.crafting.brewingstand.BrewingStandInput;
import com.cobblemon.mod.common.item.crafting.brewingstand.BrewingStandRecipe;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
public class BrewingStandBlockEntityMixin {

	@Shadow
	private NonNullList<ItemStack> items;

	@Inject(method = "isBrewable", at = @At("HEAD"), cancellable = true)
	private static void cobblemon$isBrewable(ServerLevel level, BrewingStandBlockEntity stand, CallbackInfoReturnable<Boolean> cir) {
		if (cobblemon$fetchBrewingRecipe(((BrewingStandBlockEntityMixin) (Object) stand).items, level) != null) cir.setReturnValue(true);
	}

	@Inject(method = "doBrew", at = @At("HEAD"), cancellable = true)
	private static void cobblemon$doBrew(ServerLevel level, BlockPos pos, BrewingStandBlockEntity stand, CallbackInfo ci) {
		var slots = ((BrewingStandBlockEntityMixin) (Object) stand).items;
		var recipe = cobblemon$fetchBrewingRecipe(slots, level);
		if (recipe == null) return;
		ci.cancel();

		//copied from vanilla doBrew logic, but the whole stand shares one Cobblemon recipe
		for (int i = 0; i < 3; ++i) {
			if (!slots.get(i).isEmpty()) {
				slots.set(i, recipe.getResult().copy());
			}
		}

		ItemStack ingredient = slots.get(3);
		ItemStackTemplate remainder = ingredient.getItem().getCraftingRemainder();
		ingredient.shrink(1);
		if (remainder != null) {
			if (ingredient.isEmpty()) {
				ingredient = remainder.create();
			} else {
				Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), remainder.create());
			}
		}

		slots.set(3, ingredient);
		level.levelEvent(LevelEvent.SOUND_BREWING_STAND_BREW, pos, 0);
	}

	@Unique
	private static BrewingStandRecipe cobblemon$fetchBrewingRecipe(NonNullList<ItemStack> items, Level level) {
		ItemStack ingredient = items.get(3);
		List<ItemStack> bottles = items.subList(0, 3);
		if (ingredient.isEmpty() || bottles.stream().allMatch(ItemStack::isEmpty)) return null;

		return level.recipeAccess().getSynchronizedRecipes()
			.getFirstMatch(CobblemonRecipeTypes.INSTANCE.getBREWING_STAND(), new BrewingStandInput(ingredient, bottles), level)
			.map(RecipeHolder::value).orElse(null);
	}

	@Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
	private void cobblemon$canPlaceItem(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		Level level = ((BrewingStandBlockEntity) (Object) this).getLevel();
		if (level == null || stack.isEmpty()) return;

		var recipes = level.recipeAccess().getSynchronizedRecipes();
		if (slot == 3 && BrewingStandRecipe.Companion.isInput(stack, recipes)) {
			cir.setReturnValue(true);
		} else if (slot >= 0 && slot < 3 && BrewingStandRecipe.Companion.isBottle(stack, recipes)) {
			cir.setReturnValue(items.get(slot).isEmpty());
		}
	}
}
