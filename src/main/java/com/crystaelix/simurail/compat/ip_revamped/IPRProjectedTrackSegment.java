package com.crystaelix.simurail.compat.ip_revamped;

import java.util.Objects;

import com.crystaelix.simurail.api.track.TrackSegment;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;

import iprevamped.api.PortalMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalSimilarity;

public final class IPRProjectedTrackSegment extends TrackSegment {

	final PortalMap map;
	final TrackSegment segment;

	public IPRProjectedTrackSegment(ResourceKey<Level> dimension, PortalMap map, TrackSegment segment) {
		super(dimension,
				IPRPortalUtil.transformPositionInverse(segment.start(), map),
				IPRPortalUtil.transformPositionInverse(segment.end(), map),
				IPRPortalUtil.transformNormalInverse(segment.normal(), map),
				segment.material());
		this.map = map;
		this.segment = segment;
	}

	@Override
	public String type() {
		return "ipa_projected";
	}

	@Override
	public IPRProjectedTrackSegment reverse() {
		return new IPRProjectedTrackSegment(dimension, map, segment.reverse());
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
		return next == null ? null : new IPRProjectedTrackSegment(dimension, map, next);
	}

	@Override
	public TrackSegment next(TrackGraph graph, TrackEdge edge, boolean reverse) {
		TrackSegment next = segment.next(graph, edge, reverse);
		return next == null ? null : new IPRProjectedTrackSegment(dimension, map, next);
	}

	@Override
	public CompoundTag write(CompoundTag tag) {
		tag.put("map", IPRPortalUtil.writePortalMap(map));
		tag.put("segment", segment.write());
		return tag;
	}

	public static IPRProjectedTrackSegment read(ResourceKey<Level> dimension, CompoundTag tag) {
		CompoundTag mapTag = tag.getCompound(tag.contains("map") ? "map" : "isometry");
		PortalMap map = IPRPortalUtil.readPortalMap(mapTag);
		TrackSegment segment = TrackSegment.read(tag.getCompound("segment"));
		return new IPRProjectedTrackSegment(dimension, map, segment);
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
		if(obj instanceof IPRProjectedTrackSegment other) {
			return dimension.equals(other.dimension) &&
					map.equals(other.map) &&
					segment.equals(other.segment);
		}
		return false;
	}
}
