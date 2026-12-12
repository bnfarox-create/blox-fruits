package com.nexusai.blox_fruits;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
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
        for (int i = 0; i < 4; i++) {
            tooltip.add(Text.literal("[" + Fruit.KEYS[i] + "] " + fruit.abilities[i].display
                    + (Fruit.UNLOCK[i] > 0 ? " (Mas. " + Fruit.UNLOCK[i] + ")" : ""))
                    .formatted(Formatting.GRAY));
        }
        tooltip.add(Text.literal("Sag tik: meyveyi ye (aktif meyve olur)").formatted(Formatting.DARK_GRAY));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient() || !(user instanceof ServerPlayerEntity p)) {
            return TypedActionResult.success(stack);
        }
        PlayerData d = PlayerData.get(p.getUuid());
        Fruit old = d.equippedFruit();
        if (old == fruit) {
            p.sendMessage(Text.literal("Bu meyveyi zaten yedin!").formatted(Formatting.RED), true);
            return TypedActionResult.fail(stack);
        }

        d.equipped = fruit.id;
        PlayerData.save();

        ServerWorld sw = p.getServerWorld();
        sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.PLAYERS, 1.0F, 1.0F);
        sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.2, p.getZ(), 20, 0.5, 0.6, 0.5, 0.1);
        p.sendMessage(Text.literal(fruit.display + " Fruit yedin! Ustalik " + d.level(fruit)
                + "  |  Skiller: Z X C V").formatted(fruit.rarity.color), false);
        SkillManager.sync(p);

        if (old != null) {
            // Onceki meyve elindeki yere geri doner (kaybolmaz)
            p.sendMessage(Text.literal(old.display + " Fruit geri verildi.").formatted(Formatting.GRAY), false);
            return TypedActionResult.success(new ItemStack(BloxFruitsMod.FRUIT_ITEMS.get(old)));
        }
        stack.decrement(1);
        return TypedActionResult.success(stack);
    }
}
