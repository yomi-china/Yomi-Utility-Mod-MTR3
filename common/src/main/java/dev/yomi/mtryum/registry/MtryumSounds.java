package dev.yomi.mtryum.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.yomi.mtryum.Mtryum;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

public class MtryumSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Mtryum.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_1 = registerSound("lift_arrival_sound_1");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_2 = registerSound("lift_arrival_sound_2");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_3 = registerSound("lift_arrival_sound_3");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_4 = registerSound("lift_arrival_sound_4");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_5 = registerSound("lift_arrival_sound_5");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_6 = registerSound("lift_arrival_sound_6");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_7 = registerSound("lift_arrival_sound_7");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_8 = registerSound("lift_arrival_sound_8");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_9 = registerSound("lift_arrival_sound_9");
    public static final RegistrySupplier<SoundEvent> LIFT_ARRIVAL_SOUND_10 = registerSound("lift_arrival_sound_10");

    private static RegistrySupplier<SoundEvent> registerSound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new net.minecraft.resources.ResourceLocation(Mtryum.MOD_ID, name)));
    }

    public static void register() {
        SOUNDS.register();
    }
}
