package com.crystaelix.simurail.content.bogey;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.crystaelix.simurail.api.signal.SignalNameRegistry;
import com.crystaelix.simurail.extension.SignalEdgeGroupExtension;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;
import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import com.simibubi.create.content.trains.station.GlobalStation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PhysicsBogeyProbeData {

	protected final PhysicsBogeyBlockEntity bogey;

	protected List<PointData<?>> points = List.of();

	public PhysicsBogeyProbeData(PhysicsBogeyBlockEntity bogey) {
		this.bogey = bogey;
	}

	public Level getLevel(ResourceKey<Level> dim) {
		return ((ServerLevel)bogey.getLevel()).getServer().getLevel(dim);
	}

	protected void setPoints(List<PointData<?>> points) {
		this.points = points;
	}

	public List<PointData<?>> getPoints() {
		return Collections.unmodifiableList(points);
	}

	public StationData getStationData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof StationData station && station.primary) {
				return station;
			}
		}
		return null;
	}

	public StationData getUnpoweredStationData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof StationData station && station.primary && !station.powered) {
				return station;
			}
		}
		return null;
	}

	public StationData getPoweredStationData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof StationData station && station.primary && station.powered) {
				return station;
			}
		}
		return null;
	}

	public SignalData getSignalData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof SignalData signal) {
				return signal;
			}
		}
		return null;
	}

	public SignalData getOccupiedSignalData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof SignalData signal) {
				if(signal.occupied) {
					return signal;
				}
				// Don't occupied an occupied signal after an opposite one
				if(!signal.aligned) {
					return signal;
				}
			}
		}
		return null;
	}

	public SignalData getAlignedSignalData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof SignalData signal) {
				// Don't return an aligned signal after an opposite one
				return signal.aligned ? signal : null;
			}
		}
		return null;
	}

	public SignalData getOppositeSignalData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof SignalData signal && !signal.aligned) {
				return signal;
			}
		}
		return null;
	}

	public DiscontinuityData getDiscontinuityData() {
		List<PointData<?>> points = this.points;
		for(PointData<?> point : points) {
			if(point instanceof DiscontinuityData discontinuity) {
				return discontinuity;
			}
		}
		return null;
	}

	protected List<String> getSignalNames(SignalBoundary signal, TrackNode side) {
		Set<BlockPos> signalBlocks = signal.blockEntities.get(signal.isPrimary(side)).keySet();
		Level level = getLevel(side.getLocation().dimension);
		return signalBlocks.stream().
				flatMap(pos -> Direction.stream().flatMap(dir -> {
					BlockPos relative = pos.relative(dir);
					BlockState state = level.getBlockState(relative);
					return SignalNameRegistry.getExtractors().stream().flatMap(e -> e.getSignalNames(state, level, relative, dir));
				})).
				filter(s -> !s.isBlank()).
				toList();
	}

	public sealed class PointData<T extends TrackEdgePoint> permits StationData, SignalData, DiscontinuityData {

		public final T edgePoint;
		public final TrackNode side;
		public final Vec3 pos;
		public final double distance;

		public final ResourceLocation type;
		public final UUID id;
		public final boolean primary;
		public final boolean aligned;

		public PointData(T edgePoint, TrackNode side, Vec3 pos, double distance) {
			this.edgePoint = edgePoint;
			this.side = side;
			this.pos = pos;
			this.distance = distance;
			type = edgePoint == null ? null : edgePoint.getType().getId();
			id = edgePoint == null ? null : edgePoint.id;
			primary = edgePoint != null && edgePoint.isPrimary(side);
			aligned = edgePoint != null && edgePoint.canNavigateVia(side);
		}

		public Map<String, Object> toPeripheralMap() {
			Map<String, Object> map = new LinkedHashMap<>();
			map.put("distance", distance);
			map.put("pos", List.of(pos.x, pos.y, pos.z));
			if(edgePoint != null) {
				map.put("type", type.toString());
				map.put("id", id.toString());
				map.put("primary", primary);
				map.put("aligned", aligned);
			}
			return map;
		}
	}

	public final class StationData extends PointData<GlobalStation> {

		public final String name;
		public final BlockPos blockPos;
		public final boolean powered;

		public StationData(GlobalStation edgePoint, TrackNode side, Vec3 pos, double distance) {
			super(Objects.requireNonNull(edgePoint), side, pos, distance);
			name = edgePoint.name;
			blockPos = edgePoint.blockEntityPos;
			powered = getLevel(side.getLocation().dimension).hasNeighborSignal(blockPos);
		}

		@Override
		public Map<String, Object> toPeripheralMap() {
			Map<String, Object> map = super.toPeripheralMap();
			map.put("name", name);
			map.put("blockPos", List.of(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
			map.put("powered", powered);
			return map;
		}
	}

	public final class SignalData extends PointData<SignalBoundary> {

		public final List<String> names;
		public final boolean bidirectional;
		public final boolean occupied;
		public final boolean forced;

		public SignalData(SignalBoundary edgePoint, TrackNode side, Vec3 pos, double distance) {
			super(Objects.requireNonNull(edgePoint), side, pos, distance);
			names = getSignalNames(edgePoint, side);
			bidirectional = edgePoint.blockEntities.both(ps -> !ps.isEmpty());
			forced = edgePoint.isForcedRed(side);
			SignalEdgeGroup edgeGroup = Create.RAILWAYS.signalEdgeGroups.get(edgePoint.getGroup(side));
			occupied = forced || edgeGroup != null && ((SignalEdgeGroupExtension)edgeGroup).simurail$isOccupiedUnless(bogey.group);
		}

		@Override
		public Map<String, Object> toPeripheralMap() {
			Map<String, Object> map = super.toPeripheralMap();
			map.put("names", names);
			map.put("bidirectional", bidirectional);
			map.put("forced", forced);
			map.put("occupied", occupied);
			return map;
		}
	}

	public final class DiscontinuityData extends PointData<TrackEdgePoint> {

		public final boolean portal;

		public DiscontinuityData(TrackEdgePoint edgePoint, TrackNode side, Vec3 pos, double distance, boolean portal) {
			super(edgePoint, side, pos, distance);
			this.portal = portal;
		}

		@Override
		public Map<String, Object> toPeripheralMap() {
			Map<String, Object> map = super.toPeripheralMap();
			map.put("portal", portal);
			return map;
		}
	}
}
