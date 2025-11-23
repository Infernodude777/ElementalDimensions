
package net.infernodude777.elementaldimensions.block;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.infernodude777.elementaldimensions.ElementalDimensions;
import net.minecraft.block.*;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import org.apache.logging.log4j.core.pattern.AbstractStyleNameConverter;

public class ModBlocks {

    public static final Block AIR_LATTICE = registerBlock("air_lattice",
            new Block(AbstractBlock.Settings.create()
                    .mapColor(MapColor.WHITE)
                    .strength(1.5F)
                    .sounds(BlockSoundGroup.AMETHYST_BLOCK)
                    .requiresTool()));
    public static final Block MOSSY_GLASS = registerBlock("mossy_glass",
            new TransparentBlock(
                    AbstractBlock.Settings.create()
                            .instrument(NoteBlockInstrument.HAT)
                            .strength(0.3F)
                            .sounds(BlockSoundGroup.GLASS)
                            .nonOpaque()
                            .allowsSpawning(Blocks::never)
                            .solidBlock(Blocks::never)
                            .suffocates(Blocks::never)
                            .blockVision(Blocks::never)));
    public static final Block GAIA_STONE = registerBlock("gaia_stone",
            new Block(AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresTool()
                    .strength(1.5F, 6.0F)));
    public static final Block CORRUPTED_EARTH = registerBlock("corrupted_earth",
            new Block(AbstractBlock.Settings.create().mapColor(MapColor.DIRT_BROWN).strength(0.5F).sounds(BlockSoundGroup.ROOTED_DIRT)));
    public static final Block TERRA_ORE = registerBlock("terra_ore",
            new ExperienceDroppingBlock(
                    UniformIntProvider.create(3, 7),
                    AbstractBlock.Settings.create().mapColor(MapColor.DARK_GREEN)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresTool()
                            .strength(3.0F, 3.0F)));
    public static final Block INFERNO_ORE = registerBlock("inferno_ore",
            new ExperienceDroppingBlock(
                    UniformIntProvider.create(3, 7),
                    AbstractBlock.Settings.create().mapColor(MapColor.BRIGHT_RED)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresTool()
                            .strength(3.0F, 3.0F)));
    public static final Block AERIAL_ORE = registerBlock("aerial_ore",
            new ExperienceDroppingBlock(
                    UniformIntProvider.create(3, 7),
                    AbstractBlock.Settings.create().mapColor(MapColor.PALE_PURPLE)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresTool()
                            .strength(3.0F, 3.0F)));
    public static final Block OCEANIC_ORE = registerBlock("oceanic_ore",
            new ExperienceDroppingBlock(
                    UniformIntProvider.create(3, 7),
                    AbstractBlock.Settings.create().mapColor(MapColor.DIAMOND_BLUE)
                            .instrument(NoteBlockInstrument.BASEDRUM).requiresTool()
                            .strength(3.0F, 3.0F)));
    public static final Block SCORCHED_STONE = registerBlock("scorched_stone",
    new MagmaBlock(
            AbstractBlock.Settings.create()
				.mapColor(MapColor.DARK_RED)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.requiresTool()
				.luminance(state -> 1)
            .strength(1.5F, 6.0F)
            .postProcess(Blocks::always)
				.emissiveLighting(Blocks::always)
		)
                );

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(ElementalDimensions.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(ElementalDimensions.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }

    public static void registerModBlocks() {
        ElementalDimensions.LOGGER.info("Registering Mod Blocks for " + ElementalDimensions.MOD_ID);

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
