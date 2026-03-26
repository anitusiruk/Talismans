package net.samdwu.qitalisman.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.samdwu.qitalisman.blocks.blocks; // Ensure this imports your registered blocks!

public class UnformedAltarBlock extends Block {

    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public UnformedAltarBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    // --- THE AUTO-ASSEMBLY RADAR ---
    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
        if (!pLevel.isClientSide()) {
            tryFormMultiblock(pLevel, pPos);
        }
        super.onPlace(pState, pLevel, pPos, pOldState, pIsMoving);
    }

    private void tryFormMultiblock(Level level, BlockPos startPos) {
        int minX = startPos.getX();
        int maxX = startPos.getX();
        int minZ = startPos.getZ();
        int maxZ = startPos.getZ();
        int y = startPos.getY();

        // 1. Expand outward to find the edges of the placed blocks
        while (isAltarPart(level, new BlockPos(minX - 1, y, startPos.getZ()))) minX--;
        while (isAltarPart(level, new BlockPos(maxX + 1, y, startPos.getZ()))) maxX++;
        while (isAltarPart(level, new BlockPos(startPos.getX(), y, minZ - 1))) minZ--;
        while (isAltarPart(level, new BlockPos(startPos.getX(), y, maxZ + 1))) maxZ++;

        int widthX = maxX - minX + 1;
        int widthZ = maxZ - minZ + 1;

        // 2. Validate: Must be a perfect square, must be odd (3x3, 5x5, etc.)
        if (widthX == widthZ && widthX % 2 != 0 && widthX >= 3) {

            // 3. Verify the grid is completely solid (no missing holes in the middle)
            boolean isSolid = true;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (!isAltarPart(level, new BlockPos(x, y, z))) {
                        isSolid = false;
                        break;
                    }
                }
            }

            // 4. Transform the Matrix!
            if (isSolid) {
                int centerX = minX + (widthX / 2);
                int centerZ = minZ + (widthZ / 2);
                BlockPos centerPos = new BlockPos(centerX, y, centerZ);

                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        BlockPos currentPos = new BlockPos(x, y, z);

                        if (currentPos.equals(centerPos)) {
                            // Place the Brain in the exact center
                            level.setBlockAndUpdate(currentPos, blocks.CORE_ALTAR.get().defaultBlockState());
                        } else {
                            // Convert everything else to Auxiliary edges
                            level.setBlockAndUpdate(currentPos, blocks.AUXILLARY_ALTAR.get().defaultBlockState());
                        }
                    }
                }

                // Play a booming sound to let the player know the ritual altar has awakened!
                level.playSound(null, centerPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
    }

    // Helper method to check if a block is part of the altar family
    private boolean isAltarPart(Level level, BlockPos pos) {
        Block b = level.getBlockState(pos).getBlock();
        return b == blocks.UNFORMED_ALTAR.get() ||
                b == blocks.CORE_ALTAR.get() ||
                b == blocks.AUXILLARY_ALTAR.get();
    }
}