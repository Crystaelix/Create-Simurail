package com.crystaelix.simurail.compat.ip_aeronautics;

import java.util.Objects;
import java.util.Set;

import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import com.crystaelix.simurail.api.math.SimurailMath;
import com.crystaelix.simurail.api.track.TrackSegment;
import com.crystaelix.simurail.api.track.TrackSegmentFinder;
import com.crystaelix.simurail.api.track.TrackSegments;
import com.crystaelix.simurail.mixin.compat.ip_aeronautics.IPStraddleSessionAccessor;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import it.unimi.dsi.fastutil.objects.ObjectDoublePair;
import net.minecraft.world.level.Level;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalIsometry;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalSimilarity;
import qouteall.imm_ptl.core.compat.sable_straddle.IPShipScale;
import qouteall.imm_ptl.core.compat.ship_portals.IPShipPortalAnchors;

public class IPAProjectedTrackSegmentFinder implements TrackSegmentFinder {

	public static final IPAProjectedTrackSegmentFinder INSTANCE = new IPAProjectedTrackSegmentFinder();

	@Override
	public ObjectDoublePair<IPAProjectedTrackSegment> findTrackSegment(Level level, SubLevel subLevel, Vector3dc globalPos, Vector3dc globalDir, Vector3dc globalVert, boolean inverted, Set<TrackType> validTypes) {
		IPStraddleSessionAccessor session = IPAPortalUtil.getStraddleSession(level, subLevel, globalPos);
		if(session == null) {
			return null;
		}

		Level dstLevel = session.simurail$dstLevel();
		Vector3d dstGlobalPos = new Vector3d(globalPos);
		Vector3d dstGlobalDir = new Vector3d(globalDir);
		Vector3d dstGlobalVert = new Vector3d(globalVert);

		IPPortalSimilarity map = session.simurail$map();
		IPAPortalUtil.transformPosition(dstGlobalPos, map, dstGlobalPos);
		IPAPortalUtil.transformNormal(dstGlobalDir, map, dstGlobalDir);
		IPAPortalUtil.transformNormal(dstGlobalVert, map, dstGlobalVert);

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
		IPShipPortalAnchors.Mount mount = session.simurail$mount();

		if(dstSubLevel != (mount == null ? null : mount.destination())) {
			return null;
		}

		if(mount != null) {
			if(mount.destination() != null) {
				Pose3dc pose = mount.destination().logicalPose();
				map = new IPPortalSimilarity(
						new IPPortalIsometry(
								map.origin(),
								pose.transformPositionInverse(map.dest()),
								pose.orientation().conjugate(new Quaterniond()).mul(map.rotation())),
						map.scale() / IPShipScale.of(pose));
			}
			if(mount.source() != null) {
				Pose3dc pose = mount.source().logicalPose();
				map = new IPPortalSimilarity(
						new IPPortalIsometry(
								pose.transformPositionInverse(map.origin()),
								map.dest(),
								map.rotation().mul(pose.orientation(), new Quaterniond())),
						IPShipScale.of(pose) / map.scale());
			}
		}

		return ObjectDoublePair.of(new IPAProjectedTrackSegment(dstLevel.dimension(), map, dstSegment.first()), dstSegment.secondDouble());
	}
}
