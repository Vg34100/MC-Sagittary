package net.vg.sagittary.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.layouts.LinearLayout;
//? } else {
/*import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.OptionsList;
*///? }
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.config.ConfigSpec;
import net.vg.sagittary.config.SagittarySettings;

/**
 * Sagittary's settings on the suite's vanilla OptionsSubScreen standard (Mod Menu, Forge and NeoForge).
 * Edits are a draft: Done saves config/sagittary.properties, Cancel discards. The damage multipliers
 * open as a second page sharing the same draft.
 */
public final class SagittarySettingsScreen extends OptionsSubScreen {
    private static final class Draft {
        final Map<ConfigSpec.Key<?>, Object> values = new HashMap<>();
        <T> T get(ConfigSpec.Key<T> key) { return cast(values.getOrDefault(key, SagittarySettings.get(key))); }
        @SuppressWarnings("unchecked") private static <T> T cast(Object value) { return (T) value; }
        @SuppressWarnings({"unchecked", "rawtypes"})
        void save() throws IOException {
            values.forEach((key, value) -> SagittarySettings.set((ConfigSpec.Key) key, value));
            SagittarySettings.save();
        }
    }

    private final Draft draft;
    private final boolean damagePage;
    private Button done;
    //? if <1.21 {
    /*private OptionsList list;
    *///? }

    public SagittarySettingsScreen(Screen parent) { this(parent, new Draft(), false); }
    private SagittarySettingsScreen(Screen parent, Draft draft, boolean damagePage) {
        super(parent, Minecraft.getInstance().options,
                Component.translatable(damagePage ? "config.sagittary.damage.title" : "config.sagittary.title"));
        this.draft = draft;
        this.damagePage = damagePage;
    }

    private OptionInstance<Boolean> bool(String name, ConfigSpec.Key<Boolean> key) {
        return SettingsOptions.bool("config.sagittary." + name, Component.translatable("config.sagittary." + name + ".tooltip"),
                draft.get(key), value -> draft.values.put(key, value));
    }

    private OptionInstance<Integer> integer(String name, ConfigSpec.Key<Integer> key, int min, int max) {
        return SettingsOptions.integer("config.sagittary." + name, Component.translatable("config.sagittary." + name + ".tooltip"),
                Math.max(min, Math.min(max, draft.get(key))), min, max, value -> draft.values.put(key, value));
    }

    /** A 0..1 chance in steps of 0.005. */
    private OptionInstance<Double> chance(String name, ConfigSpec.Key<Double> key) {
        return SettingsOptions.decimal("config.sagittary." + name, Component.translatable("config.sagittary." + name + ".tooltip"),
                draft.get(key), 0.0, 1.0, value -> draft.values.put(key, Math.round(value * 200) / 200.0));
    }

