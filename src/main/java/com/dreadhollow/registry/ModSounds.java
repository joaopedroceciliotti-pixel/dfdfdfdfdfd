package com.dreadhollow.registry;

import com.dreadhollow.DreadHollow;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, DreadHollow.MODID);

    public static final RegistryObject<SoundEvent> WHISPER = reg("whisper");
    public static final RegistryObject<SoundEvent> STALKER_AMBIENT = reg("stalker_ambient");
    public static final RegistryObject<SoundEvent> STALKER_HURT = reg("stalker_hurt");
    public static final RegistryObject<SoundEvent> STALKER_DEATH = reg("stalker_death");
    public static final RegistryObject<SoundEvent> JUMPSCARE = reg("jumpscare");
    public static final RegistryObject<SoundEvent> WATCHER_VANISH = reg("watcher_vanish");

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(DreadHollow.MODID, name)));
    }
}
