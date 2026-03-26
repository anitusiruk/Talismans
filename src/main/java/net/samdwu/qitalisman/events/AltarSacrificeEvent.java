package net.samdwu.qitalisman.events;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.samdwu.qitalisman.qitalisman;
import net.samdwu.qitalisman.blocks.blocks;
import net.samdwu.qitalisman.blocks.entity.CentralAltarEntity;

@Mod.EventBusSubscriber(modid = qitalisman.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AltarSacrificeEvent {

    @SubscribeEvent
    public static void onAnimalSacrifice(LivingDeathEvent event) {

        if (event.getEntity() instanceof Animal animal && !animal.level().isClientSide()) {

            ServerLevel level = (ServerLevel) animal.level();
            BlockPos pos = animal.blockPosition();

            // 1. Did it die ON TOP of an altar?
            // (We check the block at its feet, and the block directly below it to be safe)
            BlockState stateAt = level.getBlockState(pos);
            BlockState stateBelow = level.getBlockState(pos.below());

            boolean isOnAltar = isAltarPart(stateAt) || isAltarPart(stateBelow);

            if (isOnAltar) {
                // 2. Find the exact Y-level the altar is resting on
                int altarY = isAltarPart(stateAt) ? pos.getY() : pos.getY() - 1;

                // 3. Scan a flat 5x5 grid ONLY on that specific Y-level to find the Brain
                int radius = 5;
                BlockPos start = new BlockPos(pos.getX() - radius, altarY, pos.getZ() - radius);
                BlockPos end = new BlockPos(pos.getX() + radius, altarY, pos.getZ() + radius);

                for (BlockPos searchPos : BlockPos.betweenClosed(start, end)) {
                    BlockEntity be = level.getBlockEntity(searchPos);

                    if (be instanceof CentralAltarEntity altar) {

                        if (altar.getQi() < altar.getMaxQi()) {

                            // 4. Feed the Brain!
                            altar.addQi(100);

                            level.playSound(null, searchPos, SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 0.3f, 2.0f);

                            level.sendParticles(ParticleTypes.SOUL,
                                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                                    20, 0.2, 0.5, 0.2, 0.1);

                            // Stop searching once the nearest brain is fed
                            return;
                        }
                    }
                }
            }
        }
    }

    // Helper method to keep the code clean
    private static boolean isAltarPart(BlockState state) {
        Block b = state.getBlock();
        // The unformed altar is excluded because it's not a completed ritual!
        return b == blocks.CORE_ALTAR.get() || b == blocks.AUXILLARY_ALTAR.get();
    }
}