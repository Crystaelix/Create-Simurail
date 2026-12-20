package com.crystaelix.simurail.mixin;

import java.util.Iterator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.crystaelix.simurail.content.gangway_frame.GangwayFrame;
import com.google.common.collect.Iterators;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.ryanhcode.sable.api.math.LevelReusedVectors;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.mixinterface.voxel_shape_iteration.FastVoxelShapeIterable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision;
import dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision.CollisionInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;

@Mixin(SubLevelEntityCollision.class)
public abstract class SubLevelEntityCollisionMixin {

	@WrapOperation(method = "collide", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;betweenClosed(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Ljava/lang/Iterable;"))
	private static Iterable<BlockPos> simurail$replaceBlockPosRange(BlockPos firstPos, BlockPos secondPos, Operation<Iterable<BlockPos>> original, @Local(argsOnly = true) LevelReusedVectors sink) {
		MutableBlockPos minPos = sink.minPos;
		MutableBlockPos maxPos = sink.maxPos;
		BoundingBox3d localBounds = sink.localBounds;
		if(minPos.getX() == Mth.floor(localBounds.minX)) {
			minPos.setX(minPos.getX() - 1);
		}
		if(minPos.getZ() == Mth.floor(localBounds.minZ)) {
			minPos.setZ(minPos.getZ() - 1);
		}
		if(maxPos.getX() == Mth.floor(localBounds.maxX)) {
			maxPos.setX(maxPos.getX() + 1);
		}
		if(maxPos.getZ() == Mth.floor(localBounds.minZ)) {
			maxPos.setZ(maxPos.getZ() + 1);
		}
		return original.call(minPos, maxPos);
	}

	@WrapOperation(method = "collide", at = @At(value = "INVOKE", target = "Ldev/ryanhcode/sable/mixinterface/voxel_shape_iteration/FastVoxelShapeIterable;sable$allBoxes()Ljava/util/Iterator;", ordinal = 0))
	private static Iterator<BoundingBox3dc> simurail$extendBoxesCollide(FastVoxelShapeIterable shape, Operation<Iterator<BoundingBox3dc>> original, @Local(name = "subLevel") SubLevel subLevel, @Local(name = "block") BlockPos pos) {
		if(subLevel.getLevel().getBlockEntity(pos) instanceof GangwayFrame gangway) {
			return Iterators.concat(original.call(shape), gangway.getGangwayCollisions().iterator());
		}
		return original.call(shape);
	}

	@WrapOperation(method = "collide", at = @At(value = "INVOKE", target = "Ldev/ryanhcode/sable/mixinterface/voxel_shape_iteration/FastVoxelShapeIterable;sable$allBoxes()Ljava/util/Iterator;", ordinal = 1))
	private static Iterator<BoundingBox3dc> simurail$extendBoxesCollide1(FastVoxelShapeIterable shape, Operation<Iterator<BoundingBox3dc>> original, @Local(name = "subLevel") SubLevel subLevel, @Local(name = "newPos") BlockPos pos) {
		if(subLevel.getLevel().getBlockEntity(pos) instanceof GangwayFrame gangway) {
			return Iterators.concat(original.call(shape), gangway.getGangwayCollisions().iterator());
		}
		return original.call(shape);
	}

	@Unique
	private static SubLevel currSubLevel;

	@Inject(method = "collide", at = @At(value = "INVOKE", target = "sweep"), require = 0)
	private static void simurail$storeContextSweep(CallbackInfoReturnable<CollisionInfo> ci, @Local(name = "subLevel") SubLevel subLevel) {
		currSubLevel = subLevel;
	}

	@Inject(method = "collide", at = @At(value = "INVOKE", target = "tryStepUp"))
	private static void simurail$storeContextTryStepUp(CallbackInfoReturnable<CollisionInfo> ci, @Local(name = "subLevel") SubLevel subLevel) {
		currSubLevel = subLevel;
	}

	@WrapOperation(method = {"hasCollision", "sweep", "shouldStopStepUp"}, at = @At(value = "INVOKE", target = "Ldev/ryanhcode/sable/mixinterface/voxel_shape_iteration/FastVoxelShapeIterable;sable$allBoxes()Ljava/util/Iterator;"))
	private static Iterator<BoundingBox3dc> simurail$extendBoxesTryStepUp(FastVoxelShapeIterable shape, Operation<Iterator<BoundingBox3dc>> original, @Local(name = "block") BlockPos pos) {
		if(currSubLevel != null && currSubLevel.getLevel().getBlockEntity(pos) instanceof GangwayFrame gangway) {
			return Iterators.concat(original.call(shape), gangway.getGangwayCollisions().iterator());
		}
		return original.call(shape);
	}
}
