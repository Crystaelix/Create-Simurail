package com.crystaelix.simurail.content.automatic_coupler;

import com.crystaelix.simurail.api.coupler.CouplerType;
import com.crystaelix.simurail.content.SimurailMenus;
import com.crystaelix.simurail.content.gangway_frame.GangwayFrameBlockShape;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AutomaticCouplerMenu extends AbstractContainerMenu {

	protected final ResourceKey<Level> dimension;
	protected final BlockPos pos;
	protected final float couplerLength;
	protected final CouplerType couplerType;
	protected final GangwayFrameBlockShape gangwayShape;
	protected final float gangwayRestLength;
	protected final boolean gangway;

	public AutomaticCouplerMenu(MenuType<AutomaticCouplerMenu> type, int windowId, Inventory inv, RegistryFriendlyByteBuf extraData) {
		super(type, windowId);
		dimension = ResourceKey.streamCodec(Registries.DIMENSION).decode(extraData);
		pos = extraData.readBlockPos();
		couplerLength = extraData.readFloat();
		couplerType = CouplerType.STREAM_CODEC.decode(extraData);
		gangwayShape = GangwayFrameBlockShape.STREAM_CODEC.decode(extraData);
		gangwayRestLength = extraData.readFloat();
		gangway = extraData.readBoolean();
	}

	public AutomaticCouplerMenu(int windowId, AutomaticCouplerBlockEntity be) {
		super(SimurailMenus.AUTOMATIC_COUPLER.get(), windowId);
		dimension = be.getLevel().dimension();
		pos = be.getBlockPos();
		couplerLength = be.couplerLength;
		couplerType = be.type;
		gangwayShape = be.getGangwayShape();
		gangwayRestLength = be.gangwayRestLength;
		gangway = false;
	}

	public static void prepare(RegistryFriendlyByteBuf extraData, AutomaticCouplerBlockEntity be, boolean gangway) {
		ResourceKey.streamCodec(Registries.DIMENSION).encode(extraData, be.getLevel().dimension());
		extraData.writeBlockPos(be.getBlockPos());
		extraData.writeFloat(be.couplerLength);
		CouplerType.STREAM_CODEC.encode(extraData, be.type);
		GangwayFrameBlockShape.STREAM_CODEC.encode(extraData, be.getGangwayShape());
		extraData.writeFloat(be.gangwayRestLength);
		extraData.writeBoolean(gangway);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}
}
