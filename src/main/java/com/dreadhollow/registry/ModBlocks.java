package com.dreadhollow.registry;

import com.dreadhollow.DreadHollow;
import com.dreadhollow.block.RitualCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, DreadHollow.MODID);

    public static final RegistryObject<Block> RITUAL_CANDLE =
            BLOCKS.register("ritual_candle", RitualCandleBlock::new);
}
