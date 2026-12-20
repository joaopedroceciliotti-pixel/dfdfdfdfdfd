package com.dreadhollow.registry;

import com.dreadhollow.DreadHollow;
import com.dreadhollow.item.SanityTonicItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DreadHollow.MODID);

    public static final RegistryObject<Item> RITUAL_CANDLE =
            ITEMS.register("ritual_candle", () -> new BlockItem(ModBlocks.RITUAL_CANDLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> SANITY_TONIC =
            ITEMS.register("sanity_tonic", () -> new SanityTonicItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> STALKER_SPAWN_EGG =
            ITEMS.register("stalker_spawn_egg",
                    () -> new ForgeSpawnEggItem(ModEntities.STALKER, 0x1b1b1b, 0xe8e8e8, new Item.Properties()));

    public static final RegistryObject<Item> WATCHER_SPAWN_EGG =
            ITEMS.register("watcher_spawn_egg",
                    () -> new ForgeSpawnEggItem(ModEntities.WATCHER, 0x050505, 0xb01010, new Item.Properties()));
}
