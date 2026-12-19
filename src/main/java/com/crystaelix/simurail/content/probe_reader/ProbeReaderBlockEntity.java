package com.crystaelix.simurail.content.probe_reader;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import com.crystaelix.simurail.api.bogey.BogeyLinkData;
import com.crystaelix.simurail.api.bogey.BogeyLinkable;
import com.crystaelix.simurail.api.util.SchematicContextUtil;
import com.crystaelix.simurail.compat.SimurailCompat;
import com.crystaelix.simurail.compat.computercraft.SimurailComputerCraftProxy;
import com.crystaelix.simurail.config.SimurailConfig;
import com.crystaelix.simurail.content.SimurailBlockEntities;
import com.crystaelix.simurail.content.SimurailDataComponents;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyBlockEntity;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyProbeData;
import com.google.common.base.Predicates;
import com.simibubi.create.compat.computercraft.AbstractComputerBehaviour;
import com.simibubi.create.content.equipment.clipboard.ClipboardCloneable;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dan200.computercraft.api.peripheral.PeripheralCapability;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.createmod.catnip.data.Glob;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ProbeReaderBlockEntity extends SmartBlockEntity implements MenuProvider, BogeyLinkable, ClipboardCloneable {

	public static final Component NAME = Component.translatable("block.simurail.probe_reader");

	protected final ProbeReaderOptions options = new ProbeReaderOptions();
	protected AbstractComputerBehaviour computerBehaviour;

	private BlockPos targetPos;
	private UUID targetSubLevelID;
	protected boolean targetFront;

	protected String lastFilter = "";
	protected Predicate<String> matcher = Predicates.alwaysTrue();

	protected int signal;

	public ProbeReaderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		SimurailCompat.COMPUTERCRAFT.ifLoaded(() -> () -> {
			event.registerBlockEntity(
					PeripheralCapability.get(),
					SimurailBlockEntities.PROBE_READER.get(),
					(be, context) -> be.computerBehaviour.getPeripheralCapability());
		});
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(computerBehaviour = SimurailComputerCraftProxy.behaviour(this));
	}

	@Override
	public Component getDisplayName() {
		return NAME;
	}

	public ProbeReaderOptions getOptions() {
		return options;
	}

	public void setOptions(ProbeReaderOptions options) {
		this.options.set(options);
	}

	@Override
	public void tick() {
		super.tick();
		if(level.isClientSide()) {
			return;
		}
		if(!lastFilter.equals(options.getFilter())) {
			lastFilter = options.getFilter();
			matcher = lastFilter.isBlank() ? Predicates.alwaysTrue() : Pattern.compile(Glob.toRegexPattern(lastFilter, "")).asMatchPredicate();
		}
		int lastSignal = signal;
		signal = calculateSignal();
		BlockState state = getBlockState();
		if(signal > 0 != state.getValue(BlockStateProperties.POWERED)) {
			level.setBlockAndUpdate(getBlockPos(), state.cycle(BlockStateProperties.POWERED));
		}
		if(signal != lastSignal) {
			updateSelfAndAttached(state);
		}
	}

	protected int calculateSignal() {
		if(targetPos == null) {
			return 0;
		}
		double range = SimurailConfig.server().blocks.probeReaderRange.get();
		double distSq = Sable.HELPER.distanceSquaredWithSubLevels(level, getBlockPos().getCenter(), getTargetPos().getCenter());
		if(level.isLoaded(targetPos) && level.getBlockEntity(targetPos) instanceof PhysicsBogeyBlockEntity bogey) {
			if(distSq > range * range) {
				bogey.removeLink(getBlockPos());
				return 0;
			}
			bogey.addLink(getBlockPos());
			PhysicsBogeyProbeData probeData = bogey.getAxle(targetFront).getProbeData();
			switch(options.mode) {
			case OCCUPIED_SIGNAL -> {
				PhysicsBogeyProbeData.SignalData data = probeData.getOccupiedSignalData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || data.names.stream().anyMatch(matcher))) {
					return distanceToSignal(data.distance);
				}
			}
			case ALIGNED_SIGNAL -> {
				PhysicsBogeyProbeData.SignalData data = probeData.getAlignedSignalData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || data.names.stream().anyMatch(matcher))) {
					return distanceToSignal(data.distance);
				}
			}
			case OPPOSITE_SIGNAL -> {
				PhysicsBogeyProbeData.SignalData data = probeData.getOppositeSignalData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || data.names.stream().anyMatch(matcher))) {
					return distanceToSignal(data.distance);
				}
			}
			case SIGNAL -> {
				PhysicsBogeyProbeData.SignalData data = probeData.getSignalData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || data.names.stream().anyMatch(matcher))) {
					return distanceToSignal(data.distance);
				}
			}
			case UNPOWERED_STATION -> {
				PhysicsBogeyProbeData.StationData data = probeData.getUnpoweredStationData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || matcher.test(data.name))) {
					return distanceToSignal(data.distance);
				}
			}
			case POWERED_STATION -> {
				PhysicsBogeyProbeData.StationData data = probeData.getPoweredStationData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || matcher.test(data.name))) {
					return distanceToSignal(data.distance);
				}
			}
			case STATION -> {
				PhysicsBogeyProbeData.StationData data = probeData.getStationData();
				if(data != null && data.distance >= 0 && (lastFilter.isBlank() || matcher.test(data.name))) {
					return distanceToSignal(data.distance);
				}
			}
			case DISCONTINUITY -> {
				PhysicsBogeyProbeData.DiscontinuityData data = probeData.getDiscontinuityData();
				if(data != null && data.distance >= 0) {
					return distanceToSignal(data.distance);
				}
			}
			case null, default -> {}
			}
		}
		return 0;
	}

	protected int distanceToSignal(double distance) {
		if(distance > options.getMaxDistance()) {
			return 0;
		}
		if(distance < options.getMinDistance()) {
			return 15;
		}
		if(options.getMinDistance() == options.getMaxDistance()) {
			return 15;
		}
		double strength = Math.clamp((options.getMaxDistance() - distance) / (options.getMaxDistance() - options.getMinDistance()), 0, 1);
		return Mth.ceil(strength * 15);
	}

	public int getSignal() {
		return signal;
	}

	public void updateSelfAndAttached(BlockState state) {
		Direction attachedFace = state.getValue(BlockStateProperties.FACING).getOpposite();
		BlockPos attachedPos = getBlockPos().relative(attachedFace);
		level.blockUpdated(getBlockPos(), level.getBlockState(getBlockPos()).getBlock());
		level.blockUpdated(attachedPos, level.getBlockState(attachedPos).getBlock());
	}

	public BlockPos getTargetPos() {
		return targetPos;
	}

	@Override
	public void setTargetPos(BlockPos targetPos) {
		this.targetPos = targetPos;
		if(targetPos != null) {
			SubLevel targetSubLevel = Sable.HELPER.getContaining(level, targetPos);
			targetSubLevelID = targetSubLevel == null ? null : targetSubLevel.getUniqueId();
		}
		else {
			targetSubLevelID = null;
		}
		setChanged();
		sendData();
	}

	public boolean getTargetFront() {
		return targetFront;
	}

	public void setTargetFront(boolean targetFront) {
		this.targetFront = targetFront;
		setChanged();
		sendData();
	}

	@Override
	public ProbeReaderMenu createMenu(int windowId, Inventory inv, Player player) {
		return new ProbeReaderMenu(windowId, this);
	}

	@Override
	protected void applyImplicitComponents(DataComponentInput componentInput) {
		BogeyLinkData data = componentInput.get(SimurailDataComponents.BOGEY_LINK_DATA);
		if(data != null) {
			setTargetPos(data.position());
			if(level.getBlockEntity(data.position()) instanceof PhysicsBogeyBlockEntity bogey) {
				targetFront = data.direction() != bogey.getFacing().getOpposite();
			}
			else {
				targetFront = true;
			}
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		computerBehaviour.removePeripheral();
		if(!level.isClientSide() && targetPos != null && level.isLoaded(targetPos) && level.getBlockEntity(targetPos) instanceof PhysicsBogeyBlockEntity bogey) {
			bogey.removeLink(getBlockPos());
		}
	}

	@Override
	public void remove() {
		super.remove();
		updateSelfAndAttached(getBlockState());
	}

	@Override
	public String getClipboardKey() {
		return "simurail:probe_reader";
	}

	@Override
	public boolean writeToClipboard(HolderLookup.Provider registries, CompoundTag tag, Direction side) {
		tag.put("options", options.write());
		return true;
	}

	@Override
	public boolean readFromClipboard(HolderLookup.Provider registries, CompoundTag tag, Player player, Direction side, boolean simulate) {
		if(!simulate) {
			options.read(tag.getCompound("options"));
		}
		return true;
	}

	@Override
	protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.write(tag, registries, clientPacket);
		tag.put("options", options.write());
		if(targetPos != null) {
			Pair<BlockPos, UUID> target = SchematicContextUtil.writeTransform(targetPos, targetSubLevelID);
			if(target.getFirst() != null) {
				tag.put("target_pos", NbtUtils.writeBlockPos(target.getFirst()));
				if(target.getSecond() != null) {
					tag.putUUID("target_id", target.getSecond());
				}
			}
		}
		tag.putBoolean("target_front", targetFront);
	}

	@Override
	public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
		super.writeSafe(tag, registries);
		tag.put("options", options.write());
	}

	@Override
	protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.read(tag, registries, clientPacket);
		options.read(tag.getCompound("options"));
		Pair<BlockPos, UUID> target = SchematicContextUtil.readTransform(
				NbtUtils.readBlockPos(tag, "target_pos").orElse(null),
				tag.hasUUID("target_id") ? tag.getUUID("target_id") : null);
		targetPos = target.getFirst();
		targetSubLevelID = target.getSecond();
		targetFront = tag.getBoolean("target_front");
	}
}
