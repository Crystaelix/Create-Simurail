package com.crystaelix.simurail.compat;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import com.crystaelix.simurail.Simurail;
import com.crystaelix.simurail.compat.ip_aeronautics.IPAPortalUtil;

import foundry.veil.api.network.VeilPacketManager;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.loading.LoadingModList;

public enum SimurailCompat {
	COMPUTERCRAFT("computercraft"),
	ELECTROENERGETICS("electroenergetics"),
	BLOCKSBOGIES("create_bb"),
	IMMERSIVEPORTALS("imm_ptl"),
	IPREVAMPED("immersive_portals_revamped"),
	LOCONAUTICS("loconautics"),
	OFFROAD("offroad"),
	RAILWAYS(() -> isClassLoaded("com.railwayteam.railways.Railways")),
	POCKET(() -> isClassLoaded("com.misterblusky9.pocket.PocketSized")),
	PYM("pym"),
	;

	public final BooleanSupplier isLoaded;

	SimurailCompat(BooleanSupplier isLoaded) {
		this.isLoaded = isLoaded;
	}

	SimurailCompat(String modId) {
		this(() -> LoadingModList.get().getModFileById(modId) != null);
	}

	public boolean isLoaded() {
		return isLoaded.getAsBoolean();
	}

	public void ifLoaded(Supplier<Runnable> toExecute) {
		if(isLoaded()) {
			toExecute.get().run();
		}
	}

	// Players who see the block through a portal from another dimension don't track its chunk
	public static void sendToPlayersTracking(BlockEntity blockEntity, CustomPacketPayload payload) {
		if(IPREVAMPED.isLoaded() && blockEntity.getLevel() instanceof ServerLevel level) {
			IPAPortalUtil.sendToPlayersSeeing(level, blockEntity.getBlockPos(), payload);
		}
		else {
			VeilPacketManager.tracking(blockEntity).sendPacket(payload);
		}
	}

	public static boolean isClassLoaded(String className) {
		try {
			Class.forName(className, false, Simurail.class.getClassLoader());
			return true;
		}
		catch(ClassNotFoundException e) {
			return false;
		}
	}
}
