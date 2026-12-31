package com.crystaelix.simurail.compat.computercraft.peripheral;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;

import org.joml.Vector3dc;

import com.crystaelix.simurail.api.bogey.BogeySubtype;
import com.crystaelix.simurail.api.bogey.BogeyType;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyBlockEntity;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyControlMode;
import com.crystaelix.simurail.content.bogey.PhysicsBogeyProbeData;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.bogey.BogeyStyle;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class PhysicsBogeyPeripheral extends SyncedPeripheral<PhysicsBogeyBlockEntity> {

	public PhysicsBogeyPeripheral(PhysicsBogeyBlockEntity blockEntity) {
		super(blockEntity);
	}

	@Override
	public final String getType() {
		return "Simurail_PhysicsBogey";
	}

	@LuaFunction
	public final boolean isPhysicsEnabled() {
		return blockEntity.getOptions().enabled;
	}

	@LuaFunction(mainThread = true)
	public final void setPhysicsEnabled(boolean enabled) {
		blockEntity.getOptions().enabled = enabled;
		blockEntity.setChanged();
	}

	@LuaFunction
	public final boolean allowsYawOffset() {
		return blockEntity.getOptions().allowYawOffset;
	}

	@LuaFunction(mainThread = true)
	public final void setAllowYawOffset(boolean allow) {
		blockEntity.getOptions().allowYawOffset = allow;
		blockEntity.setChanged();
	}

	@LuaFunction
	public final boolean allowsPitchOffset() {
		return blockEntity.getOptions().allowPitchOffset;
	}

	@LuaFunction(mainThread = true)
	public final void setAllowPitchOffset(boolean allow) {
		blockEntity.getOptions().allowPitchOffset = allow;
		blockEntity.setChanged();
	}

	@LuaFunction
	public final boolean allowsVerticalOffset() {
		return blockEntity.getOptions().allowVerticalOffset;
	}

	@LuaFunction(mainThread = true)
	public final void setAllowVerticalOffset(boolean allow) {
		blockEntity.getOptions().allowVerticalOffset = allow;
		blockEntity.setChanged();
	}

	@LuaFunction
	public final boolean allowsLateralOffset() {
		return blockEntity.getOptions().allowLateralOffset;
	}

	@LuaFunction(mainThread = true)
	public final void setAllowLateralOffset(boolean allow) {
		blockEntity.getOptions().allowLateralOffset = allow;
		blockEntity.setChanged();
	}

	@LuaFunction
	public final boolean allowsVerticalMovement() {
		return blockEntity.getOptions().allowVerticalMovement;
	}

	@LuaFunction(mainThread = true)
	public final void setAllowVerticalMovement(boolean allow) {
		blockEntity.getOptions().allowVerticalMovement = allow;
		blockEntity.setChanged();
	}

	@LuaFunction
	public final double getAxleOffset() {
		return blockEntity.getOptions().getAxleOffset();
	}

	@LuaFunction(mainThread = true)
	public final void setAxleOffset(double axleOffset) {
		blockEntity.getOptions().setAxleOffset((float)axleOffset);
		blockEntity.resetOffset();
		blockEntity.setChanged();
		blockEntity.sendData();
	}

	@LuaFunction
	public final double getMaxStress() {
		return blockEntity.isUnpowered() ? 0 : blockEntity.getOptions().getStress();
	}

	@LuaFunction(mainThread = true)
	public final void setMaxStress(double stress) {
		if(!blockEntity.isUnpowered()) {
			blockEntity.getOptions().setStress((float)stress);
			blockEntity.setChanged();
		}
	}

	@LuaFunction
	public final double getTiltStrength() {
		return blockEntity.getOptions().getTiltStrength();
	}

	@LuaFunction(mainThread = true)
	public final void setTiltStrength(double tiltStrength) {
		blockEntity.getOptions().setTiltStrength((float)tiltStrength);
		blockEntity.setChanged();
	}

	@LuaFunction
	public final double getProbeDistance() {
		return blockEntity.getOptions().getProbeDistance();
	}

	@LuaFunction(mainThread = true)
	public final void setProbeDistance(double probeDistance) {
		blockEntity.getOptions().setProbeDistance((float)probeDistance);
		blockEntity.setChanged();
	}

	@LuaFunction
	public final int getControlMode() {
		if(blockEntity.isUnpowered()) {
			return blockEntity.getOptions().controlMode.unpoweredId();
		}
		else {
			return blockEntity.getOptions().controlMode.ordinal();
		}
	}

	@LuaFunction(mainThread = true)
	public final void setControlMode(int mode) {
		if(blockEntity.isUnpowered()) {
			blockEntity.getOptions().controlMode = PhysicsBogeyControlMode.BY_ID_UNPOWERED.apply(mode);
		}
		else {
			blockEntity.getOptions().controlMode = PhysicsBogeyControlMode.BY_ID.apply(mode);
		}
		blockEntity.setChanged();
	}

	@LuaFunction
	public final String[] getBogeyType() {
		BogeySubtype type = blockEntity.getOptions().type;
		return new String[] {
				type.style().id.toString(),
				type.size().id().toString(),
				type.extra().toString(),
		};
	}

	@LuaFunction(mainThread = true)
	public final void setBogeyType(String style, Optional<String> size, Optional<String> extra) throws LuaException {
		BogeyStyle bStyle = AllBogeyStyles.BOGEY_STYLES.get(ResourceLocation.parse(style));
		if(bStyle == null) {
			throw new LuaException("unknown bogey style " + style);
		}
		BogeySize bSize;
		if(size.isPresent()) {
			bSize = BogeySizes.all().get(ResourceLocation.parse(size.get()));
			if(bSize == null || !bStyle.validSizes().contains(bSize)) {
				throw new LuaException("unknown bogey size " + size.get());
			}
		}
		else bSize = bStyle.validSizes().contains(BogeySizes.SMALL) ? BogeySizes.SMALL :
			bStyle.validSizes().stream().sorted(Comparator.comparing(BogeySize::wheelRadius)).findFirst().get();
		CompoundTag bExtra;
		if(extra.isPresent()) {
			try {
				bExtra = TagParser.parseTag(extra.get());
			}
			catch(CommandSyntaxException e) {
				throw new LuaException(e.getMessage());
			}
		}
		else bExtra = new CompoundTag();
		blockEntity.getOptions().type = new BogeySubtype(new BogeyType(bStyle, bSize), bExtra);
		blockEntity.resetOffset();
		blockEntity.setChanged();
		blockEntity.sendData();
	}

	@LuaFunction
	public final double getBrakeStrength() {
		return blockEntity.getBrakeStrength();
	}

	@LuaFunction
	public final double getGroupBrakeStrength() {
		return blockEntity.getGroupBrakeStrength();
	}

	@LuaFunction
	public final boolean hasBrakeStrengthOverride() {
		return blockEntity.getComputerOverrides().overrideBrakeStrength;
	}

	@LuaFunction(mainThread = true)
	public final void setBrakeStrengthOverride(double brakeStrength) {
		blockEntity.getComputerOverrides().setBrakeStrength((float)brakeStrength);
		blockEntity.setChanged();
	}

	@LuaFunction(mainThread = true)
	public final void disableBrakeStrengthOverride() {
		blockEntity.getComputerOverrides().resetBrakeStrength();
		blockEntity.setChanged();
	}

	@LuaFunction
	public final double getSteerValue() {
		return blockEntity.getSteerValue();
	}

	@LuaFunction
	public final double getGroupSteerValue() {
		return blockEntity.getGroupSteerValue();
	}

	@LuaFunction
	public final boolean hasSteerValueOverride() {
		return blockEntity.getComputerOverrides().overrideSteerValue;
	}

	@LuaFunction(mainThread = true)
	public final void setSteerValueOverride(double steerValue) {
		blockEntity.getComputerOverrides().setSteerValue((float)steerValue);
		blockEntity.setChanged();
	}

	@LuaFunction(mainThread = true)
	public final void disableSteerValueOverride() {
		blockEntity.getComputerOverrides().resetSteerValue();
		blockEntity.setChanged();
	}

	@LuaFunction
	public final double getStressMultiplier() {
		return blockEntity.isUnpowered() ? 0 : blockEntity.getStressMultiplier();
	}

	@LuaFunction
	public final boolean hasStressMultiplierOverride() {
		return blockEntity.isUnpowered() ? false : blockEntity.getComputerOverrides().overrideStressMultiplier;
	}

	@LuaFunction(mainThread = true)
	public final void setStressMultiplierOverride(double stressMultiplier) {
		if(!blockEntity.isUnpowered()) {
			blockEntity.getComputerOverrides().setStressMultiplier((float)stressMultiplier);
			blockEntity.setChanged();
		}
	}

	@LuaFunction(mainThread = true)
	public final void disableStressMultiplierOverride() {
		blockEntity.getComputerOverrides().resetStressMultiplier();
		blockEntity.setChanged();
	}

	@LuaFunction
	public final boolean hasTrack(Optional<Boolean> front) {
		if(front.isPresent()) {
			return blockEntity.getAxle(front.get()).hasTrack();
		}
		else {
			return blockEntity.hasTrack();
		}
	}

	@LuaFunction
	public final boolean isDerailed(Optional<Boolean> front) {
		if(front.isPresent()) {
			return !blockEntity.getAxle(front.get()).hasTrack();
		}
		else {
			return blockEntity.isDerailed();
		}
	}

	@LuaFunction
	public final double getLateralCurvature(Optional<Boolean> front) {
		if(front.isPresent()) {
			return blockEntity.getAxle(front.get()).getLateralCurvature();
		}
		else {
			return blockEntity.getLateralCurvature();
		}
	}

	@LuaFunction
	public final double getVerticalCurvature(Optional<Boolean> front) {
		if(front.isPresent()) {
			return blockEntity.getAxle(front.get()).getVerticalCurvature();
		}
		else {
			return blockEntity.getVerticalCurvature();
		}
	}

	@LuaFunction
	public final Object[] getTrackPos(boolean front) {
		if(!blockEntity.getAxle(front).hasTrack()) {
			return null;
		}
		Vector3dc pos = blockEntity.getAxle(front).getTrackFrame().position();
		return new Object[] {pos.x(), pos.y(), pos.z()};
	}

	@LuaFunction
	public final Object[] getTrackDir(boolean front) {
		if(!blockEntity.getAxle(front).hasTrack()) {
			return null;
		}
		Vector3dc dir = blockEntity.getAxle(front).getTrackFrame().direction();
		return new Object[] {dir.x(), dir.y(), dir.z()};
	}

	@LuaFunction
	public final Object[] getTrackVert(boolean front) {
		if(!blockEntity.getAxle(front).hasTrack()) {
			return null;
		}
		Vector3dc vert = blockEntity.getAxle(front).getTrackFrame().vertical();
		return new Object[] {vert.x(), vert.y(), vert.z()};
	}

	@LuaFunction
	public final Collection<Map<String, Object>> getProbeData(boolean front) {
		return blockEntity.getAxle(front).getProbeData().getPoints().
				stream().
				map(PhysicsBogeyProbeData.PointData::toPeripheralMap).
				toList();
	}

	@LuaFunction
	public final Double getProbeStationDistance(boolean front) {
		PhysicsBogeyProbeData.StationData data = blockEntity.getAxle(front).getProbeData().getStationData();
		return data == null ? null : data.distance;
	}

	@LuaFunction
	public final String getProbeStationName(boolean front) {
		PhysicsBogeyProbeData.StationData data = blockEntity.getAxle(front).getProbeData().getStationData();
		return data == null ? null : data.name;
	}

	@LuaFunction
	public final String getProbeStationId(boolean front) {
		PhysicsBogeyProbeData.StationData data = blockEntity.getAxle(front).getProbeData().getStationData();
		return data == null ? null : data.id.toString();
	}

	@LuaFunction
	public final Object[] getProbeStationPos(boolean front) {
		PhysicsBogeyProbeData.StationData data = blockEntity.getAxle(front).getProbeData().getStationData();
		Vec3 pos = data == null ? null : data.pos;
		return pos == null ? null : new Object[] {pos.x, pos.y, pos.z};
	}

	@LuaFunction
	public final Object[] getProbeStationBlockPos(boolean front) {
		PhysicsBogeyProbeData.StationData data = blockEntity.getAxle(front).getProbeData().getStationData();
		BlockPos pos = data == null ? null : data.blockPos;
		return pos == null ? null : new Object[] {pos.getX(), pos.getY(), pos.getZ()};
	}

	@LuaFunction
	public final Boolean getProbeStationPowered(boolean front) {
		PhysicsBogeyProbeData.StationData data = blockEntity.getAxle(front).getProbeData().getStationData();
		return data == null ? null : data.powered;
	}

	@LuaFunction
	public final Double getProbeSignalDistance(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getSignalData();
		return data == null ? null : data.distance;
	}

	@LuaFunction
	public final Collection<String> getProbeSignalNames(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getSignalData();
		return data == null ? null : data.names;
	}

	@LuaFunction
	public final Object[] getProbeSignalPos(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getSignalData();
		Vec3 pos = data == null ? null : data.pos;
		return pos == null ? null : new Object[] {pos.x, pos.y, pos.z};
	}

	@LuaFunction
	public final Boolean getProbeSignalAligned(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getSignalData();
		return data == null ? null : data.aligned;
	}

	@LuaFunction
	public final Boolean getProbeSignalBidirectional(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getSignalData();
		return data == null ? null : data.bidirectional;
	}

	@LuaFunction
	public final Double getProbeOccupiedSignalDistance(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOccupiedSignalData();
		return data == null ? null : data.distance;
	}

	@LuaFunction
	public final Collection<String> getProbeOccupiedSignalNames(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOccupiedSignalData();
		return data == null ? null : data.names;
	}

	@LuaFunction
	public final Object[] getProbeOccupiedSignalPos(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOccupiedSignalData();
		Vec3 pos = data == null ? null : data.pos;
		return pos == null ? null : new Object[] {pos.x, pos.y, pos.z};
	}

	@LuaFunction
	public final Boolean getProbeOccupiedSignalAligned(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOccupiedSignalData();
		return data == null ? null : data.aligned;
	}

	@LuaFunction
	public final Boolean getProbeOccupiedSignalBidirectional(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOccupiedSignalData();
		return data == null ? null : data.bidirectional;
	}

	@LuaFunction
	public final Boolean getProbeOccupiedSignalForced(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOccupiedSignalData();
		return data == null ? null : data.forced;
	}

	@LuaFunction
	public final Double getProbeOppositeSignalDistance(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOppositeSignalData();
		return data == null ? null : data.distance;
	}

	@LuaFunction
	public final Collection<String> getProbeOppositeSignalNames(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOppositeSignalData();
		return data == null ? null : data.names;
	}

	@LuaFunction
	public final Object[] getProbeOppositeSignalPos(boolean front) {
		PhysicsBogeyProbeData.SignalData data = blockEntity.getAxle(front).getProbeData().getOppositeSignalData();
		Vec3 pos = data == null ? null : data.pos;
		return pos == null ? null : new Object[] {pos.x, pos.y, pos.z};
	}

	@LuaFunction
	public final Double getProbeDiscontinuityDistance(boolean front) {
		PhysicsBogeyProbeData.DiscontinuityData data = blockEntity.getAxle(front).getProbeData().getDiscontinuityData();
		return data == null ? null : data.distance;
	}

	@LuaFunction
	public final Object[] getProbeDiscontinuityPos(boolean front) {
		PhysicsBogeyProbeData.DiscontinuityData data = blockEntity.getAxle(front).getProbeData().getDiscontinuityData();
		Vec3 pos = data == null ? null : data.pos;
		return pos == null ? null : new Object[] {pos.x, pos.y, pos.z};
	}

	@LuaFunction
	public final Boolean getProbeDiscontinuityPortal(boolean front) {
		PhysicsBogeyProbeData.DiscontinuityData data = blockEntity.getAxle(front).getProbeData().getDiscontinuityData();
		return data == null ? null : data.portal;
	}
}
