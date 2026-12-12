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

public class FruitRollItem extends Item {
    public FruitRollItem(Settings settings) {
        super(settings);
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.literal("Fruit Roll").formatted(Formatting.GOLD, Formatting.BOLD);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext ctx, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("Sag tikla: rastgele bir Blox Fruit cikar!").formatted(Formatting.GRAY));
        tooltip.add(Text.literal("Sans (/luck) yuksekse daha iyi meyve gelir.").formatted(Formatting.DARK_GRAY));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient() || !(user instanceof ServerPlayerEntity p)) {
            return TypedActionResult.success(stack);
        }
        ServerWorld sw = p.getServerWorld();
        int luck = PlayerData.get(p.getUuid()).luck;
        Fruit f = Roller.roll(luck, world.random);
        ItemStack fruitStack = new ItemStack(BloxFruitsMod.FRUIT_ITEMS.get(f));

        TypedActionResult<ItemStack> result;
        if (p.isCreative()) {
            give(p, fruitStack);
            result = TypedActionResult.success(stack);
        } else if (stack.getCount() <= 1) {
            // Son Roll: elindeki esyanin yerine meyveyi koy (eski surumde meyve bu yuzden kayboluyordu)
            result = TypedActionResult.success(fruitStack);
        } else {
            stack.decrement(1);
            give(p, fruitStack);
            result = TypedActionResult.success(stack);
        }

        p.sendMessage(Text.literal("Roll sonucu: ").formatted(Formatting.YELLOW)
                .append(Text.literal(f.display + " Fruit (" + f.rarity.display + ")").formatted(f.rarity.color)), false);
        sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.0F);
        sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.2, p.getZ(), 25, 0.5, 0.6, 0.5, 0.2);

        if (f.rarity == FruitRarity.LEGENDARY || f.rarity == FruitRarity.MYTHICAL) {
            p.getServer().getPlayerManager().broadcast(
                    Text.literal(p.getName().getString() + " bir ").formatted(Formatting.YELLOW)
                            .append(Text.literal(f.display + " Fruit (" + f.rarity.display + ")").formatted(f.rarity.color, Formatting.BOLD))
                            .append(Text.literal(" cikardi!").formatted(Formatting.YELLOW)), false);
        }
        return result;
    }

    private static void give(ServerPlayerEntity p, ItemStack s) {
        if (!p.getInventory().insertStack(s)) {
            p.dropItem(s, false);
        }
    }
}
