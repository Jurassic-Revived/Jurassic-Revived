package net.cmr.jurassicrevived.screen.custom;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.architectury.fluid.FluidStack;
import net.cmr.jurassicrevived.Constants;
import net.cmr.jurassicrevived.config.JRConfigManager;
import net.cmr.jurassicrevived.screen.renderer.EnergyDisplayTooltipArea;
import net.cmr.jurassicrevived.screen.renderer.FluidTankRenderer;
import net.cmr.jurassicrevived.util.MouseUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.TooltipFlag;

import java.util.Collections;
import java.util.Optional;

public class CultivatorScreen extends AbstractContainerScreen<CultivatorMenu> {
	private static final ResourceLocation GUI_TEXTURE =
		Constants.rl("textures/gui/cultivator/cultivator_gui.png");
	private static final ResourceLocation POWER_BAR_TEXTURE =
		Constants.rl("textures/gui/generic/power_bar.png");
	private static final ResourceLocation POWER_BAR_OVERLAY_TEXTURE =
		Constants.rl("textures/gui/generic/power_bar_overlay.png");
	private FluidTankRenderer fluidRenderer;
	private EnergyDisplayTooltipArea energyInfoArea;

	public CultivatorScreen(CultivatorMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);

		this.imageHeight = 192;
	}

	@Override
	protected void init() {
		super.init();

		this.inventoryLabelY = 10000;
		this.titleLabelY = 10000;

		assignFluidRenderer();
		assignEnergyInfoArea();
	}

	private void renderEnergyAreaTooltip(GuiGraphics guiGraphics, int pMouseX, int pMouseY, int x, int y) {
		if(isMouseAboveArea(pMouseX, pMouseY, x, y, 171, 11, 8, 64) && JRConfigManager.get().requirePower) {
			guiGraphics.renderTooltip(this.font, energyInfoArea.getTooltips(),
				Optional.empty(), pMouseX - x, pMouseY - y);
		}
	}

	private void assignEnergyInfoArea() {
		energyInfoArea = new EnergyDisplayTooltipArea(((width - imageWidth) / 2) + 171,
			((height - imageHeight) / 2) + 11, menu.blockEntity.getEnergyStorage(null));
	}

	private void assignFluidRenderer() {
		// Water tank resized to match 38,18 -> 79,84 (41 width, 66 height)
		fluidRenderer = new FluidTankRenderer(16000, true, 42, 67);
	}

	private void renderFluidTooltipArea(GuiGraphics guiGraphics, int MouseX, int MouseY, int x, int y,
		FluidStack stack, int offsetX, int offsetY, FluidTankRenderer renderer) {
		if(isMouseAboveArea(MouseX, MouseY, x, y, offsetX, offsetY, renderer)) {
			guiGraphics.renderTooltip(this.font, renderer.getTooltip(stack, TooltipFlag.Default.NORMAL),
				Optional.empty(), MouseX - x, MouseY - y);
		}
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int pMouseX, int pMouseY) {
		int x = (width - imageWidth) / 2;
		int y = (height - imageHeight) / 2;

		// Shifted offsets to 38, 18 for the new water tank
		renderFluidTooltipArea(guiGraphics, pMouseX, pMouseY, x, y, menu.blockEntity.getFluid(), 38, 18, fluidRenderer);

		// Handle custom Nutrient Tank hover tooltip
		if (isMouseAboveArea(pMouseX, pMouseY, x, y, 91, 60, 77, 35)) {
			guiGraphics.renderTooltip(this.font, Collections.singletonList(Component.literal("Nutrients: " + menu.getNutrientLevel() + " / 1000")), Optional.empty(), pMouseX - x, pMouseY - y);
		}

		if (JRConfigManager.get().requirePower) {
			renderEnergyAreaTooltip(guiGraphics, pMouseX, pMouseY, x, y);
		}
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float v, int i, int i1) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, GUI_TEXTURE);
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;

		guiGraphics.blit(GUI_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 176, 192);
		RenderProgressArrow(guiGraphics, x, y);

		if (JRConfigManager.get().requirePower) {
			guiGraphics.blit(POWER_BAR_OVERLAY_TEXTURE, x+169, y, 0, 0, 17, 88, 17, 88);
			guiGraphics.blit(POWER_BAR_TEXTURE, x+171, y+10, 0, 0, 10, 66, 10, 66);
		}

		// Render internal nutrient tank from bottom upwards (coords: 91,60 to 167,94)
		int nLevel = menu.getNutrientLevel();
		if (nLevel > 0) {
			int nHeight = (int) (((float) nLevel / 1000.0f) * 34);
			// Draws a green tint rectangle
			guiGraphics.fill(x + 91, y + 60 + 34 - nHeight, x + 168, y + 95, 0x80518622);
		}
	}

	private void RenderProgressArrow(GuiGraphics guiGraphics, int x, int y) {
		if(menu.isCrafting()) {
			//guiGraphics.blit(WHITE_BUBBLES_TEXTURE, x+73, y + 37, 0, 0, menu.getScaledArrowProgress(), 12, 29, 12);
		}
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		//? if >1.20.1 {
		/*this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
		 *///?} else {
		renderBackground(guiGraphics);
		//?}
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;

		// Update Highlight checks for the water tank coords
		if (MouseUtil.isMouseOver(mouseX, mouseY, x + 38, y + 18, 41, 66)) {
			renderHoverHighlight(guiGraphics, x + 38, y + 18, 42, 67);
		}
		// Hover highlight for the nutrient tank
		if (MouseUtil.isMouseOver(mouseX, mouseY, x + 91, y + 60, 77, 35)) {
			renderHoverHighlight(guiGraphics, x + 91, y + 60, 77, 35);
		}
		renderTooltip(guiGraphics, mouseX, mouseY);
		fluidRenderer.render(guiGraphics, x + 38, y + 18, menu.blockEntity.getFluid());
		if (JRConfigManager.get().requirePower) {
			energyInfoArea.render(guiGraphics);
		}
	}

	private static void renderHoverHighlight(GuiGraphics g, int x, int y, int w, int h) {
		g.pose().pushPose();
		g.pose().translate(0, 0, 200);
		g.fillGradient(x, y, x + w, y + h, 0x80FFFFFF, 0x80FFFFFF);
		g.pose().popPose();
	}

	public static boolean isMouseAboveArea(int pMouseX, int pMouseY, int x, int y, int offsetX, int offsetY, FluidTankRenderer renderer) {
		return MouseUtil.isMouseOver(pMouseX, pMouseY, x + offsetX, y + offsetY, renderer.getWidth(), renderer.getHeight());
	}

	public static boolean isMouseAboveArea(int pMouseX, int pMouseY, int x, int y, int offsetX, int offsetY, int width, int height) {
		return MouseUtil.isMouseOver(pMouseX, pMouseY, x + offsetX, y + offsetY, width, height);
	}
}