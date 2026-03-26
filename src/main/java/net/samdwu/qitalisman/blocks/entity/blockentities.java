package net.samdwu.qitalisman.blocks.entity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.samdwu.qitalisman.blocks.blocks;
import net.samdwu.qitalisman.qitalisman;

public class blockentities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES  =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, qitalisman.MODID);

    public static final RegistryObject<BlockEntityType<RefinementCauldronEntity>> REFINEMENT_CAULDRON_BE =
            BLOCK_ENTITIES.register("refinement_cauldron_be", () ->
                    BlockEntityType.Builder.of(RefinementCauldronEntity::new,
                            blocks.REFINEMENT_CAULDRON.get()).build(null));

    public static final RegistryObject<BlockEntityType<FuelCrucibleEntity>> FUEL_CRUCIBLE_BE =
            BLOCK_ENTITIES.register("fuel_crucible_be", () ->
                    BlockEntityType.Builder.of(FuelCrucibleEntity::new,
                            blocks.FUEL_CRUCIBLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<QiCondenserEntity>> QI_CONDENSER_BE =
            BLOCK_ENTITIES.register("qi_condenser_be", () ->
                    BlockEntityType.Builder.of(QiCondenserEntity::new,
                            blocks.QI_CONDENSER.get()).build(null));

    public static final RegistryObject<BlockEntityType<CentralAltarEntity>> CENTRAL_ALTAR_BE =
            BLOCK_ENTITIES.register("central_altar_be", () ->
                    BlockEntityType.Builder.of(CentralAltarEntity::new,
                            blocks.CORE_ALTAR.get()).build(null));

    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
