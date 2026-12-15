package com.crystaelix.simurail;

import com.crystaelix.simurail.compat.SimurailCompat;
import com.crystaelix.simurail.compat.computercraft.SimurailComputerCraftProxy;
import com.crystaelix.simurail.compat.create_bb.SimurailBlocksBogiesCompat;
import com.crystaelix.simurail.compat.electroenergetics.SimurailElectroEnergeticsCompat;
import com.crystaelix.simurail.compat.ip_aeronautics.SimurailIPAeronauticsCompat;
import com.crystaelix.simurail.compat.ip_revamped.SimurailIPRevampedCompat;
import com.crystaelix.simurail.compat.loconautics.SimurailLoconauticsCompat;
import com.crystaelix.simurail.compat.offroad.SimurailOffroadCompat;
import com.crystaelix.simurail.compat.railways.SimurailRailwaysCompat;
import com.crystaelix.simurail.config.SimurailConfig;
import com.crystaelix.simurail.content.SimurailBlockEntities;
import com.crystaelix.simurail.content.SimurailBlocks;
import com.crystaelix.simurail.content.SimurailBogeys;
import com.crystaelix.simurail.content.SimurailCouplers;
import com.crystaelix.simurail.content.SimurailDataComponents;
import com.crystaelix.simurail.content.SimurailDisplaySources;
import com.crystaelix.simurail.content.SimurailForceGroups;
import com.crystaelix.simurail.content.SimurailItems;
import com.crystaelix.simurail.content.SimurailMenus;
import com.crystaelix.simurail.content.SimurailPackets;
import com.crystaelix.simurail.content.SimurailParticles;
import com.crystaelix.simurail.content.SimurailSignalNames;
import com.crystaelix.simurail.content.SimurailSoundEvents;
import com.crystaelix.simurail.content.SimurailTracks;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(Simurail.MOD_ID)
public class Simurail {

	public static final String MOD_ID = "simurail";
	private static final NonNullSupplier<CreateRegistrate> REGISTRATE = NonNullSupplier.
			lazy(() -> (SimulatedRegistrate)
					new SimulatedRegistrate(id(MOD_ID), MOD_ID).
					defaultCreativeTab((ResourceKey<CreativeModeTab>)null).
					setTooltipModifierFactory(item -> new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE).
							andThen(TooltipModifier.mapNull(KineticStats.create(item)))));

	public Simurail(IEventBus modEventBus, ModContainer modContainer) {
		modEventBus.register(this);
		registrate().registerEventListeners(modEventBus);

		SimurailBlocks.register();
		SimurailItems.register();
		SimurailBlockEntities.register();
		SimurailMenus.register();
		SimurailDisplaySources.register();
		SimurailDataComponents.register(modEventBus);
		SimurailSoundEvents.register(modEventBus);
		SimurailForceGroups.register(modEventBus);
		SimurailParticles.register(modEventBus);
		SimurailPackets.register();

		SimurailConfig.register(modContainer);

		SimurailCompat.ELECTROENERGETICS.ifLoaded(() -> () -> SimurailElectroEnergeticsCompat.onConstruct(modEventBus));
		SimurailCompat.OFFROAD.ifLoaded(() -> () -> SimurailOffroadCompat.onConstruct());
		SimurailComputerCraftProxy.register();
	}

	@SubscribeEvent
	public void onCommonSetup(FMLCommonSetupEvent event) {
		SimurailBogeys.register();
		SimurailTracks.register();
		SimurailCouplers.register();
		SimurailSignalNames.register();

		event.enqueueWork(() -> {
			SimurailCompat.BLOCKSBOGIES.ifLoaded(() -> () -> SimurailBlocksBogiesCompat.onCommonSetupLate());
			SimurailCompat.RAILWAYS.ifLoaded(() -> () -> SimurailRailwaysCompat.onCommonSetupLate());
			SimurailCompat.IPAERONAUTICS.ifLoaded(() -> () -> SimurailIPAeronauticsCompat.onCommonSetupLate());
			SimurailCompat.IPREVAMPED.ifLoaded(() -> () -> SimurailIPRevampedCompat.onCommonSetupLate());
			SimurailCompat.OFFROAD.ifLoaded(() -> () -> SimurailOffroadCompat.onCommonSetupLate());
			SimurailCompat.LOCONAUTICS.ifLoaded(() -> () -> SimurailLoconauticsCompat.onCommonSetupLate());
		});
	}

	@SubscribeEvent
	public void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
		SimurailBlockEntities.registerCapabilities(event);
	}

	@SubscribeEvent
	public void onConfigLoad(ModConfigEvent.Loading event) {
		for(ConfigBase config : SimurailConfig.CONFIGS.values()) {
			if(config.specification == event.getConfig().getSpec()) {
				config.onLoad();
			}
		}
	}

	@SubscribeEvent
	public void onConfigReload(ModConfigEvent.Reloading event) {
		for(ConfigBase config : SimurailConfig.CONFIGS.values()) {
			if(config.specification == event.getConfig().getSpec()) {
				config.onReload();
			}
		}
	}

	public static CreateRegistrate registrate() {
		return REGISTRATE.get();
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.tryBuild(MOD_ID, path);
	}
}
