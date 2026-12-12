package com.nexusai.blox_fruits;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Meyve cantasi: sadece meyve alir, her meyveden en fazla 1 tane. Icerik oyuncu verisine kaydedilir. */
public class BagScreenHandler extends ScreenHandler {
    public static final int ROWS = 5;
    private static final int BAG_SIZE = ROWS * 9;

    private final SimpleInventory bag = new SimpleInventory(BAG_SIZE);
    private final PlayerData data;

    public static void open(ServerPlayerEntity p) {
        PlayerData data = PlayerData.get(p.getUuid());
        p.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, player) -> new BagScreenHandler(syncId, inv, data),
                Text.literal("Fruit Bag").formatted(Formatting.GOLD)));
    }

    public BagScreenHandler(int syncId, PlayerInventory playerInv, PlayerData data) {
        super(ScreenHandlerType.GENERIC_9X5, syncId);
        this.data = data;
        for (String id : data.bag) {
            Fruit f = Fruit.byId(id);
            if (f != null) bag.addStack(new ItemStack(BloxFruitsMod.FRUIT_ITEMS.get(f)));
        }
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new FruitSlot(bag, c + r * 9, 8 + c * 18, 18 + r * 18));
            }
        }
        int off = (ROWS - 4) * 18;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 103 + r * 18 + off));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(playerInv, c, 8 + c * 18, 161 + off));
        }
    }

    /** Sadece meyve kabul eder ve ayni meyveden ikinci tane koydurmaz. */
    private class FruitSlot extends Slot {
        FruitSlot(Inventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            if (!(stack.getItem() instanceof FruitItem)) return false;
            for (int i = 0; i < bag.size(); i++) {
                if (i == getIndex()) continue;
                ItemStack s = bag.getStack(i);
                if (!s.isEmpty() && s.getItem() == stack.getItem()) return false;
            }
            return true;
        }
    }

    private void syncBag() {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < bag.size(); i++) {
            ItemStack s = bag.getStack(i);
            if (s.getItem() instanceof FruitItem fi && !out.contains(fi.fruit.id)) {
                out.add(fi.fruit.id);
            }
        }
        data.bag = out;
    }

    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        super.onSlotClick(slotIndex, button, actionType, player);
        syncBag();
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        Slot s = slots.get(slot);
        if (s == null || !s.hasStack()) return ItemStack.EMPTY;
        ItemStack orig = s.getStack();
        ItemStack copy = orig.copy();
        if (slot < BAG_SIZE) {
            if (!insertItem(orig, BAG_SIZE, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!(orig.getItem() instanceof FruitItem) || !insertItem(orig, 0, BAG_SIZE, false)) return ItemStack.EMPTY;
        }
        if (orig.isEmpty()) s.setStack(ItemStack.EMPTY);
        else s.markDirty();
        return copy;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        syncBag();
        PlayerData.save();
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }
}
