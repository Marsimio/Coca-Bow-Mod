package com.marsim.cocasbows.item;

import com.marsim.cocasbows.CocasBows;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CocasBows.MODID);

    public static final Supplier<Item> IRON_BOW =
            ITEMS.registerItem(
                    "iron_bow",
                    properties -> new CustomBow(properties, 0, 0.0D, 15F, 1f, 2f, 1f),
                    new Item.Properties().durability(384)
            );

    public static final Supplier<Item> GOLD_BOW =
            ITEMS.registerItem(
                    "gold_bow",
                    properties -> new CustomBow(properties, 0, 0.0D, 10F, 1f, -0.7f, 1f),
                    new Item.Properties().durability(128)
            );

    public static final Supplier<Item> DIAMOND_BOW =
            ITEMS.registerItem(
                    "diamond_bow",
                    properties -> new CustomBow(properties, 0, 1.0D, 20F, 1f, 0f, 1f),
                    new Item.Properties().durability(768)
            );

    public static final Supplier<Item> NETHERITE_BOW =
            ITEMS.registerItem(
                    "netherite_bow",
                    properties -> new CustomBow(properties, 1, 1.0D, 15F, 1f, 1f, 1f),
                    new Item.Properties().durability(1024).fireResistant()
            );
}
