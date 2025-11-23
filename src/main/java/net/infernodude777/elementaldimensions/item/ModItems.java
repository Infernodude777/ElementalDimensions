package net.infernodude777.elementaldimensions.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.infernodude777.elementaldimensions.ElementalDimensions;
import net.infernodude777.elementaldimensions.block.ModBlocks;
import net.infernodude777.elementaldimensions.item.custom.*;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item FIRE_ESSENCE = registerItem("fire_essence", new Item(new Item.Settings()));
    public static final Item WATER_ESSENCE = registerItem("water_essence", new Item(new Item.Settings()));
    public static final Item AIR_ESSENCE = registerItem("air_essence", new Item(new Item.Settings()));
    public static final Item EARTH_ESSENCE = registerItem("earth_essence", new Item(new Item.Settings()));
    public static final Item EARTH_INGOT = registerItem("earth_ingot", new Item(new Item.Settings()));
    public static final Item WATER_INGOT = registerItem("water_ingot", new Item(new Item.Settings()));
    public static final Item FIRE_INGOT = registerItem("fire_ingot", new Item(new Item.Settings()));
    public static final Item AIR_INGOT = registerItem("air_ingot", new Item(new Item.Settings()));

    public static final Item ASH_WALKER = registerItem("ash_walker",
            new AshWalkerCharmItem(new Item.Settings().maxCount(1).fireproof()));

    public static final Item TIDE_TURNER = registerItem("tide_turner",
            new TideTurnerItem(new Item.Settings().maxCount(1)));

    public static final Item BUBBLE_GLASSES = registerItem("bubble_glasses",
            new BubbleShieldItem(new Item.Settings().maxCount(1)));

    public static final Item TREMOR = registerItem("tremor",
            new TremorItem(new Item.Settings().maxDamage(64)));

    public static final Item CLOUD_BOTTLE = registerItem("cloud_bottle",
            new CloudBottleItem(new Item.Settings().maxCount(16)));

    public static final Item INFERNO_LANTERN = registerItem("inferno_lantern",
            new InfernoLanternItem(new Item.Settings().maxDamage(64)));

    public static final Item FLAME_DASHER = registerItem("flame_dasher",
            new FlameDasherItem(new Item.Settings().maxDamage(32)));

    public static final Item FROST_GAUNTLET = registerItem("frost_gauntlet",
            new FrostGauntletItem(new Item.Settings().maxDamage(64)));

    public static final Item VINE_WHIP = registerItem("vine_whip",
            new VineWhipItem(new Item.Settings().maxDamage(32)));

    public static final Item GUST_BOOSTER = registerItem("gust_booster",
            new GustBoosterItem(new Item.Settings().maxDamage(5)));

    public static final Item TORNADO_BOTTLE = registerItem("tornado_bottle",
            new TornadoBottleItem(new Item.Settings().maxCount(16)));



    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(ElementalDimensions.MOD_ID, name), item);
    }

    public static void registerModItems() {


        ElementalDimensions.LOGGER.info("Registering Mod Items for " + ElementalDimensions.MOD_ID);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(FIRE_ESSENCE);
            entries.add(WATER_ESSENCE);
            entries.add(AIR_ESSENCE);
            entries.add(EARTH_ESSENCE);
            entries.add(EARTH_INGOT);
            entries.add(WATER_INGOT);
            entries.add(FIRE_INGOT);
            entries.add(AIR_INGOT);

            entries.add(ASH_WALKER);
            entries.add(TIDE_TURNER);
            entries.add(BUBBLE_GLASSES);
            entries.add(TREMOR);
            entries.add(CLOUD_BOTTLE);
            entries.add(INFERNO_LANTERN);
            entries.add(FLAME_DASHER);
            entries.add(FROST_GAUNTLET);
            entries.add(VINE_WHIP);
            entries.add(GUST_BOOSTER);
            entries.add(TORNADO_BOTTLE);

        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
            entries.add(ModBlocks.AIR_LATTICE);
            entries.add(ModBlocks.MOSSY_GLASS);
            entries.add(ModBlocks.GAIA_STONE);
            entries.add(ModBlocks.CORRUPTED_EARTH);
            entries.add(ModBlocks.OCEANIC_ORE);
            entries.add(ModBlocks.INFERNO_ORE);
            entries.add(ModBlocks.TERRA_ORE);
            entries.add(ModBlocks.AERIAL_ORE);
            entries.add(ModBlocks.SCORCHED_STONE);
        });
    }
}

