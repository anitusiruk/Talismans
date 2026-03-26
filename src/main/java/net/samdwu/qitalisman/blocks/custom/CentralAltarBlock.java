package net.samdwu.qitalisman.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.samdwu.qitalisman.blocks.entity.CentralAltarEntity;
import net.samdwu.qitalisman.blocks.entity.blockentities;
import org.jetbrains.annotations.Nullable;

public class CentralAltarBlock extends BaseEntityBlock {

    // Adjust this bounding box to match your Blockbench model!
    // If it's a standard full block size, 0 to 16 is perfect.
    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public CentralAltarBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        // Tells Minecraft to render your awesome Blockbench model!
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        // Links the Block to the Brain
        return new CentralAltarEntity(pPos, pState);
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (!pLevel.isClientSide() && pHand == InteractionHand.MAIN_HAND) {
            BlockEntity entity = pLevel.getBlockEntity(pPos);

            if (entity instanceof CentralAltarEntity altarEntity) {
                // Let the player check how much Qi is stored in the brain!
                pPlayer.sendSystemMessage(Component.literal("Altar Qi: " + altarEntity.getQi() + " / " + altarEntity.getMaxQi()));
            }
        }
        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        // Returns the ticker for BOTH Server (Scanning logic) and Client (Laser Animation)
        return createTickerHelper(pBlockEntityType, blockentities.CENTRAL_ALTAR_BE.get(), CentralAltarEntity::tick);
    }
}