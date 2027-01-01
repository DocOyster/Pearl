package io.github.docoyster.pearl.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.data.SoundDefinition.SoundType;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import io.github.docoyster.pearl.ModSounds;
import io.github.docoyster.pearl.Pearl;

public final class ModSoundProvider extends SoundDefinitionsProvider {
    public ModSoundProvider(PackOutput output) {
        super(output, Pearl.MODID);
    }

    @Override
    public void registerSounds() {
        // Reuse vanilla sound variations without the block-hit and armor subtitles.
        add(ModSounds.SIEVE_OPEN.get(), definition().with(sound(SoundEvents.COPPER_HIT.location(), SoundType.EVENT)));
        add(ModSounds.SIEVE_SHAKE.get(), definition().with(
                sound(SoundEvents.ARMOR_EQUIP_COPPER.value().location(), SoundType.EVENT)));
    }
}
