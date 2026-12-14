package com.crystaelix.simurail.compat.ip_aeronautics;

import java.util.Objects;

import com.crystaelix.simurail.api.track.TrackSegment;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalIsometry;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalSimilarity;

public final class IPAProjectedTrackSegment extends TrackSegment {

	final IPPortalSimilarity map;
	final TrackSegment segment;

	public IPAProjectedTrackSegment(ResourceKey<Level> dimension, IPPortalSimilarity map, TrackSegment segment) {
		super(dimension,
				IPAPortalUtil.transformPositionInverse(segment.start(), map),
				IPAPortalUtil.transformPositionInverse(segment.end(), map),
				IPAPortalUtil.transformNormalInverse(segment.normal(), map),
				segment.material());
		this.map = map;
		this.segment = segment;
	}

	@Override
	public String type() {
		return "ipa_projected";
	}

	@Override
	public IPAProjectedTrackSegment reverse() {
		return new IPAProjectedTrackSegment(dimension, map, segment.reverse());
	}

	@Override
	public TrackNodeLocation edgeStart() {
		return segment.edgeStart();
	}

	@Override
	public TrackNodeLocation edgeEnd() {
		return segment.edgeEnd();
	}

	@Override
	public TrackEdge graphEdge(TrackGraph graph) {
		return segment.graphEdge(graph);
	}

	@Override
	public TrackSegment next(boolean reverse) {
		TrackSegment next = segment.next(reverse);
		return next == null ? null : new IPAProjectedTrackSegment(dimension, map, next);
	}

	@Override
	public TrackSegment next(TrackGraph graph, TrackEdge edge, boolean reverse) {
		TrackSegment next = segment.next(graph, edge, reverse);
		return next == null ? null : new IPAProjectedTrackSegment(dimension, map, next);
	}

	@Override
	public CompoundTag write(CompoundTag tag) {
		tag.put("map", IPAPortalUtil.writePortalMap(map));
		tag.put("segment", segment.write());
		return tag;
	}

	public static IPAProjectedTrackSegment read(ResourceKey<Level> dimension, CompoundTag tag) {
		CompoundTag mapTag = tag.getCompound(tag.contains("map") ? "map" : "isometry");
		IPPortalSimilarity map = IPAPortalUtil.readPortalMap(mapTag);
		TrackSegment segment = TrackSegment.read(tag.getCompound("segment"));
		return new IPAProjectedTrackSegment(dimension, map, segment);
	}

	@Override
	public int hashCode() {
		return Objects.hash(dimension, map, segment);
	}

	@Override
	public boolean equals(Object obj) {
		if(this == obj) {
			return true;
		}
		if(obj instanceof IPAProjectedTrackSegment other) {
			return dimension.equals(other.dimension) &&
					map.equals(other.map) &&
					segment.equals(other.segment);
		}
		return false;
	}
}
