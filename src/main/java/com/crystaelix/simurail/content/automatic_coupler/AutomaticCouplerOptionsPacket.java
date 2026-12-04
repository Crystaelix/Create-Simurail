package com.crystaelix.simurail.content.automatic_coupler;

import com.crystaelix.simurail.Simurail;
import com.crystaelix.simurail.api.coupler.CouplerType;

import foundry.veil.api.network.handler.ServerPacketContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record AutomaticCouplerOptionsPacket(ResourceKey<Level> dimension, BlockPos pos, CouplerType couplerType, float couplerLength) implements CustomPacketPayload {

	public static final Type<AutomaticCouplerOptionsPacket> TYPE = new Type<>(Simurail.id("automatic_coupler_options"));
	public static final StreamCodec<ByteBuf, AutomaticCouplerOptionsPacket> CODEC = StreamCodec.composite(
			ResourceKey.streamCodec(Registries.DIMENSION), AutomaticCouplerOptionsPacket::dimension,
			BlockPos.STREAM_CODEC, AutomaticCouplerOptionsPacket::pos,
			CouplerType.STREAM_CODEC, AutomaticCouplerOptionsPacket::couplerType,
			ByteBufCodecs.FLOAT, AutomaticCouplerOptionsPacket::couplerLength,
			AutomaticCouplerOptionsPacket::new);

	@Override
	public Type<AutomaticCouplerOptionsPacket> type() {
		return TYPE;
	}

	public void handle(ServerPacketContext context) {
		Level level = context.server().getLevel(dimension);
		if(level != null && level.getBlockEntity(pos) instanceof AutomaticCoupler coupler) {
			coupler.setCouplerType(couplerType);
			coupler.setCouplerLength(couplerLength);
		}
	}
}
