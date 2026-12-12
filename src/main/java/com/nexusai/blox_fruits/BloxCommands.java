package com.nexusai.blox_fruits;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class BloxCommands {
    private BloxCommands() {}

    public static void register(CommandDispatcher<ServerCommandSource> d, CommandRegistryAccess ra,
                                CommandManager.RegistrationEnvironment env) {

        // /froll [oyuncular] [adet]  -> Fruit Roll esyasi verir (OP)
        d.register(CommandManager.literal("froll")
                .requires(s -> s.hasPermissionLevel(2))
                .executes(c -> giveRolls(c.getSource(), List.of(c.getSource().getPlayerOrThrow()), 1))
                .then(CommandManager.argument("players", EntityArgumentType.players())
                        .executes(c -> giveRolls(c.getSource(), EntityArgumentType.getPlayers(c, "players"), 1))
                        .then(CommandManager.argument("count", IntegerArgumentType.integer(1, 64))
                                .executes(c -> giveRolls(c.getSource(),
                                        EntityArgumentType.getPlayers(c, "players"),
                                        IntegerArgumentType.getInteger(c, "count"))))));

        // /luck [miktar 0-999] [oyuncular]  (OP)
        d.register(CommandManager.literal("luck")
                .requires(s -> s.hasPermissionLevel(2))
                .executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    int l = PlayerData.get(p.getUuid()).luck;
                    c.getSource().sendFeedback(() -> Text.literal("Senin sansin: " + l + " / " + PlayerData.MAX_LUCK)
                            .formatted(Formatting.GOLD), false);
                    return l;
                })
                .then(CommandManager.argument("amount", IntegerArgumentType.integer(0, PlayerData.MAX_LUCK))
                        .executes(c -> setLuck(c.getSource(), List.of(c.getSource().getPlayerOrThrow()),
                                IntegerArgumentType.getInteger(c, "amount")))
                        .then(CommandManager.argument("players", EntityArgumentType.players())
                                .executes(c -> setLuck(c.getSource(),
                                        EntityArgumentType.getPlayers(c, "players"),
                                        IntegerArgumentType.getInteger(c, "amount"))))));

        // /fruits -> herkes kendi meyve seviyelerini gorur
        d.register(CommandManager.literal("fruits")
                .executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    PlayerData data = PlayerData.get(p.getUuid());
                    int shown = 0;
                    for (Fruit f : Fruit.values()) {
                        int lv = data.level(f);
                        if (lv > 0 || data.xp(f) > 0) {
                            String line = f.display + ": Lv." + lv + " (" + data.xp(f) + "/" + PlayerData.need(lv) + " XP)";
                            c.getSource().sendFeedback(() -> Text.literal(line).formatted(f.rarity.color), false);
                            shown++;
                        }
                    }
                    if (shown == 0) {
                        c.getSource().sendFeedback(() -> Text.literal("Henuz seviyelenmis meyven yok.")
                                .formatted(Formatting.GRAY), false);
                    }
                    return shown;
                }));
    }

    private static int giveRolls(ServerCommandSource src, Collection<ServerPlayerEntity> players, int count)
            throws CommandSyntaxException {
        for (ServerPlayerEntity p : players) {
            ItemStack s = new ItemStack(BloxFruitsMod.FRUIT_ROLL, count);
            if (!p.getInventory().insertStack(s)) {
                p.dropItem(s, false);
            }
        }
        src.sendFeedback(() -> Text.literal(players.size() + " oyuncuya " + count + " adet Fruit Roll verildi.")
                .formatted(Formatting.GREEN), true);
        return players.size();
    }

    private static int setLuck(ServerCommandSource src, Collection<ServerPlayerEntity> players, int amount) {
        for (ServerPlayerEntity p : players) {
            PlayerData.get(p.getUuid()).luck = amount;
            p.sendMessage(Text.literal("Sansin " + amount + " olarak ayarlandi!").formatted(Formatting.GOLD), false);
        }
        PlayerData.save();
        src.sendFeedback(() -> Text.literal(players.size() + " oyuncunun sansi " + amount + " yapildi.")
                .formatted(Formatting.GREEN), true);
        return players.size();
    }
}
