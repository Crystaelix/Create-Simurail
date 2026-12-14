package com.crystaelix.simurail.compat.ip_aeronautics;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.joml.Vector3dc;

import com.crystaelix.simurail.api.math.SimurailMath;
import com.crystaelix.simurail.api.track.TrackSegment;
import com.crystaelix.simurail.api.track.TrackSegmentFinder;
import com.crystaelix.simurail.api.track.TrackSegments;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.SubLevel;
import iprevamped.api.IPStraddleAPI;
import iprevamped.api.PortalMap;
import it.unimi.dsi.fastutil.objects.ObjectDoublePair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class IPAProjectedTrackSegmentFinder implements TrackSegmentFinder {

	public static final IPAProjectedTrackSegmentFinder INSTANCE = new IPAProjectedTrackSegmentFinder();

	@Override
	public ObjectDoublePair<IPAProjectedTrackSegment> findTrackSegment(Level level, SubLevel subLevel, Vector3dc globalPos, Vector3dc globalDir, Vector3dc globalVert, boolean inverted, Set<TrackType> validTypes) {
		if(!(level instanceof ServerLevel serverLevel)) {
			return null;
		}
		IPStraddleAPI.ShipSession session = IPStraddleAPI.sessionAt(subLevel, JOMLConversion.toMojang(globalPos));
		// Through a scaled portal the far track has another gauge, so there is nothing to ride on
		if(session == null || session.map().isScaled()) {
			return null;
		}

		Level dstLevel = serverLevel.getServer().getLevel(session.destDim());
		if(dstLevel == null) {
			return null;
		}
		PortalMap map = session.map();
		Vector3dc dstGlobalPos = IPAPortalUtil.mapPoint(globalPos, map);
		Vector3dc dstGlobalDir = IPAPortalUtil.mapDirection(globalDir, map);
		Vector3dc dstGlobalVert = IPAPortalUtil.mapDirection(globalVert, map);

		ObjectDoublePair<? extends TrackSegment> dstSegment = TrackSegments.getSegmentFinders().
				stream().
				filter(f -> f != this).
				map(f -> f.findTrackSegment(dstLevel, subLevel, dstGlobalPos, dstGlobalDir, dstGlobalVert, inverted, validTypes)).
				filter(Objects::nonNull).
				reduce((r, e) -> r.rightDouble() - e.rightDouble() > SimurailMath.EPSILON ? e : r).
				orElse(null);

		if(dstSegment == null) {
			return null;
		}

		SubLevel dstSubLevel = Sable.HELPER.getContaining(dstLevel, dstSegment.first().start());
		IPStraddleAPI.Carriers carriers = session.carriers();
		UUID dstCarrier = carriers == null ? null : carriers.destination();

		if(!Objects.equals(dstSubLevel == null ? null : dstSubLevel.getUniqueId(), dstCarrier)) {
			return null;
		}

		// Between the carriers' own spaces, so the segment stays right while they move
		if(carriers != null) {
			map = carriers.map();
		}

		return ObjectDoublePair.of(new IPAProjectedTrackSegment(dstLevel.dimension(), map, dstSegment.first()), dstSegment.secondDouble());
	}
}
