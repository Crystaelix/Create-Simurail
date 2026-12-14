package com.crystaelix.simurail.compat.ip_aeronautics;

import java.util.Set;

import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import com.crystaelix.simurail.api.math.Frame3d;
import com.crystaelix.simurail.mixin.compat.ip_aeronautics.IPStraddleSessionAccessor;

import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.util.SableNBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalIsometry;
import qouteall.imm_ptl.core.compat.sable_straddle.IPPortalSimilarity;
import qouteall.imm_ptl.core.portal.Portal;

public class IPAPortalUtil {

	public static IPStraddleSessionAccessor getStraddleSession(Level srcLevel, SubLevel subLevel, Vector3dc globalPos) {
		Set<IPStraddleSessionAccessor> sessions = IPStraddleSessionCache.getSessions(subLevel);
		if(sessions.isEmpty()) {
			return null;
		}
		Frame3d portalFrame = new Frame3d();
		Vector3d portalDelta = new Vector3d();
		for(IPStraddleSessionAccessor session : sessions) {
			if(session.simurail$srcLevel() != srcLevel) {
				continue;
			}
			Portal portal = session.simurail$portal();
			JOMLConversion.toJOML(portal.getNormal(), portalFrame.direction);
			JOMLConversion.toJOML(portal.getAxisW(), portalFrame.lateral);
			JOMLConversion.toJOML(portal.getAxisH(), portalFrame.vertical);
			JOMLConversion.toJOML(portal.getOriginPos(), portalFrame.position);
			globalPos.sub(portalFrame.position, portalDelta);
			if(portalDelta.dot(portalFrame.direction) > 0) {
				continue;
			}
			// Multiple straddle unimplemented
			return session;
		}
		return null;
	}

	public static Vector3d transformPosition(Vector3dc pos, IPPortalSimilarity map, Vector3d dest) {
		Vec3 src = map.origin();
		Vec3 dst = map.dest();
		Quaterniondc rot = map.rotation();
		return rot.transform(pos.sub(src.x, src.y, src.z, dest)).mul(map.scale()).add(dst.x, dst.y, dst.z);
	}

	public static Vector3d transformPosition(Vector3dc pos, IPPortalSimilarity map) {
		return transformPosition(pos, map, new Vector3d());
	}

	public static Vector3d transformPositionInverse(Vector3dc pos, IPPortalSimilarity map, Vector3d dest) {
		Vec3 src = map.origin();
		Vec3 dst = map.dest();
		Quaterniondc rot = map.rotation();
		return rot.transformInverse(pos.sub(dst.x, dst.y, dst.z, dest)).div(map.scale()).add(src.x, src.y, src.z);
	}

	public static Vector3d transformPositionInverse(Vector3dc pos, IPPortalSimilarity map) {
		return transformPositionInverse(pos, map, new Vector3d());
	}

	public static Vector3d transformNormal(Vector3dc normal, IPPortalSimilarity map, Vector3d dest) {
		return map.rotation().transform(normal, dest);
	}

	public static Vector3d transformNormal(Vector3dc pos, IPPortalSimilarity map) {
		return transformNormal(pos, map, new Vector3d());
	}

	public static Vector3d transformNormalInverse(Vector3dc normal, IPPortalSimilarity map, Vector3d dest) {
		return map.rotation().transformInverse(normal, dest);
	}

	public static Vector3d transformNormalInverse(Vector3dc pos, IPPortalSimilarity map) {
		return transformNormalInverse(pos, map, new Vector3d());
	}

	public static CompoundTag writeVec3(Vec3 v) {
		CompoundTag tag = new CompoundTag();
		tag.putDouble("x", v.x);
		tag.putDouble("y", v.y);
		tag.putDouble("z", v.z);
		return tag;
	}

	public static Vec3 readVec3(CompoundTag tag) {
		return new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));
	}

	public static CompoundTag writePortalMap(IPPortalSimilarity map) {
		CompoundTag tag = new CompoundTag();
		tag.put("origin", writeVec3(map.origin()));
		tag.put("dest", writeVec3(map.dest()));
		tag.put("rotation", SableNBTUtils.writeQuaternion(map.rotation()));
		tag.putDouble("scale", map.scale());
		return tag;
	}

	public static IPPortalSimilarity readPortalMap(CompoundTag tag) {
		return new IPPortalSimilarity(
				new IPPortalIsometry(
						readVec3(tag.getCompound("origin")),
						readVec3(tag.getCompound("dest")),
						SableNBTUtils.readQuaternion(tag.getCompound("rotation"))),
				tag.contains("scale") ? tag.getDouble("scale") : 1);
	}
}
