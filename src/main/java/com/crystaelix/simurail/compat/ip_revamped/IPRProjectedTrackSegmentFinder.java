package com.crystaelix.simurail.compat.ip_revamped;

import java.util.Objects;
import java.util.Set;

import org.joml.Vector3d;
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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class IPRProjectedTrackSegmentFinder implements TrackSegmentFinder {

	public static final IPRProjectedTrackSegmentFinder INSTANCE = new IPRProjectedTrackSegmentFinder();

	@Override
	public ObjectDoublePair<IPRProjectedTrackSegment> findTrackSegment(Level level, SubLevel subLevel, Vector3dc globalPos, Vector3dc globalDir, Vector3dc globalVert, boolean inverted, Set<TrackType> validTypes) {
		IPStraddleAPI.ShipSession session = IPStraddleAPI.sessionAt(subLevel, JOMLConversion.toMojang(globalPos));
		if(session == null) {
			return null;
		}

		MinecraftServer server = ((ServerLevel)level).getServer();
		Level dstLevel = server.getLevel(session.destDim());
		Vector3d dstGlobalPos = new Vector3d(globalPos);
		Vector3d dstGlobalDir = new Vector3d(globalDir);
		Vector3d dstGlobalVert = new Vector3d(globalVert);

		PortalMap map = session.map();
		IPRPortalUtil.transformPosition(dstGlobalPos, map, dstGlobalPos);
		IPRPortalUtil.transformNormal(dstGlobalDir, map, dstGlobalDir);
		IPRPortalUtil.transformNormal(dstGlobalVert, map, dstGlobalVert);

		ObjectDoublePair<? extends TrackSegment> dstSegment;

		Vector3d originalScale = new Vector3d(subLevel.logicalPose().scale());
		subLevel.logicalPose().scale().mul(map.scale());

		try {
			dstSegment = TrackSegments.getSegmentFinders().
					stream().
					filter(f -> f != this).
					map(f -> f.findTrackSegment(dstLevel, subLevel, dstGlobalPos, dstGlobalDir, dstGlobalVert, inverted, validTypes)).
					filter(Objects::nonNull).
					reduce((r, e) -> r.rightDouble() - e.rightDouble() > SimurailMath.EPSILON ? e : r).
					orElse(null);
		}
		finally {
			subLevel.logicalPose().scale().set(originalScale);
		}

		if(dstSegment == null) {
			return null;
		}

		SubLevel dstSubLevel = Sable.HELPER.getContaining(dstLevel, dstSegment.first().start());
		IPStraddleAPI.Carriers carriers = session.carriers();

		if(!Objects.equals(dstSubLevel == null ? null : dstSubLevel.getUniqueId(), carriers == null ? null : carriers.destination())) {
			return null;
		}

		if(carriers != null) {
			map = carriers.map();
		}

		return ObjectDoublePair.of(new IPRProjectedTrackSegment(dstLevel.dimension(), map, dstSegment.first()), dstSegment.secondDouble());
	}
}
