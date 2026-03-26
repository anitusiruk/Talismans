package net.samdwu.qitalisman.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.ItemStackHandler;
import net.samdwu.qitalisman.blocks.entity.RefinementCauldronEntity;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class RefinementCauldronRenderer implements BlockEntityRenderer<RefinementCauldronEntity> {
    public RefinementCauldronRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RefinementCauldronEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {

        // ==========================================
        // 1. RENDER FLUID (Voxel Step Method)
        // ==========================================
        FluidStack fluidStack = pBlockEntity.getFluidTank().getFluid();
        if (!fluidStack.isEmpty()) {
            IClientFluidTypeExtensions fluidTypeExtensions = IClientFluidTypeExtensions.of(fluidStack.getFluid());
            ResourceLocation stillTexture = fluidTypeExtensions.getStillTexture(fluidStack);
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(stillTexture);

            int tintColor = fluidTypeExtensions.getTintColor(fluidStack);
            float a = ((tintColor >> 24) & 0xFF) / 255f;
            float r = ((tintColor >> 16) & 0xFF) / 255f;
            float g = ((tintColor >> 8) & 0xFF) / 255f;
            float b = (tintColor & 0xFF) / 255f;

            float capacity = pBlockEntity.getFluidTank().getCapacity();
            float amount = fluidStack.getAmount();
            float pct = amount / capacity;

            // The lowest and highest pixel levels the water can reach
            float minHeight = 3f / 16f;

            // FIX 1: Reduced from 14f to 13.75f to pull it 1/4th of a pixel down from the rim
            float maxHeight = 13.75f / 16f;
            float height = minHeight + ((maxHeight - minHeight) * pct);

            float minX, maxX, minZ, maxZ;

            // --- LOOKUP TABLE ---
            if (height <= 6f / 16f) {
                // Bottom Tier (Inner width: 8x8)
                minX = 4f / 16f; maxX = 12f / 16f;
                minZ = 4f / 16f; maxZ = 12f / 16f;
            } else if (height <= 10f / 16f) {
                // FIX 2: Middle Tier expanded by 1 pixel in every direction
                // (Shifted from 3->2 and 13->14. Inner width is now 12x12)
                minX = 2f / 16f; maxX = 14f / 16f;
                minZ = 2f / 16f; maxZ = 14f / 16f;
            } else {
                // Top Tier (Inner width: 12x12)
                minX = 2f / 16f; maxX = 14f / 16f;
                minZ = 2f / 16f; maxZ = 14f / 16f;
            }

            // Map the UVs dynamically based on the current width
            float u0 = sprite.getU(minX * 16);
            float u1 = sprite.getU(maxX * 16);
            float v0 = sprite.getV(minZ * 16);
            float v1 = sprite.getV(maxZ * 16);

            VertexConsumer vertexBuilder = pBufferSource.getBuffer(RenderType.translucent());
            Matrix4f pose = pPoseStack.last().pose();

            vertexBuilder.vertex(pose, minX, height, minZ).color(r, g, b, a).uv(u0, v0).uv2(pPackedLight).normal(0, 1, 0).endVertex();
            vertexBuilder.vertex(pose, minX, height, maxZ).color(r, g, b, a).uv(u0, v1).uv2(pPackedLight).normal(0, 1, 0).endVertex();
            vertexBuilder.vertex(pose, maxX, height, maxZ).color(r, g, b, a).uv(u1, v1).uv2(pPackedLight).normal(0, 1, 0).endVertex();
            vertexBuilder.vertex(pose, maxX, height, minZ).color(r, g, b, a).uv(u1, v0).uv2(pPackedLight).normal(0, 1, 0).endVertex();
        }

        // ==========================================
        // 2. RENDER ORBITING ITEMS
        // ==========================================
        ItemStackHandler handler = pBlockEntity.getItemHandler();
        List<ItemStack> itemsToRender = new ArrayList<>();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.isEmpty()) {
                itemsToRender.add(stack);
            }
        }

        // Only run the orbiting math if we actually have items
        if (!itemsToRender.isEmpty()) {
            long time = pBlockEntity.getLevel().getGameTime();
            float anglePerItem = 360f / itemsToRender.size();
            float generalRotation = (time + pPartialTick) * 2f;

            for (int i = 0; i < itemsToRender.size(); i++) {
                pPoseStack.pushPose();

                pPoseStack.translate(0.5f, 1.2f, 0.5f);

                float angle = generalRotation + (i * anglePerItem);
                double radius = 0.4;

                float xOffset = (float) (Math.cos(Math.toRadians(angle)) * radius);
                float zOffset = (float) (Math.sin(Math.toRadians(angle)) * radius);

                pPoseStack.translate(xOffset, 0, zOffset);
                pPoseStack.mulPose(Axis.YP.rotationDegrees((time + pPartialTick) * 4f));
                pPoseStack.scale(0.4f, 0.4f, 0.4f);

                Minecraft.getInstance().getItemRenderer().renderStatic(itemsToRender.get(i), ItemDisplayContext.GROUND, pPackedLight, pPackedOverlay, pPoseStack, pBufferSource, pBlockEntity.getLevel(), 1);

                pPoseStack.popPose();
            }
        }
    }
}
