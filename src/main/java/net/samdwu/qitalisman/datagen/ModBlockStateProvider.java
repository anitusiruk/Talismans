package net.samdwu.qitalisman.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import net.samdwu.qitalisman.blocks.blocks;
import net.samdwu.qitalisman.qitalisman;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, qitalisman.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(blocks.REFINEMENT_CAULDRON.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/refinement_cauldron")));

        simpleBlockWithItem(blocks.QI_CONDENSER.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/qi_condenser")));

        simpleBlockWithItem(blocks.FUEL_CRUCIBLE.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/fuel_crucible")));
        simpleBlockWithItem(blocks.UNFORMED_ALTAR.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/unformed_altar")));

        simpleBlock(blocks.CORE_ALTAR.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/core_altar")));
        simpleBlock(blocks.AUXILLARY_ALTAR.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/auxillary_altar")));

    }

    private void blockWithItem(RegistryObject<Block> blockRegistryObject) {
        simpleBlockWithItem(blockRegistryObject.get(), cubeAll(blockRegistryObject.get()));
    }
}
