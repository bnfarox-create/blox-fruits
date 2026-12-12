package com.nexusai.blox_fruits;

import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BloxFruitsMod implements ModInitializer {
    public static final String MOD_ID = "blox_fruits";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Item FRUIT_ROLL;
    public static final Map<Fruit, FruitItem> FRUIT_ITEMS = new EnumMap<>(Fruit.class);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FRUIT_ROLL = Registry.register(Registries.ITEM, id("fruit_roll"),
                new FruitRollItem(new Item.Settings().maxCount(64).rarity(Rarity.EPIC)));

        for (Fruit f : Fruit.values()) {
            FruitItem item = Registry.register(Registries.ITEM, id(f.id),
                    new FruitItem(f, new Item.Settings().maxCount(1).rarity(f.rarity.vanilla)));
            FRUIT_ITEMS.put(f, item);
        }

        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(FRUIT_ROLL))
                .displayName(Text.literal("Blox Fruits"))
                .entries((ctx, entries) -> {
                    entries.add(FRUIT_ROLL);
                    for (FruitItem i : FRUIT_ITEMS.values()) entries.add(i);
                })
                .build();
        Registry.register(Registries.ITEM_GROUP, id("main"), group);

        PlayerData.load();
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerData.save());
        CommandRegistrationCallback.EVENT.register(BloxCommands::register);

        LOGGER.info("Blox Fruits yuklendi: {} meyve", Fruit.values().length);
    }
}
