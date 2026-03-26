package net.samdwu.qitalisman.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.samdwu.qitalisman.blocks.entity.QiCondenserEntity;

public class QiCondenserRenderer implements BlockEntityRenderer<QiCondenserEntity> {

    public QiCondenserRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(QiCondenserEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {

        pPoseStack.pushPose();

        // 1. Get the game time for the animation
        long time = pBlockEntity.getLevel().getGameTime();

        // 2. The Bobbing Math
        float bobbingOffset = (float) Math.sin((time + pPartialTick) / 10.0f) * 0.1f;

        // 3. Move the block up and down
        pPoseStack.translate(0, bobbingOffset, 0);

        // 4. THE FIX: Extract the model and force it to render!
        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        BlockState state = pBlockEntity.getBlockState();
        BakedModel model = blockRenderer.getBlockModel(state);

        // This ensures transparency/glass renders correctly if your model has it
        RenderType renderType = ItemBlockRenderTypes.getRenderType(state, false);
        VertexConsumer vertexConsumer = pBufferSource.getBuffer(renderType);

        blockRenderer.getModelRenderer().renderModel(
                pPoseStack.last(),
                vertexConsumer,
                state,
                model,
                1.0F, 1.0F, 1.0F, // RGB Color Tint (1.0 = normal colors)
                pPackedLight,
                pPackedOverlay,
                ModelData.EMPTY,
                renderType
        );

        pPoseStack.popPose();
    }
}