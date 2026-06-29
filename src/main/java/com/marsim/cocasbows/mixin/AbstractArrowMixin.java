package com.marsim.cocasbows.mixin;

import com.marsim.cocasbows.entities.CocasBowsArrowData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin implements CocasBowsArrowData {
    @Unique
    private static final EntityDataAccessor<Float> COCASBOWS_GRAVITY_MODIFIER =
            SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.FLOAT);

    @Unique
    private static final EntityDataAccessor<Float> COCASBOWS_ARROW_SCALE =
            SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.FLOAT);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void cocasbows$defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(COCASBOWS_GRAVITY_MODIFIER, 1.0F);
        builder.define(COCASBOWS_ARROW_SCALE, 1.0F);
    }

    @Override
    public void cocasbows$setGravityModifier(float gravityModifier) {
        ((AbstractArrow) (Object) this).getEntityData().set(COCASBOWS_GRAVITY_MODIFIER, gravityModifier);
    }

    @Override
    public float cocasbows$getGravityModifier() {
        return ((AbstractArrow) (Object) this).getEntityData().get(COCASBOWS_GRAVITY_MODIFIER);
    }

    @Override
    public void cocasbows$setArrowScale(float arrowScale) {
        ((AbstractArrow) (Object) this).getEntityData().set(COCASBOWS_ARROW_SCALE, arrowScale);
    }

    @Override
    public float cocasbows$getArrowScale() {
        return ((AbstractArrow) (Object) this).getEntityData().get(COCASBOWS_ARROW_SCALE);
    }

    @Inject(method = "getDefaultGravity", at = @At("HEAD"), cancellable = true)
    private void cocasbows$getDefaultGravity(CallbackInfoReturnable<Double> cir) {
        float gravityModifier = this.cocasbows$getGravityModifier();

        if (gravityModifier != 1.0F) {
            cir.setReturnValue(0.05D * gravityModifier);
        }
    }
}