package net.samdwu.qitalisman.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CentralAltarEntity extends BlockEntity {

    private int qi = 0;
    private final int MAX_QI = 2000;

    // We only need to know WHERE to shoot now!
    private BlockPos targetCondenser = null;

    public CentralAltarEntity(BlockPos pPos, BlockState pBlockState) {
        super(blockentities.CENTRAL_ALTAR_BE.get(), pPos, pBlockState);
    }

    public int getQi() {
        return qi;
    }

    public int getMaxQi() {
        return MAX_QI;
    }

    public void addQi(int amount) {
        this.qi = Math.min(this.qi + amount, MAX_QI);
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, CentralAltarEntity pEntity) {

        // =========================================
        // CLIENT SIDE: Draw the Laser Beam!
        // =========================================
        // =========================================
        // CLIENT SIDE: Draw the Arcing Projectiles!
        // =========================================
        if (pLevel.isClientSide()) {
            if (pEntity.targetCondenser != null && pEntity.qi > 0) {

                double startX = pPos.getX() + 0.5;
                double startY = pPos.getY() + 1.2;
                double startZ = pPos.getZ() + 0.5;

                double endX = pEntity.targetCondenser.getX() + 0.5;
                double endY = pEntity.targetCondenser.getY() + 0.5;
                double endZ = pEntity.targetCondenser.getZ() + 0.5;

                long time = pLevel.getGameTime();

                // We will shoot 3 distinct pulses that chase each other through the air
                for (int p = 0; p < 3; p++) {

                    // Space the pulses out evenly (33% apart)
                    float offset = p * 0.33f;

                    // Creates a moving progress value from 0.0 to 1.0 that loops every 20 ticks
                    float t = ((time % 80) / 80.0f) + offset;
                    if (t > 1.0f) t -= 1.0f; // Wrap the loop around

                    // Draw the dense "head" and the trailing "tail" of the projectile
                    for (int i = 0; i < 12; i++) {

                        // Push the tail particles slightly backwards along the path
                        float tailT = t - (i * 0.015f);
                        if (tailT < 0 || tailT > 1) continue; // Hide it if it hasn't fired yet or already hit

                        double lerpX = startX + (endX - startX) * tailT;
                        double lerpZ = startZ + (endZ - startZ) * tailT;

                        // THE ARC: Math.sin creates the perfect parabola curve!
                        double arcHeight = 2.5; // How high the projectile shoots up into the air
                        double lerpY = startY + (endY - startY) * tailT + (Math.sin(tailT * Math.PI) * arcHeight);

                        // DENSITY: Make the head thick and dense, and taper the tail off
                        double thickness = 0.25 * (1.0 - (i / 12.0));

                        // Add some jitter so it's a 3D cluster, not a flat 1D string of particles
                        double jitterX = (pLevel.random.nextDouble() - 0.5) * thickness;
                        double jitterY = (pLevel.random.nextDouble() - 0.5) * thickness;
                        double jitterZ = (pLevel.random.nextDouble() - 0.5) * thickness;

                        pLevel.addParticle(DustParticleOptions.REDSTONE, lerpX + jitterX, lerpY + jitterY, lerpZ + jitterZ, 0, 0, 0);
                    }
                }
            }
            return;
        }

        // =========================================
        // SERVER SIDE: 1-by-1 Drain Logic
        // =========================================
        if (pEntity.qi > 0) {

            // PHASE 1: SCANNING
            if (pEntity.targetCondenser == null) {
                if (pLevel.getGameTime() % 20 == 0) {
                    int radius = 15;
                    for (BlockPos searchPos : BlockPos.betweenClosed(pPos.offset(-radius, -radius, -radius), pPos.offset(radius, radius, radius))) {
                        BlockEntity foundEntity = pLevel.getBlockEntity(searchPos);

                        if (foundEntity instanceof QiCondenserEntity condenser && condenser.getQi() < condenser.getMaxQi()) {
                            // Lock on and tell the client to start the visual beam!
                            pEntity.targetCondenser = searchPos;
                            pLevel.sendBlockUpdated(pPos, pState, pState, 3);
                            break;
                        }
                    }
                }
            }
            // PHASE 2: CONTINUOUS DRAINING
            else {
                BlockEntity targetBE = pLevel.getBlockEntity(pEntity.targetCondenser);

                if (targetBE instanceof QiCondenserEntity condenser && condenser.getQi() < condenser.getMaxQi()) {

                    // TRANSFER SPEED: % 2 == 0 means it transfers 1 Qi every 2 ticks (10 Qi per second).
                    // Change to % 1 == 0 for faster (20/sec), or % 4 == 0 for slower (5/sec)!
                    if (pLevel.getGameTime() % 2 == 0) {
                        pEntity.qi -= 1;
                        condenser.addQi(1);
                        pEntity.setChanged(); // Save the new number to the chunk
                    }

                } else {
                    // Target is full or was broken. Break the lock and turn off the beam.
                    pEntity.targetCondenser = null;
                    pLevel.sendBlockUpdated(pPos, pState, pState, 3);
                }
            }
        }
        // If we ran out of Qi, shut the beam off
        else if (pEntity.targetCondenser != null) {
            pEntity.targetCondenser = null;
            pLevel.sendBlockUpdated(pPos, pState, pState, 3);
        }
    }

    // --- SAVE AND LOAD ---
    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.putInt("altar_qi", this.qi);
        if (this.targetCondenser != null) {
            pTag.put("target_condenser", NbtUtils.writeBlockPos(this.targetCondenser));
        }
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        this.qi = pTag.getInt("altar_qi");
        if (pTag.contains("target_condenser")) {
            this.targetCondenser = NbtUtils.readBlockPos(pTag.getCompound("target_condenser"));
        } else {
            this.targetCondenser = null;
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
}