package net.vg.sagittary.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.vg.sagittary.client.SagittarySettingsScreen;

/** Loaded by Mod Menu's optional entrypoint, never by the common initializer. */
public final class SagittaryModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() { return SagittarySettingsScreen::new; }
}
