package net.cmr.jurassicrevived.screen.custom;

import net.cmr.jurassicrevived.block.ModBlocks;
import net.cmr.jurassicrevived.block.entity.custom.CultivatorBlockEntity;
import net.cmr.jurassicrevived.screen.ModMenuTypes;
import net.cmr.jurassicrevived.util.ModTags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CultivatorMenu extends AbstractContainerMenu {
	public final CultivatorBlockEntity blockEntity;
	public final Level level;
	public final ContainerData data;

	public CultivatorMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
		this(containerId, inventory, inventory.player.level().getBlockEntity(data.readBlockPos()), new SimpleContainerData(3));
	}

	public CultivatorMenu(int containerId, Inventory inventory, BlockEntity entity, ContainerData data) {
		super(ModMenuTypes.CULTIVATOR_MENU.get(), containerId);
		blockEntity = ((CultivatorBlockEntity) entity);
		this.level = inventory.player.level();
		this.data = data;

		addPlayerInventory(inventory);
		addPlayerHotbar(inventory);

		// Water Input Slot (0)
		this.addSlot(new Slot(blockEntity.itemHandler, 0, 8, 68) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.WATER_BUCKET);
			}
		});

		// Fossil Block Slot (1)
		this.addSlot(new Slot(blockEntity.itemHandler, 1, 8, 35) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(ModTags.Items.CULTIVATOR_INPUTS);
			}
		});

		// Nutrient Input Slot (2)
		this.addSlot(new Slot(blockEntity.itemHandler, 2, 95, 39) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				//? if <=1.20.1 {
				return stack.getItem().isEdible();
				 //?} else {
				/*return stack.get(net.minecraft.core.component.DataComponents.FOOD) != null;
				*///?}
			}
		});

		// Output Slot (3)
		this.addSlot(new Slot(blockEntity.itemHandler, 3, 124, 16) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});

		addDataSlots(data);
	}

	public boolean isCrafting() {
		return data.get(0) > 0;
	}

	public int getNutrientLevel() {
		return data.get(2);
	}

	public int getScaledArrowProgress() {
		int progress = this.data.get(0);
		int maxProgress = this.data.get(1);
		int arrowPixelSize = 29;

		return maxProgress != 0 && progress != 0 ? progress * arrowPixelSize / maxProgress : 0;
	}

	private static final int HOTBAR_SLOT_COUNT = 9;
	private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
	private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
	private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
	private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
	private static final int VANILLA_FIRST_SLOT_INDEX = 0;
	private static final int TE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_SLOT_COUNT;
	private static final int TE_INVENTORY_SLOT_COUNT = 4;

	@Override
	public ItemStack quickMoveStack(Player playerIn, int pIndex) {
		Slot sourceSlot = slots.get(pIndex);
		if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
		ItemStack sourceStack = sourceSlot.getItem();
		ItemStack copyOfSourceStack = sourceStack.copy();

		if (pIndex < VANILLA_SLOT_COUNT) {
			// Player inventory -> machine inputs (slots 0, 1, and 2)
			int teInputStart = TE_INVENTORY_FIRST_SLOT_INDEX;
			int teInputEndExclusive = TE_INVENTORY_FIRST_SLOT_INDEX + 3;
			if (!moveItemStackTo(sourceStack, teInputStart, teInputEndExclusive, false)) {
				return ItemStack.EMPTY;
			}
		} else if (pIndex < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT) {
			// Machine -> player inventory
			if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_SLOT_COUNT, false)) {
				return ItemStack.EMPTY;
			}
		} else {
			return ItemStack.EMPTY;
		}

		if (sourceStack.isEmpty()) {
			sourceSlot.set(ItemStack.EMPTY);
		} else {
			sourceSlot.setChanged();
		}
		sourceSlot.onTake(playerIn, sourceStack);
		return copyOfSourceStack;
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(ContainerLevelAccess.create(this.level, this.blockEntity.getBlockPos()),
			player, this.blockEntity.getBlockState().getBlock());
	}

	public void addPlayerInventory(Inventory playerInventory) {
		for (int i = 0; i < 3; i++) {
			for (int l = 0; l < 9; l++) {
				this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 106 + i * 18));
			}
		}
	}

	public void addPlayerHotbar(Inventory playerInventory) {
		for (int i = 0; i < 9; i++) {
			this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 164));
		}
	}
}