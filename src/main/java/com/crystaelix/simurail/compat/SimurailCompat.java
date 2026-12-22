package com.crystaelix.simurail.compat;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import com.crystaelix.simurail.Simurail;

import net.neoforged.fml.loading.LoadingModList;

public enum SimurailCompat {
	COMPUTERCRAFT("computercraft"),
	ELECTROENERGETICS("electroenergetics"),
	BLOCKSBOGIES("create_bb"),
	IMMERSIVEPORTALS("imm_ptl"),
	IPAERONAUTICS("ip_aeronautics"),
	IPREVAMPED("immersive_portals_revamped"),
	LOCONAUTICS("loconautics"),
	OFFROAD("offroad"),
	RAILWAYS(() -> isClassLoaded("com.railwayteam.railways.Railways")),
	POCKET(() -> isClassLoaded("com.misterblusky9.pocket.PocketSized")),
	PYM("pym"),
	RANDOMIZEFILTERS("createrandomizefilters"),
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
