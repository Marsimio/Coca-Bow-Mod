package com.marsim.cocasbows.item;

import com.marsim.cocasbows.entities.CocasBowsArrowData;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

import java.util.List;

public class CustomBow extends BowItem {
    private final int pierceBonus;
    private final double damageBonus;
    private final float drawDuration;
    private final float gravityModifier;
    private final float accuracyBonus;
    private final float arrowScale;

    public CustomBow(Properties properties, int pierceBonus, double damageBonus, float drawDuration, float gravityModifier, float accuracyBonus, float arrowScale) {
        super(properties);
        this.pierceBonus = pierceBonus;
        this.damageBonus = damageBonus;
        this.drawDuration = drawDuration;
        this.gravityModifier = gravityModifier;
        this.accuracyBonus = accuracyBonus;
        this.arrowScale = arrowScale;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        if (entityLiving instanceof Player player) {
            ItemStack itemstack = player.getProjectile(stack);
            if (!itemstack.isEmpty()) {
                int i = this.getUseDuration(stack, entityLiving) - timeLeft;
                i = EventHooks.onArrowLoose(stack, level, player, i, !itemstack.isEmpty());
                if (i < 0) {
                    return;
                }

                float f = getCustomPowerForTime(i);
                if (!((double)f < 0.1)) {
                    List<ItemStack> list = draw(stack, itemstack, player);
                    if (level instanceof ServerLevel) {
                        ServerLevel serverlevel = (ServerLevel)level;
                        if (!list.isEmpty()) {
                            float velocity = f * (3.0F);
                            float inaccuracy = Math.max(0.00F, 1.0F - this.accuracyBonus);

                            this.shoot(
                                    serverlevel,
                                    player,
                                    player.getUsedItemHand(),
                                    stack,
                                    list,
                                    velocity,
                                    inaccuracy,
                                    f == 1.0F,
                                    null
                            );
                        }
                    }

                    level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + f * 0.5F);
                    player.awardStat(Stats.ITEM_USED.get(this));
                }
            }
        }

    }

    float getCustomPowerForTime(int charge) {
        float f = (float)charge / drawDuration;
        f = (f * f + f * 2.0F) / 3.0F;
        if (f > 1.0F) {
            f = 1.0F;
        }

        return f;
    }

    @Override
    protected Projectile createProjectile(
            Level level,
            LivingEntity shooter,
            ItemStack weapon,
            ItemStack ammo,
            boolean isCrit
    ) {
        Item item = ammo.getItem();

        ArrowItem arrowItem;
        if (item instanceof ArrowItem arrow) {
            arrowItem = arrow;
        } else {
            arrowItem = (ArrowItem) Items.ARROW;
        }

        ItemStack modifiedWeapon = weapon.copy();

        Holder<Enchantment> piercing = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.PIERCING);

        int pierceLevel = weapon.getEnchantmentLevel(piercing) + this.pierceBonus;

        if (pierceLevel > 0) {
            modifiedWeapon.enchant(piercing, pierceLevel);
        }

        AbstractArrow arrow = arrowItem.createArrow(level, ammo, shooter, modifiedWeapon);

        if (arrow instanceof CocasBowsArrowData arrowData) {
            arrowData.cocasbows$setGravityModifier(this.gravityModifier);
            arrowData.cocasbows$setArrowScale(this.arrowScale);
        }

        if (isCrit) {
            arrow.setCritArrow(true);
        }

        arrow.setBaseDamage(arrow.getBaseDamage() + this.damageBonus);

        return this.customArrow(arrow, ammo, modifiedWeapon);
    }

    public float getArrowScale() {
        return this.arrowScale;
    }

    public float getDrawDuration() {
        return this.drawDuration;
    }

}