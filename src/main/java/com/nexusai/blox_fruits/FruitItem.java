package com.nexusai.blox_fruits;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FruitItem extends Item {
    public final Fruit fruit;

    public FruitItem(Fruit fruit, Settings settings) {
        super(settings);
        this.fruit = fruit;
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal(fruit.display + " Fruit").formatted(fruit.rarity.color);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext ctx, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal(fruit.rarity.display).formatted(fruit.rarity.color));
        for (int i = 0; i < 3; i++) {
            tooltip.add(Text.literal("Skill " + (i + 1) + ": " + fruit.abilities[i].display
                    + (Fruit.UNLOCK[i] > 0 ? " (Lv." + Fruit.UNLOCK[i] + ")" : ""))
                    .formatted(Formatting.GRAY));
        }
        tooltip.add(Text.literal("Sag tik: guc kullan | Shift+Sag tik: skill degistir").formatted(Formatting.DARK_GRAY));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient() || !(user instanceof ServerPlayerEntity p)) {
            return TypedActionResult.success(stack);
        }
        ServerWorld sw = (ServerWorld) world;
        PlayerData data = PlayerData.get(p.getUuid());
        int level = data.level(fruit);
        int sel = PlayerData.selectedSkill(p.getUuid());

        // Shift + sag tik: acik skill'ler arasinda gec
        if (p.isSneaking()) {
            int next = sel;
            for (int i = 1; i <= 3; i++) {
                int c = (sel + i) % 3;
                if (level >= Fruit.UNLOCK[c]) { next = c; break; }
            }
            PlayerData.setSelectedSkill(p.getUuid(), next);
            p.sendMessage(Text.literal("Skill " + (next + 1) + ": " + fruit.abilities[next].display)
                    .formatted(Formatting.YELLOW), true);
            return TypedActionResult.success(stack);
        }

        if (level < Fruit.UNLOCK[sel]) sel = 0;
        Ability a = fruit.abilities[sel];
        double power = fruit.rarity.damage * (1.0 + level * 0.02);

        int hits = Abilities.cast(a, p, sw, power);
        p.getItemCooldownManager().set(this, a.cooldown);

        boolean up = data.addXp(fruit, 1 + hits * 2);
        if (up) {
            int now = data.level(fruit);
            p.sendMessage(Text.literal(fruit.display + " seviye atladi! Lv." + now).formatted(Formatting.GREEN), false);
            for (int i = 1; i < 3; i++) {
                if (level < Fruit.UNLOCK[i] && now >= Fruit.UNLOCK[i]) {
                    p.sendMessage(Text.literal("Yeni guc acildi: " + fruit.abilities[i].display
                            + " (Shift+Sag tik ile sec)").formatted(Formatting.GOLD), false);
                }
            }
            sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.2F);
            PlayerData.save();
        }
        p.sendMessage(Text.literal(fruit.display + " | " + a.display + " | Lv." + data.level(fruit)
                + " (" + data.xp(fruit) + "/" + PlayerData.need(data.level(fruit)) + " XP)")
                .formatted(fruit.rarity.color), true);
        return TypedActionResult.success(stack);
    }
}
