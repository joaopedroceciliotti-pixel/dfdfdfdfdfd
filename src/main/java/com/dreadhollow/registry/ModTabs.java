package com.dreadhollow.registry;

import com.dreadhollow.DreadHollow;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DreadHollow.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dreadhollow"))
                    .icon(() -> new ItemStack(ModItems.SANITY_TONIC.get()))
                    .displayItems((params, out) -> {
                        out.accept(ModItems.SANITY_TONIC.get());
                        out.accept(ModItems.RITUAL_CANDLE.get());
                        out.accept(ModItems.STALKER_SPAWN_EGG.get());
                        out.accept(ModItems.WATCHER_SPAWN_EGG.get());
                    })
                    .build());
}
