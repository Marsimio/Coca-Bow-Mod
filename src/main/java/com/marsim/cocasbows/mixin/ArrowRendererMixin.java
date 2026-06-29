package com.marsim.cocasbows.mixin;

import com.marsim.cocasbows.entities.CocasBowsArrowData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArrowRenderer.class)
public abstract class ArrowRendererMixin {
    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void cocasbows$scaleArrow(
            AbstractArrow entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            CallbackInfo ci
    ) {
        if (entity instanceof CocasBowsArrowData arrowData) {
            float scale = arrowData.cocasbows$getArrowScale();

            if (scale != 1.0F) {
                poseStack.scale(scale, scale, scale);
            }
        }
    }
}