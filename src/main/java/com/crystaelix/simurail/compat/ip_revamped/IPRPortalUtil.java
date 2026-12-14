package com.crystaelix.simurail.compat.ip_revamped;

import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import dev.ryanhcode.sable.util.SableNBTUtils;
import iprevamped.api.IPPortalViewersAPI;
import iprevamped.api.PortalMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class IPRPortalUtil {

	public static Vector3d transformPosition(Vector3dc pos, PortalMap map, Vector3d dest) {
		Vec3 src = map.origin();
		Vec3 dst = map.dest();
		Quaterniondc rot = map.rotation();
		return rot.transform(pos.sub(src.x, src.y, src.z, dest)).mul(map.scale()).add(dst.x, dst.y, dst.z);
	}

	public static Vector3d transformPosition(Vector3dc pos, PortalMap map) {
		return transformPosition(pos, map, new Vector3d());
	}

	public static Vector3d transformPositionInverse(Vector3dc pos, PortalMap map, Vector3d dest) {
		Vec3 src = map.origin();
		Vec3 dst = map.dest();
		Quaterniondc rot = map.rotation();
		return rot.transformInverse(pos.sub(dst.x, dst.y, dst.z, dest)).div(map.scale()).add(src.x, src.y, src.z);
	}

	public static Vector3d transformPositionInverse(Vector3dc pos, PortalMap map) {
		return transformPositionInverse(pos, map, new Vector3d());
	}

	public static Vector3d transformNormal(Vector3dc normal, PortalMap map, Vector3d dest) {
		return map.rotation().transform(normal, dest);
	}

	public static Vector3d transformNormal(Vector3dc pos, PortalMap map) {
		return transformNormal(pos, map, new Vector3d());
	}

	public static Vector3d transformNormalInverse(Vector3dc normal, PortalMap map, Vector3d dest) {
		return map.rotation().transformInverse(normal, dest);
	}

	public static Vector3d transformNormalInverse(Vector3dc pos, PortalMap map) {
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

	public static CompoundTag writePortalMap(PortalMap map) {
		CompoundTag tag = new CompoundTag();
		tag.put("origin", writeVec3(map.origin()));
		tag.put("dest", writeVec3(map.dest()));
		tag.put("rotation", SableNBTUtils.writeQuaternion(map.rotation()));
		tag.putDouble("scale", map.scale());
		return tag;
	}

	public static PortalMap readPortalMap(CompoundTag tag) {
		return PortalMap.of(
				readVec3(tag.getCompound("origin")),
				readVec3(tag.getCompound("dest")),
				SableNBTUtils.readQuaternion(tag.getCompound("rotation")),
				tag.contains("scale") ? tag.getDouble("scale") : 1);
	}

	public static void sendToPlayersSeeing(ServerLevel level, BlockPos pos, CustomPacketPayload payload) {
		IPPortalViewersAPI.send(level, pos, payload);
	}
}
