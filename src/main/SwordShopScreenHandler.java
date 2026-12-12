package com.nexusai.blox_fruits;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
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
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Kilic Tuccari dukkani (sandik ekrani). Kiliclar XP cuzdaniyla alinir. */
public class SwordShopScreenHandler extends ScreenHandler {
    private static final int FIRST = 11; // 2. satir, 3. sutundan basla

    private final SimpleInventory shop = new SimpleInventory(27);

    public static void open(ServerPlayerEntity p) {
        int wallet = PlayerData.get(p.getUuid()).wallet;
        p.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, player) -> new SwordShopScreenHandler(syncId, inv),
                Text.literal("Kilic Tuccari  |  XP: " + wallet).formatted(Formatting.GOLD)));
    }

    public SwordShopScreenHandler(int syncId, PlayerInventory playerInv) {
        super(ScreenHandlerType.GENERIC_9X3, syncId);
        Sword[] all = Sword.values();
        for (int k = 0; k < all.length; k++) {
            shop.setStack(FIRST + k, display(all[k]));
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new LockedSlot(shop, c + r * 9, 8 + c * 18, 18 + r * 18));
            }
        }
        int off = (3 - 4) * 18;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 103 + r * 18 + off));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(playerInv, c, 8 + c * 18, 161 + off));
        }
    }

    private static ItemStack display(Sword s) {
        ItemStack st = new ItemStack(BloxFruitsMod.SWORD_ITEMS.get(s));
        st.set(DataComponentTypes.LORE, new LoreComponent(List.<Text>of(
                Text.literal("Fiyat: " + s.price + " XP").styled(x -> x.withItalic(false).withColor(Formatting.GOLD)),
                Text.literal("Satin almak icin tikla").styled(x -> x.withItalic(false).withColor(Formatting.GRAY)))));
        return st;
    }

    private static class LockedSlot extends Slot {
        LockedSlot(Inventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return false;
        }

        @Override
        public boolean canTakeItems(PlayerEntity player) {
            return false;
        }
    }

    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        if (slotIndex >= 0 && slotIndex < 27) {
            int k = slotIndex - FIRST;
            if (k >= 0 && k < Sword.values().length && player instanceof ServerPlayerEntity sp) {
                buy(sp, Sword.values()[k]);
            }
            syncState();
            return;
        }
        super.onSlotClick(slotIndex, button, actionType, player);
    }

    private static void buy(ServerPlayerEntity p, Sword s) {
        PlayerData d = PlayerData.get(p.getUuid());
        if (d.wallet < s.price) {
            p.sendMessage(Text.literal("Yetersiz XP! Gerekli: " + s.price + " | Sende: " + d.wallet)
                    .formatted(Formatting.RED), true);
            return;
        }
        d.wallet -= s.price;
        ItemStack out = new ItemStack(BloxFruitsMod.SWORD_ITEMS.get(s));
        if (!p.getInventory().insertStack(out)) {
            p.dropItem(out, false);
        }
        p.getServerWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.0F);
        p.sendMessage(Text.literal(s.display + " satin alindi! Kalan XP: " + d.wallet).formatted(Formatting.GREEN), false);
        PlayerData.save();
        SkillManager.sync(p);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }
}
