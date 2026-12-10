package com.crystaelix.simurail.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.trains.track.TrackBlock;

import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.LevelTickAccess;

@Mixin(value = TrackBlock.class, priority = 1500)
public abstract class TrackBlockMixin extends Block implements BlockSubLevelAssemblyListener {

	public TrackBlockMixin(Properties properties) {
		super(properties);
	}

	@Shadow
	private void updateGirders(BlockState state, Level kevel, BlockPos pos, LevelTickAccess<Block> blockTicks) {};

	@Unique(silent = true)
	@Override
	public void afterMove(ServerLevel originLevel, ServerLevel resultingLevel, BlockState newState, BlockPos oldPos, BlockPos newPos) {}

	@Inject(method = "afterMove", at = @At("RETURN"))
	private void simurail$onAfterMove(ServerLevel originLevel, ServerLevel resultingLevel, BlockState newState, BlockPos oldPos, BlockPos newPos, CallbackInfo ci) {
		LevelTickAccess<Block> blockTicks = resultingLevel.getBlockTicks();
		if(!blockTicks.hasScheduledTick(newPos, this)) {
			resultingLevel.scheduleTick(newPos, this, 1);
		}
		updateGirders(newState, resultingLevel, newPos, blockTicks);
	}
}
