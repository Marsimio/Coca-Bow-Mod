package com.marsim.cocasbows;

import com.marsim.cocasbows.item.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = CocasBows.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = CocasBows.MODID, value = Dist.CLIENT)
public class CocasBowsClient {
    public CocasBowsClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        CocasBows.LOGGER.info("HELLO FROM CLIENT SETUP");
        CocasBows.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

        event.enqueueWork(() -> {
            registerBowProperties(ModItems.IRON_BOW);
            registerBowProperties(ModItems.GOLD_BOW);
            registerBowProperties(ModItems.DIAMOND_BOW);
            registerBowProperties(ModItems.NETHERITE_BOW);
        });
    }

    private static void registerBowProperties(java.util.function.Supplier<? extends net.minecraft.world.item.Item> bow) {
        ItemProperties.register(
                bow.get(),
                ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, entity, seed) -> {
                    if (entity == null) {
                        return 0.0F;
                    }

                    return entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F;
                }
        );

        ItemProperties.register(
                bow.get(),
                ResourceLocation.withDefaultNamespace("pull"),
                (stack, level, entity, seed) -> {
                    if (entity == null) {
                        return 0.0F;
                    }

                    if (entity.getUseItem() != stack) {
                        return 0.0F;
                    }

                    int charge = stack.getUseDuration(entity) - entity.getUseItemRemainingTicks();

                    if (stack.getItem() instanceof CustomBow customBow) {
                        return (float) charge / customBow.getDrawDuration();
                    }

                    return (float) charge / 20.0F;
                }
        );
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(
                new CustomBowClientExtensions(),
                ModItems.IRON_BOW.get(),
                ModItems.GOLD_BOW.get(),
                ModItems.DIAMOND_BOW.get(),
                ModItems.NETHERITE_BOW.get()
        );
    }

    @SubscribeEvent
    public static void onComputeFovModifierEvent(ComputeFovModifierEvent event) {
        if (!event.getPlayer().isUsingItem()) {
            return;
        }

        if (!(event.getPlayer().getUseItem().getItem() instanceof CustomBow customBow)) {
            return;
        }

        float fovModifier = 1.0F;

        int ticksUsingItem = event.getPlayer().getTicksUsingItem();
        float deltaTicks = (float) ticksUsingItem / customBow.getDrawDuration();

        if (deltaTicks > 1.0F) {
            deltaTicks = 1.0F;
        } else {
            deltaTicks *= deltaTicks;
        }

        fovModifier *= 1.0F - deltaTicks * 0.15F;

        event.setNewFovModifier(fovModifier);
    }
}

