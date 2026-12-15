package com.crystaelix.simurail.content;

import com.crystaelix.simurail.Simurail;
import com.crystaelix.simurail.compat.SimurailCompat;
import com.crystaelix.simurail.compat.ip_revamped.IPRPortalUtil;
import com.crystaelix.simurail.content.automatic_coupler.AutomaticCouplerGangwayOptionsPacket;
import com.crystaelix.simurail.content.automatic_coupler.AutomaticCouplerOptionsPacket;
import com.crystaelix.simurail.content.automatic_coupler.copycat.CopycatAutomaticCouplerGangwayOptionsPacket;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyCurvePlacementPacket;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyOptionsPacket;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyRenderDataPacket;
import com.crystaelix.simurail.content.connector.ConnectorConnectPacket;
import com.crystaelix.simurail.content.gangway_frame.GangwayFrameOptionsPacket;
import com.crystaelix.simurail.content.physics_roller.PhysicsRollerRenderDataPacket;
import com.crystaelix.simurail.content.probe_reader.ProbeReaderOptionsPacket;
import com.crystaelix.simurail.content.remote_controller.RemoteControllerModePacket;

import foundry.veil.api.network.VeilPacketManager;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SimurailPackets {

	private static final VeilPacketManager INSTANCE = VeilPacketManager.create(Simurail.MOD_ID, "0.1");

	public static void sendToPlayersTracking(BlockEntity blockEntity, CustomPacketPayload payload) {
		if(SimurailCompat.IPREVAMPED.isLoaded() && blockEntity.getLevel() instanceof ServerLevel level) {
			IPRPortalUtil.sendToPlayersSeeing(level, blockEntity.getBlockPos(), payload);
		}
		else {
			VeilPacketManager.tracking(blockEntity).sendPacket(payload);
		}
	}

	public static void register() {
		INSTANCE.registerClientbound(PhysicsBogeyRenderDataPacket.TYPE, PhysicsBogeyRenderDataPacket.CODEC, PhysicsBogeyRenderDataPacket::handle);
		INSTANCE.registerClientbound(PhysicsRollerRenderDataPacket.TYPE, PhysicsRollerRenderDataPacket.CODEC, PhysicsRollerRenderDataPacket::handle);

		INSTANCE.registerServerbound(PhysicsBogeyOptionsPacket.TYPE, PhysicsBogeyOptionsPacket.CODEC, PhysicsBogeyOptionsPacket::handle);
		INSTANCE.registerServerbound(PhysicsBogeyCurvePlacementPacket.TYPE, PhysicsBogeyCurvePlacementPacket.CODEC, PhysicsBogeyCurvePlacementPacket::handle);
		INSTANCE.registerServerbound(AutomaticCouplerOptionsPacket.TYPE, AutomaticCouplerOptionsPacket.CODEC, AutomaticCouplerOptionsPacket::handle);
		INSTANCE.registerServerbound(AutomaticCouplerGangwayOptionsPacket.TYPE, AutomaticCouplerGangwayOptionsPacket.CODEC, AutomaticCouplerGangwayOptionsPacket::handle);
		INSTANCE.registerServerbound(CopycatAutomaticCouplerGangwayOptionsPacket.TYPE, CopycatAutomaticCouplerGangwayOptionsPacket.CODEC, CopycatAutomaticCouplerGangwayOptionsPacket::handle);
		INSTANCE.registerServerbound(GangwayFrameOptionsPacket.TYPE, GangwayFrameOptionsPacket.CODEC, GangwayFrameOptionsPacket::handle);
		INSTANCE.registerServerbound(ConnectorConnectPacket.TYPE, ConnectorConnectPacket.CODEC, ConnectorConnectPacket::handle);
		INSTANCE.registerServerbound(ProbeReaderOptionsPacket.TYPE, ProbeReaderOptionsPacket.CODEC, ProbeReaderOptionsPacket::handle);
		INSTANCE.registerServerbound(RemoteControllerModePacket.TYPE, RemoteControllerModePacket.CODEC, RemoteControllerModePacket::handle);
	}
}
