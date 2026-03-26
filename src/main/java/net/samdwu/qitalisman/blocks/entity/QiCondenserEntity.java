package net.samdwu.qitalisman.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.samdwu.qitalisman.blocks.entity.blockentities;
import org.jetbrains.annotations.Nullable;

public class QiCondenserEntity extends BlockEntity {

    // 1. The Qi Variables
    private int qi = 0;
    private final int MAX_QI = 1000;

    public QiCondenserEntity(BlockPos pPos, BlockState pBlockState) {
        super(blockentities.QI_CONDENSER_BE.get(), pPos, pBlockState);
    }

    // ---------------------------------------------------------
    // NEW: METHODS CALLED BY THE CAULDRON
    // ---------------------------------------------------------

    public boolean hasEnoughQi(int amountRequired) {
        return this.qi >= amountRequired;
    }

    public void drainQi(int amount) {
        // We route this to your existing removeQi method since it
        // already handles the math and client syncing perfectly!
        this.removeQi(amount);
    }

    // ---------------------------------------------------------

    // 2. Qi Getters and Setters
    public int getQi() {
        return qi;
    }

    public int getMaxQi() {
        return MAX_QI;
    }

    public void addQi(int amount) {
        this.qi = Math.min(this.qi + amount, MAX_QI);
        setChanged(); // Tells the chunk to save
        // Syncs the new number to the client for rendering/particles
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    public void removeQi(int amount) {
        this.qi = Math.max(this.qi - amount, 0);
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    // 3. Save and Load Data (NBT)
    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.putInt("stored_qi", this.qi);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        this.qi = pTag.getInt("stored_qi");
    }

    // 4. Client Sync Methods
    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, QiCondenserEntity pBlockEntity) {
        // Only spawn particles on the client side, and only if we actually have Qi!
        if (pLevel.isClientSide() && pBlockEntity.getQi() > 0) {

            RandomSource random = pLevel.getRandom();

            // Calculate fill percentage (0.0 to 1.0)
            float fillPercentage = (float) pBlockEntity.getQi() / pBlockEntity.getMaxQi();

            // The fuller it is, the higher chance a particle spawns this tick
            // If it's 100% full, it has a 50% chance to spawn a particle every single tick (very active)
            if (random.nextFloat() < (fillPercentage * 0.5f)) {

                // Randomize position slightly inside the block
                double x = pPos.getX() + 0.2D + random.nextDouble() * 0.6D;
                double y = pPos.getY() + 0.2D + random.nextDouble() * 0.6D; // Adjust Y if your model is shorter
                double z = pPos.getZ() + 0.2D + random.nextDouble() * 0.6D;

                // Spawn standard redstone dust particle
                for(int i = 0; i < 5; i++) {
                    pLevel.addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }
}