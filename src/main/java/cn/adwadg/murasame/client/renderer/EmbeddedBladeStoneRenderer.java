package cn.adwadg.murasame.client.renderer;

import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EmbeddedBladeStoneRenderer implements BlockEntityRenderer<EmbeddedBladeStoneEntity> {
    private final ItemRenderer itemRenderer;

    public EmbeddedBladeStoneRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(
            EmbeddedBladeStoneEntity entity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        Level level = entity.getLevel();
        ItemStack blade = entity.getBladeStack();
        if (level == null || blade.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.3D, 0.5D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(135.0F));
        poseStack.scale(1.0F, 1.2F, 1.0F);
        this.itemRenderer.renderStatic(
                blade,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                buffer,
                level,
                (int) entity.getBlockPos().asLong()
        );
        poseStack.popPose();
    }
}
