package com.example;

import com.example.items.kunai.KunaiProjectile;
import com.example.items.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class KunaiRenderer extends EntityRenderer<KunaiProjectile> {

    private final ItemRenderer itemRenderer;

    public KunaiRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(KunaiProjectile entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        // 1. Масштаб
        poseStack.scale(0.5f, 0.5f, 0.5f);

        // 2. РАСЧЕТ ПОВОРОТА (Только один раз!)
        // Yaw - поворот влево/вправо
        float yaw = net.minecraft.util.Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));

        // Pitch - поворот вверх/вниз
        float pitch = net.minecraft.util.Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));

        // 3. ФИЗИЧЕСКАЯ КОРРЕКЦИЯ МОДЕЛИ
        // Чтобы кунай не летел плашмя и не смотрел в угол (как на твоих скринах)
        poseStack.mulPose(Axis.XP.rotationDegrees(-15.0F)); // Кладем горизонтально
        poseStack.mulPose(Axis.YP.rotationDegrees(0.0F));  // Направляем острие вперед
        poseStack.mulPose(Axis.ZP.rotationDegrees(-39.0F));  // Выравниваем наклон "в угол"

        // 4. СМЕЩЕНИЕ (чтобы втыкался лезвием)
        poseStack.translate(0.1, 0, 0);

        // 5. САМ РЕНДЕР
        itemRenderer.renderStatic(
                new ItemStack(ModItems.KUNAI),
                ItemDisplayContext.NONE,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(KunaiProjectile entity) {
        return new ResourceLocation("jitsufight", "textures/entity/kunai_projectile.png");
    }
}