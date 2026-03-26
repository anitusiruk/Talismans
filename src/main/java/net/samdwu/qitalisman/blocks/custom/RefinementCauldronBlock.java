package net.samdwu.qitalisman.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items; // Added for the placeholder spoon
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.items.ItemHandlerHelper;
import net.samdwu.qitalisman.blocks.entity.RefinementCauldronEntity;
import net.samdwu.qitalisman.blocks.entity.blockentities;
import org.jetbrains.annotations.Nullable;

public class RefinementCauldronBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(0,0,0,16,15,16);

    public RefinementCauldronBlock(Properties pProperties) {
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
    public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new RefinementCauldronEntity(pPos,pState);
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pLevel.getBlockEntity(pPos) instanceof RefinementCauldronEntity blockEntity) {
            ItemStack stackInHand = pPlayer.getItemInHand(pHand);

            // ---------------------------------------------------------
            // 0. NEW: Check for the Activation Spoon FIRST
            // ---------------------------------------------------------
            // TODO: Replace 'Items.STICK' with your actual Spoon item. Example: ModItems.REFINEMENT_SPOON.get()
            if (stackInHand.is(Items.STICK)) {
                if (!pLevel.isClientSide()) {
                    boolean started = blockEntity.attemptStartCrafting();
                    if (started) {
                        pPlayer.sendSystemMessage(Component.literal("You stir the cauldron. The refinement begins..."));
                        pLevel.playSound(null, pPos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                    } else {
                        pPlayer.sendSystemMessage(Component.literal("The cauldron is not ready. Check your Qi, Fuel, Ingredients, or Reagent."));
                    }
                }
                return InteractionResult.sidedSuccess(pLevel.isClientSide);
            }

            // ---------------------------------------------------------
            // 1. Check if the item is a fluid container (like a bucket or bottle)
            // ---------------------------------------------------------
            if (stackInHand.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()) {
                if (FluidUtil.interactWithFluidHandler(pPlayer, pHand, pLevel, pPos, pHit.getDirection())) {
                    pLevel.playSound(null, pPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.sidedSuccess(pLevel.isClientSide);
                }
                // If they click with a bucket but the cauldron is full/empty, do nothing.
                // We return SUCCESS so the game doesn't accidentally insert the bucket as an item.
                return InteractionResult.SUCCESS;
            }

            // 2. Client-side return for items to prevent ghost items
            if (pLevel.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            // ---------------------------------------------------------
            // 3. Try Item Interaction
            // ---------------------------------------------------------

            // --- INSERTION ---
            if (!stackInHand.isEmpty()) {
                ItemStack copy = stackInHand.copy();
                copy.setCount(1);
                ItemStack remaining = ItemHandlerHelper.insertItem(blockEntity.getItemHandler(), copy, false);

                if (remaining.isEmpty()) {
                    stackInHand.shrink(1);
                    pLevel.playSound(null, pPos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, pLevel.random.nextFloat() * 0.1F + 0.9F);
                    return InteractionResult.SUCCESS;
                }
            }
            // --- EXTRACTION ---
            else {
                for (int i = blockEntity.getItemHandler().getSlots() - 1; i >= 0; i--) {
                    if (!blockEntity.getItemHandler().getStackInSlot(i).isEmpty()) {
                        ItemStack extracted = blockEntity.getItemHandler().extractItem(i, 1, false);
                        pPlayer.getInventory().placeItemBackInInventory(extracted);
                        pLevel.playSound(null, pPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.5F, pLevel.random.nextFloat() * 0.1F + 0.9F);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if (blockEntity instanceof RefinementCauldronEntity) {
                ((RefinementCauldronEntity) blockEntity).drops();
            }
        }

        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        if (pLevel.isClientSide()) {
            return null;
        }

        return createTickerHelper(pBlockEntityType, blockentities.REFINEMENT_CAULDRON_BE.get(),
                RefinementCauldronEntity::tick);
    }
}