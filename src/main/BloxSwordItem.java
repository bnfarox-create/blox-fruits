package com.nexusai.blox_fruits;

import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class BloxSwordItem extends SwordItem {
    public final Sword sword;

    public BloxSwordItem(Sword sword, Settings settings) {
        super(sword.material, settings);
        this.sword = sword;
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal(sword.display).formatted(Formatting.AQUA);
    }
}
