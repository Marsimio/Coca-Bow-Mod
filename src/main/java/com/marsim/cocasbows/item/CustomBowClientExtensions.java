package com.marsim.cocasbows.item;

import com.marsim.cocasbows.item.CustomBow;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class CustomBowClientExtensions implements IClientItemExtensions {
    @Override
    public boolean applyForgeHandTransform(
            PoseStack poseStack,
            LocalPlayer player,
            HumanoidArm arm,
            ItemStack stack,
            float partialTick,
            float equipProcess,
            float swingProcess
    ) {
        if (!player.isUsingItem() || player.getUseItem() != stack) {
            return false;
        }

        if (!(stack.getItem() instanceof CustomBow customBow)) {
            return false;
        }

        int k = arm == HumanoidArm.RIGHT ? 1 : -1;

        poseStack.translate((float) k * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        poseStack.translate((float) k * -0.2785682F, 0.18344387F, 0.15731531F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-13.935F));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) k * 35.3F));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) k * -9.785F));

        float charge = (float) stack.getUseDuration(player)
                - ((float) player.getUseItemRemainingTicks() - partialTick + 1.0F);

        float pull = charge / customBow.getDrawDuration();
        pull = (pull * pull + pull * 2.0F) / 3.0F;

        if (pull > 1.0F) {
            pull = 1.0F;
        }

        if (pull > 0.1F) {
            float shake = Mth.sin((charge - 0.1F) * 1.3F);
            float shakeStrength = pull - 0.1F;
            float shakeOffset = shake * shakeStrength;

            poseStack.translate(0.0F, shakeOffset * 0.004F, 0.0F);
        }

        poseStack.translate(0.0F, 0.0F, pull * 0.04F);
        poseStack.scale(1.0F, 1.0F, 1.0F + pull * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees((float) k * 45.0F));

        return true;
    }
}