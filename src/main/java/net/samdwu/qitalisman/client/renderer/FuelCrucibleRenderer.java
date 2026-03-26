package net.samdwu.qitalisman.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.samdwu.qitalisman.blocks.entity.FuelCrucibleEntity;

public class FuelCrucibleRenderer implements BlockEntityRenderer<FuelCrucibleEntity> {

    public FuelCrucibleRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FuelCrucibleEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {

        ItemStack stack = pBlockEntity.getItemHandler().getStackInSlot(0);

        // Only render if there is fuel inside
        if (!stack.isEmpty()) {
            // Get the game time so the animation is smooth
            long time = pBlockEntity.getLevel().getGameTime();

            pPoseStack.pushPose();

            // 1. Move to the center and up into the 2nd block space
            pPoseStack.translate(0.5f, 1.70f, 0.5f);

            // 2. Spin the item perfectly in place!
            // The "4f" controls the speed. Change it to 2f for slower, 8f for faster.
            pPoseStack.mulPose(Axis.YP.rotationDegrees((time + pPartialTick) * 4f));

            // 3. Scale it
            pPoseStack.scale(0.5f, 0.5f, 0.5f);

            // 4. Render the item
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, pPackedLight, pPackedOverlay, pPoseStack, pBufferSource, pBlockEntity.getLevel(), 1);

            pPoseStack.popPose();
        }
    }
}