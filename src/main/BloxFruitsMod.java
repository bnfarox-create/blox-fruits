package com.nexusai.blox_fruits;

import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.village.VillagerProfession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BloxFruitsMod implements ModInitializer {
    public static final String MOD_ID = "blox_fruits";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Item FRUIT_ROLL;
    public static Item FRUIT_BAG;
    public static final Map<Fruit, FruitItem> FRUIT_ITEMS = new EnumMap<>(Fruit.class);
    public static final Map<Sword, BloxSwordItem> SWORD_ITEMS = new EnumMap<>(Sword.class);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FRUIT_ROLL = Registry.register(Registries.ITEM, id("fruit_roll"),
                new FruitRollItem(new Item.Settings().maxCount(64).rarity(Rarity.EPIC)));
        FRUIT_BAG = Registry.register(Registries.ITEM, id("fruit_bag"),
                new FruitBagItem(new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)));

        for (Fruit f : Fruit.values()) {
            FruitItem item = Registry.register(Registries.ITEM, id(f.id),
                    new FruitItem(f, new Item.Settings().maxCount(1).rarity(f.rarity.vanilla)));
            FRUIT_ITEMS.put(f, item);
        }
        for (Sword s : Sword.values()) {
            BloxSwordItem item = Registry.register(Registries.ITEM, id(s.id),
                    new BloxSwordItem(s, new Item.Settings().rarity(s.rarity)
                            .attributeModifiers(SwordItem.createAttributeModifiers(s.material, s.baseDamage, s.speed))));
            SWORD_ITEMS.put(s, item);
        }

        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(FRUIT_ROLL))
                .displayName(Text.literal("Blox Fruits"))
                .entries((ctx, entries) -> {
                    entries.add(FRUIT_ROLL);
                    entries.add(FRUIT_BAG);
                    for (FruitItem i : FRUIT_ITEMS.values()) entries.add(i);
                    for (BloxSwordItem i : SWORD_ITEMS.values()) entries.add(i);
                })
                .build();
        Registry.register(Registries.ITEM_GROUP, id("main"), group);

        PlayerData.load();
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerData.save());
        CommandRegistrationCallback.EVENT.register(BloxCommands::register);

        // Aglar: sunucu -> istemci (panel verisi), istemci -> sunucu (Z/X/C/V)
        PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CastPayload.ID, CastPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CastPayload.ID,
                (payload, ctx) -> SkillManager.cast(ctx.player(), payload.slot()));

        // Giriste: ilk seferde canta ver, paneli senkronla
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.player;
            PlayerData d = PlayerData.get(p.getUuid());
            if (!d.bagGiven) {
                d.bagGiven = true;
                ItemStack bag = new ItemStack(FRUIT_BAG);
                if (!p.getInventory().insertStack(bag)) p.dropItem(bag, false);
                PlayerData.save();
            }
            SkillManager.sync(p);
        });

        // Mob oldurunce yenen meyveye XP
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity p && entity != p) {
                SkillManager.gainXp(p, 3 + (int) (entity.getMaxHealth() / 4.0F));
            }
        });

        // Silah ustasi koylu = Kilic Tuccari (Shift+sag tik: normal ticaret)
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand == Hand.MAIN_HAND && !player.isSneaking() && entity instanceof VillagerEntity v
                    && !v.isBaby() && v.getVillagerData().getProfession() == VillagerProfession.WEAPONSMITH) {
                if (!world.isClient() && player instanceof ServerPlayerEntity sp) {
                    if (!v.hasCustomName()) {
                        v.setCustomName(Text.literal("Kilic Tuccari").formatted(Formatting.GOLD));
                    }
                    SwordShopScreenHandler.open(sp);
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        LOGGER.info("Blox Fruits yuklendi: {} meyve, {} kilic", Fruit.values().length, Sword.values().length);
    }
}
