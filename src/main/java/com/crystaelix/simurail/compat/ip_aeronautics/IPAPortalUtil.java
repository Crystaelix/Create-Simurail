package com.crystaelix.simurail.compat.ip_aeronautics;

import org.joml.Vector3d;
import org.joml.Vector3dc;

import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.util.SableNBTUtils;
import iprevamped.api.IPPortalViewersAPI;
import iprevamped.api.PortalMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class IPAPortalUtil {

	public static Vector3d mapPoint(Vector3dc pos, PortalMap map) {
		return JOMLConversion.toJOML(map.mapPoint(JOMLConversion.toMojang(pos)));
	}

	public static Vector3d unmapPoint(Vector3dc pos, PortalMap map) {
		return JOMLConversion.toJOML(map.unmapPoint(JOMLConversion.toMojang(pos)));
	}

	public static Vector3d mapDirection(Vector3dc dir, PortalMap map) {
		return JOMLConversion.toJOML(map.mapDirection(JOMLConversion.toMojang(dir)));
	}

	public static Vector3d unmapDirection(Vector3dc dir, PortalMap map) {
		return JOMLConversion.toJOML(map.unmapDirection(JOMLConversion.toMojang(dir)));
	}

	public static void sendToPlayersSeeing(ServerLevel level, BlockPos pos, CustomPacketPayload payload) {
		IPPortalViewersAPI.send(level, pos, payload);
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

	public static CompoundTag writeMap(PortalMap map) {
		CompoundTag tag = new CompoundTag();
		tag.put("origin", writeVec3(map.origin()));
		tag.put("dest", writeVec3(map.dest()));
		tag.put("rotation", SableNBTUtils.writeQuaternion(map.rotation()));
		tag.putDouble("scale", map.scale());
		return tag;
	}

	public static PortalMap readMap(CompoundTag tag) {
		// Segments saved before the scale was: their portals were unscaled
		double scale = tag.contains("scale", Tag.TAG_DOUBLE) ? tag.getDouble("scale") : 1;
		return PortalMap.of(
				readVec3(tag.getCompound("origin")),
				readVec3(tag.getCompound("dest")),
				SableNBTUtils.readQuaternion(tag.getCompound("rotation")),
				scale);
	}
}
