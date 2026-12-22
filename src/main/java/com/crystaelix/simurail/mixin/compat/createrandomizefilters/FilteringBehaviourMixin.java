package com.crystaelix.simurail.mixin.compat.createrandomizefilters;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.bawnorton.mixinsquared.TargetHandler;
import com.crystaelix.simurail.content.physics_roller.PhysicsRollerBlockEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.world.item.ItemStack;

@Mixin(value = FilteringBehaviour.class, priority = 1500)
public abstract class FilteringBehaviourMixin extends BlockEntityBehaviour {

	public FilteringBehaviourMixin(SmartBlockEntity be) {
		super(be);
	}

	// We use MixinSquared here because we need to allow the custom filters on the physics roller
	@TargetHandler(mixin = "com.createrandomizefilters.mixin.FilteringBehaviourMixin", name = "restrictCustomFilters")
	@WrapMethod(method = "@MixinSquared:Handler")
	private void simurail$wrapRestrictCustomFilters(ItemStack stack, CallbackInfoReturnable<Boolean> ci, Operation<Void> original) {
		if(blockEntity instanceof PhysicsRollerBlockEntity) {
			return;
		}
		original.call(stack, ci);
	}
}
