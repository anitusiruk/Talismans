package net.samdwu.qitalisman.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.samdwu.qitalisman.blocks.entity.QiCondenserEntity;
import net.samdwu.qitalisman.blocks.entity.RefinementCauldronEntity;
import net.samdwu.qitalisman.blocks.entity.blockentities;
import org.jetbrains.annotations.Nullable;

public class QiCondenserBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(0,0,0,16,15,16);
    public QiCondenserBlock(Properties pProperties) {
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
        return RenderShape.INVISIBLE;
    }



    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pHand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        if (!pLevel.isClientSide() && pLevel.getBlockEntity(pPos) instanceof QiCondenserEntity condenserEntity) {
            ItemStack stackInHand = pPlayer.getItemInHand(pHand);

            // Check if holding Redstone Dust AND there is room for more Qi
            if (stackInHand.is(Items.REDSTONE) && condenserEntity.getQi() < condenserEntity.getMaxQi()) {

                condenserEntity.addQi(100);

                if (!pPlayer.isCreative()) {
                    stackInHand.shrink(1);
                }

                // Play a magical ding sound
                pLevel.playSound(null, pPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
                pPlayer.sendSystemMessage(Component.literal("Added 100 Qi! Current: " + condenserEntity.getQi() + "/" + condenserEntity.getMaxQi()));
                return InteractionResult.SUCCESS;

            } else if (stackInHand.isEmpty()) {
                // Empty hand just checks the value
                pPlayer.sendSystemMessage(Component.literal("Current Qi: " + condenserEntity.getQi() + " / " + condenserEntity.getMaxQi()));
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    // BUG FIX 1: It was returning a RefinementCauldronEntity!
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new QiCondenserEntity(pPos, pState);
    }

    // BUG FIX 2: It was checking for a RefinementCauldronEntity!
    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        // For now, we only want the server to handle the crafting timer and logic.


        // This links the block to the tick method inside your BlockEntity
        return createTickerHelper(pBlockEntityType, blockentities.QI_CONDENSER_BE.get(),
                QiCondenserEntity::tick);
    }
}
