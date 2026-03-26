package net.samdwu.qitalisman.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.items.ItemHandlerHelper;
import net.samdwu.qitalisman.blocks.entity.FuelCrucibleEntity;
import net.samdwu.qitalisman.blocks.entity.RefinementCauldronEntity;
import net.samdwu.qitalisman.blocks.entity.blockentities;
import org.jetbrains.annotations.Nullable;

public class FuelCrucibleBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(0,0,0,16,32,16);
    public FuelCrucibleBlock(BlockBehaviour.Properties pProperties) {
        super(pProperties);
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPE;
    }


    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext){
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState){
        return RenderShape.MODEL;
    }




    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pLevel.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (pLevel.getBlockEntity(pPos) instanceof FuelCrucibleEntity blockEntity) {
            ItemStack stackInHand = pPlayer.getItemInHand(pHand);

            // --- INSERTION ---
            if (!stackInHand.isEmpty()) {
                ItemStack copy = stackInHand.copy();
                copy.setCount(1); // Insert 1 at a time per click

                ItemStack remaining = ItemHandlerHelper.insertItem(blockEntity.getItemHandler(), copy, false);

                if (remaining.isEmpty()) {
                    stackInHand.shrink(1);
                    pLevel.playSound(null, pPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, pLevel.random.nextFloat() * 0.1F + 0.9F);
                    return InteractionResult.SUCCESS;
                }
            }
            // --- EXTRACTION ---
            else {
                ItemStack extracted = blockEntity.getItemHandler().extractItem(0, 1, false);
                if (!extracted.isEmpty()) {
                    pPlayer.getInventory().placeItemBackInInventory(extracted);
                    pLevel.playSound(null, pPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.5F, pLevel.random.nextFloat() * 0.1F + 0.9F);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    // BUG FIX 1: It was returning a RefinementCauldronEntity!
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new FuelCrucibleEntity(pPos, pState);
    }

    // BUG FIX 2: It was checking for a RefinementCauldronEntity!
    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if (blockEntity instanceof FuelCrucibleEntity crucibleEntity) {
                // Drops the fuel item on the ground when the block is broken
                net.minecraft.world.Containers.dropItemStack(pLevel, pPos.getX(), pPos.getY(), pPos.getZ(),
                        crucibleEntity.getItemHandler().getStackInSlot(0));
            }
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        // For now, we only want the server to handle the crafting timer and logic.
        if (pLevel.isClientSide()) {
            return null; // We can add a client-side ticker here later for your particle animations!
        }

        // This links the block to the tick method inside your BlockEntity
        return createTickerHelper(pBlockEntityType, blockentities.FUEL_CRUCIBLE_BE.get(),
                FuelCrucibleEntity::tick);
    }
}
