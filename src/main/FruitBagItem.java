package com.nexusai.blox_fruits;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FruitBagItem extends Item {
    public FruitBagItem(Settings settings) {
        super(settings);
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("Fruit Bag").formatted(Formatting.GOLD);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext ctx, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("Sag tik: meyve cantasini ac").formatted(Formatting.GRAY));
        tooltip.add(Text.literal("Sadece meyve, her meyveden en fazla 1 tane.").formatted(Formatting.DARK_GRAY));
        tooltip.add(Text.literal("Komut: /fruitbag").formatted(Formatting.DARK_GRAY));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient() && user instanceof ServerPlayerEntity p) {
            BagScreenHandler.open(p);
        }
        return TypedActionResult.success(stack);
    }
}
