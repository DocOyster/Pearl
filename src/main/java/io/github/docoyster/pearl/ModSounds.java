package io.github.docoyster.pearl;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Pearl.MODID);
    public static final Supplier<SoundEvent> SIEVE_OPEN =
            SOUNDS.register("item.copper_sieve.open", SoundEvent::createVariableRangeEvent);
    public static final Supplier<SoundEvent> SIEVE_SHAKE =
            SOUNDS.register("item.copper_sieve.shake", SoundEvent::createVariableRangeEvent);

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
