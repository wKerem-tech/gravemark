package io.github.wkeremtech.gravemark.mixin;

import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DeathScreen.class)
public interface DeathScreenAccessor {
    /** Only the death screen is told the real cause. */
    @Accessor("causeOfDeath")
    @Nullable Component gravemark$cause();
}
