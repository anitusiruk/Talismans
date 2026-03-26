package net.samdwu.qitalisman.blocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.samdwu.qitalisman.blocks.custom.*;
import net.samdwu.qitalisman.blocks.custom.CentralAltarBlock;
import net.samdwu.qitalisman.items.items;
import net.samdwu.qitalisman.qitalisman;

import java.util.function.Supplier;

public class blocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, qitalisman.MODID);

    public static final RegistryObject<Block> REFINEMENT_CAULDRON = registerBlock("refinement_cauldron",
            () -> new RefinementCauldronBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON).noOcclusion().requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> FUEL_CRUCIBLE = registerBlock("fuel_crucible",
            () -> new FuelCrucibleBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON).noOcclusion().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> QI_CONDENSER = registerBlock("qi_condenser",
            () -> new QiCondenserBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON).noOcclusion().requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> CORE_ALTAR = registerBlock("core_altar",
            () -> new CentralAltarBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON).noOcclusion().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> UNFORMED_ALTAR = registerBlock("unformed_altar",
            () -> new UnformedAltarBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON).noOcclusion().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> AUXILLARY_ALTAR = registerBlock("auxillary_altar",
            () -> new AuxillaryAltarBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON).noOcclusion().requiresCorrectToolForDrops()));



    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return items.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }


}
