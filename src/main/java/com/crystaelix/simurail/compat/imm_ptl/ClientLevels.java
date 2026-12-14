package com.crystaelix.simurail.compat.imm_ptl;

import com.crystaelix.simurail.compat.SimurailCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import qouteall.imm_ptl.core.ClientWorldLoader;

public class ClientLevels {

	// The level a packet is about: Immersive Portals switches it while handling a packet sent from another dimension,
	// while the player's own level stays theirs
	public static Level current() {
		return Minecraft.getInstance().level;
	}

	public static ClientLevel getLevel(ResourceKey<Level> dimension) {
		if(SimurailCompat.IMMERSIVEPORTALS.isLoaded()) {
			ClientLevel level = ClientWorldLoader.getOptionalWorld(dimension);
			if(level != null) {
				return level;
			}
		}
		return Minecraft.getInstance().level;
	}
}