    private OptionInstance<?>[] options() {
        List<OptionInstance<?>> out = new ArrayList<>();
        if (damagePage) {
            for (ArrowComponent component : ArrowComponent.values()) {
                ConfigSpec.Key<Double> key = SagittarySettings.damageKey(component);
                out.add(SettingsOptions.decimal(component.getDisplayName().getString(),
                        Component.translatable("config.sagittary.damage.tooltip", String.valueOf(component.getDefaultDamageModifier())),
                        Math.min(4.0, draft.get(key)), 0.0, 4.0, value -> draft.values.put(key, Math.round(value * 20) / 20.0)));
            }
            return out.toArray(OptionInstance<?>[]::new);
        }
        out.add(bool("tip_sounds", SagittarySettings.TIP_SOUNDS));
        out.add(bool("quiver_on_back", SagittarySettings.QUIVER_ON_BACK));
        out.add(bool("fletching_table", SagittarySettings.FLETCHING_TABLE));
        out.add(integer("component_arrows_per_craft", SagittarySettings.COMPONENT_ARROWS_PER_CRAFT, 1, 64));
        out.add(integer("quiver_capacity", SagittarySettings.QUIVER_CAPACITY, 1, 1024));
        out.add(integer("hunter_capacity", SagittarySettings.HUNTER_CAPACITY, 1, 1024));
        out.add(integer("ranger_capacity", SagittarySettings.RANGER_CAPACITY, 1, 1024));
        out.add(integer("quiver_types", SagittarySettings.QUIVER_TYPES, 0, 64));
        out.add(bool("mob_arrows", SagittarySettings.MOB_ARROWS));
        out.add(chance("mob_shot_chance", SagittarySettings.MOB_SHOT_CHANCE));
        out.add(bool("mob_drops", SagittarySettings.MOB_DROPS));
        out.add(bool("chest_arrows", SagittarySettings.CHEST_ARROWS));
        out.add(bool("chest_weapons", SagittarySettings.CHEST_WEAPONS));
        out.add(bool("fishing", SagittarySettings.FISHING));
        out.add(bool("bartering", SagittarySettings.BARTERING));
        out.add(bool("fletcher_trades", SagittarySettings.FLETCHER_TRADES));
        out.add(bool("wandering_trades", SagittarySettings.WANDERING_TRADES));
        out.add(bool("target_signal", SagittarySettings.TARGET_SIGNAL));
        out.add(bool("practice_score", SagittarySettings.PRACTICE_SCORE));
        out.add(bool("rod_pulse", SagittarySettings.ROD_CONDUCTS));
        out.add(bool("rod_storm", SagittarySettings.ROD_LIGHTNING));
        out.add(bool("crossbow_shafts", SagittarySettings.CROSSBOW_SHAFTS));
        out.add(integer("echo_listen_seconds", SagittarySettings.ECHO_LISTEN_SECONDS, 0, 300));
        out.add(integer("slime_bounces", SagittarySettings.MAX_BOUNCES, 0, 16));
        out.add(integer("diamond_pierces", SagittarySettings.MAX_PIERCES, 0, 16));
        return out.toArray(OptionInstance<?>[]::new);
    }

    private Button damageLink() {
        Supplier<Screen> next = () -> new SagittarySettingsScreen(this, draft, true);
        //? if >=26.2 {
        /*return Button.builder(Component.translatable("config.sagittary.damage"), button -> minecraft.gui.setScreen(next.get()))
        *///? } else {
        return Button.builder(Component.translatable("config.sagittary.damage"), button -> minecraft.setScreen(next.get()))
        //? }
                .tooltip(Tooltip.create(Component.translatable("config.sagittary.damage.link_tooltip"))).width(150).build();
    }

    //? if >=1.21 {
    @Override
    protected void addOptions() {
    //? } else {
    /*@Override
    protected void init() {
        list = new OptionsList(minecraft, width, height, 32, height - (damagePage ? 32 : 56), 25);
    *///? }
        list.addSmall(options());
        //? if >=1.21 {
        if (!damagePage) list.addSmall(damageLink(), null);
        //? } else {
        /*addWidget(list);
        if (!damagePage) {
            var link = addRenderableWidget(damageLink());
            link.setPosition(width / 2 - 75, height - 52);
        }
        done = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 155, height - 27, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel())
                .bounds(width / 2 + 5, height - 27, 150, 20).build());
        *///? }
    }

    //? if >=1.21 {
    @Override
    protected void addFooter() {
        var footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        done = footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel()).width(150).build());
    }
    //? } else {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        basicListRender(graphics, list, mouseX, mouseY, delta);
    }
    *///? }

    @Override
    public void onClose() {
        //? if >=1.21 {
        if (list != null) list.applyUnsavedChanges();
        //? }
        if (!damagePage) {
            try { draft.save(); }
            catch (IOException | RuntimeException failure) {
                SagittarySettings.LOGGER.error("Sagittary settings could not be saved", failure);
                if (done != null) done.setMessage(Component.translatable("config.sagittary.save_failed"));
                return;
            }
        }
        super.onClose(); // The damage page keeps its edits in the shared draft until the main page's Done.
    }

    private void cancel() { super.onClose(); }
}
