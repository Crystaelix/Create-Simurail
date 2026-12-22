package com.crystaelix.simurail.compat.createrandomizefilters;

import java.util.ArrayList;
import java.util.List;

import com.createrandomizefilters.component.FilterBlockList;
import com.createrandomizefilters.component.ModDataComponents;
import com.createrandomizefilters.component.WeightedBlockList;
import com.createrandomizefilters.component.WeightedBlockList.WeightedBlock;
import com.createrandomizefilters.item.AdvancedRandomFilterItem;
import com.createrandomizefilters.item.RandomFilterItem;
import com.crystaelix.simurail.api.math.RandomList;
import com.crystaelix.simurail.api.math.UnweightedRandomList;
import com.crystaelix.simurail.api.math.WeightedRandomListd;
import com.crystaelix.simurail.content.physics_roller.PhysicsRollerBlockEntity;

import it.unimi.dsi.fastutil.objects.ObjectDoublePair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

public class SimurailRandomizeFiltersCompat {

	public static boolean isRandomFilter(ItemStack filter) {
		return filter.getItem() instanceof RandomFilterItem || filter.getItem() instanceof AdvancedRandomFilterItem;
	}

	public static RandomList<BlockState> getStatesToPaveWith(ItemStack filter, Level level, BlockPos pos) {
		if(filter.getItem() instanceof RandomFilterItem) {
			List<BlockState> states = new ArrayList<>();
			FilterBlockList list = filter.getOrDefault(ModDataComponents.FILTER_BLOCK_LIST, FilterBlockList.EMPTY);
			for(Block block : list.getBlocks()) {
				BlockState state = toBlockState(block);
				if(PhysicsRollerBlockEntity.isValidMaterial(state, level, pos) ) {
					states.add(state);
				}
			}
			return UnweightedRandomList.of(states);
		}
		if(filter.getItem() instanceof AdvancedRandomFilterItem) {
			List<ObjectDoublePair<BlockState>> states = new ArrayList<>();
			WeightedBlockList list = filter.getOrDefault(ModDataComponents.WEIGHTED_BLOCK_LIST, WeightedBlockList.EMPTY);
			for(WeightedBlock block : list.blocks()) {
				BlockState state = toBlockState(block.getBlock());
				if(block.weight() > 0 && PhysicsRollerBlockEntity.isValidMaterial(state, level, pos)) {
					states.add(ObjectDoublePair.of(state, block.weight()));
				}
			}
			return WeightedRandomListd.of(states);
		}
		return UnweightedRandomList.of();
	}

	public static BlockState toBlockState(Block block) {
		BlockState state = block.defaultBlockState();
		if(state.hasProperty(BlockStateProperties.SLAB_TYPE)) {
			state = state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE);
		}
		return state;
	}
}
