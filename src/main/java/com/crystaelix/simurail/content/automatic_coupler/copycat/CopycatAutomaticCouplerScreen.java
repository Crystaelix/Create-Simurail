package com.crystaelix.simurail.content.automatic_coupler.copycat;

import java.util.List;

import com.crystaelix.simurail.api.coupler.CouplerType;
import com.crystaelix.simurail.api.coupler.CouplerTypeRegistry;
import com.crystaelix.simurail.compat.imm_ptl.ClientLevels;
import com.crystaelix.simurail.content.SimurailBlocks;
import com.crystaelix.simurail.content.SimurailGuiTextures;
import com.crystaelix.simurail.content.automatic_coupler.AutomaticCouplerOptionsPacket;
import com.crystaelix.simurail.gui.SLabel;
import com.google.common.collect.Lists;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;

import foundry.veil.api.network.VeilPacketManager;
import net.createmod.catnip.gui.TextureSheetSegment;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CopycatAutomaticCouplerScreen extends CopycatAutomaticCouplerBaseScreen {

	public static final SimurailGuiTextures BACKGROUND = SimurailGuiTextures.AUTOMATIC_COUPLER;

	public static final Component TYPE_TITLE = Component.translatable("gui.simurail.automatic_coupler.type");
	public static final Component LENGTH_TITLE = Component.translatable("gui.simurail.automatic_coupler.length");

	public static final Component CONFIRM_TOOLTIP = Component.translatable("create.action.confirm");

	List<CouplerType> types = CouplerTypeRegistry.getAll();

	CouplerType type;
	float length;

	private SLabel typeLabel;
	private SLabel lengthLabel;

	private SelectionScrollInput typeInput;
	private ScrollInput lengthInput;

	private IconButton confirmButton;

	public CopycatAutomaticCouplerScreen(CopycatAutomaticCouplerMenu menu, Component title) {
		super(menu, title);
		type = menu.couplerType;
		length = menu.couplerLength;
	}

	@Override
	protected void init() {
		setWindowSize(BACKGROUND.w, BACKGROUND.h);
		super.init();

		int x = guiLeft;
		int y = guiTop;

		typeLabel = new SLabel(x + 45, y + 23, 109, 18);
		typeLabel.withMargin(5);
		typeLabel.withShadow();

		lengthLabel = new SLabel(x + 45, y + 45, 109, 18);
		lengthLabel.withMargin(5);
		lengthLabel.withShadow();

		typeInput = new SelectionScrollInput(x + 45, y + 23, 109, 18);
		typeInput.forOptions(Lists.transform(types, CouplerType::displayName));
		typeInput.titled(TYPE_TITLE.plainCopy());
		typeInput.writingTo(typeLabel);
		typeInput.setState(types.indexOf(type));
		typeInput.calling(i -> type = types.get(i));

		lengthInput = new ScrollInput(x + 45, y + 45, 109, 18);
		lengthInput.withRange(7, 32);
		lengthInput.withShiftStep(4);
		lengthInput.titled(LENGTH_TITLE.plainCopy());
		lengthInput.format(i -> Component.literal(String.valueOf(i * 0.0625 + 0.0625)));
		lengthInput.writingTo(lengthLabel);
		lengthInput.setState((int)(length * 16));
		lengthInput.calling(i -> length = i * 0.0625F);

		confirmButton = new IconButton(x + 155, y + 77, AllIcons.I_CONFIRM);
		confirmButton.setToolTip(CONFIRM_TOOLTIP);
		confirmButton.withCallback(this::onConfirm);

		addRenderableWidget(typeInput);
		addRenderableWidget(lengthInput);

		addRenderableWidget(typeLabel);
		addRenderableWidget(lengthLabel);

		addRenderableWidget(confirmButton);
	}

	@Override
	protected void renderWindow(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		int x = guiLeft;
		int y = guiTop;

		BACKGROUND.render(graphics, x, y);
		graphics.drawString(font, title, x + (BACKGROUND.w - 8) / 2 - font.width(title) / 2, y + 4, 0x592424, false);
		renderBlock(graphics, mouseX, mouseY, partialTicks, guiLeft, guiTop, BACKGROUND);
	}

	private void renderBlock(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, int guiLeft, int guiTop, TextureSheetSegment background) {
		GuiGameElement.GuiRenderBuilder builder = GuiGameElement.of(SimurailBlocks.AUTOMATIC_COUPLER);
		builder.at(guiLeft + background.getWidth() + 6, guiTop + background.getHeight() - 56, -200);
		builder.scale(5);
		builder.render(graphics);
	}

	private void onConfirm() {
		if(ClientLevels.getLevel(menu.dimension).getBlockEntity(menu.pos) instanceof CopycatAutomaticCouplerBlockEntity be) {
			be.setCouplerType(type);
			be.setCouplerLength(length);
		}
		VeilPacketManager.server().sendPacket(new AutomaticCouplerOptionsPacket(menu.dimension, menu.pos, type, length));
		onClose();
	}
}
