package com.urntt.elytra.config;

import com.mojang.serialization.Codec;
import com.urntt.elytra.ElytraClient;
import com.urntt.elytra.Feature;
import com.urntt.elytra.compat.OneConfigBridge;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * The configuration screen, built from vanilla widgets. The mode button comes first. The settings below it can only
 * be edited in custom mode; otherwise they are greyed out and show the values that currently apply. OneConfig mode
 * has no defaults, reset rules, or multiplayer rules, so their sections are left out there. Every change is saved
 * immediately.
 */
public final class ElytraConfigScreen extends OptionsSubScreen {
	private static final Component MULTIPLAYER_WARNING = Component.translatable(SettingKeys.MULTIPLAYER_WARNING);

	private final ElytraConfig config = ElytraClient.config();
	/** The feature buttons, to show the features that turning one on turned off. */
	private final Map<Feature, CycleButton<Boolean>> featureButtons = new EnumMap<>(Feature.class);

	public ElytraConfigScreen(final @Nullable Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable(SettingKeys.TITLE));
	}

	@Override
	protected void addOptions() {
		if (this.list == null) {
			return;
		}
		ConfigMode mode = this.config.effectiveMode();
		boolean editable = mode == ConfigMode.CUSTOM;
		ElytraSettings shown = this.config.effective();
		this.featureButtons.clear();

		this.list.addBig(this.createModeButton(mode));
		if (mode == ConfigMode.ONECONFIG) {
			this.list.addBig(Button.builder(Component.translatable(SettingKeys.OPEN_ONECONFIG),
					button -> OneConfigBridge.openOneConfig()).build());
		}

		this.addGroup(SettingKeys.SECTION_CURRENT,
				List.of(toggle(SettingKeys.ENABLED, shown.isEnabled(), editable, this.config::setEnabled)));

		this.addFeatures(SettingKeys.SECTION_GLIDING, shown, editable, Feature.FAKE_ELYTRA, Feature.NO_GLIDING,
				Feature.GROUND_GLIDE, Feature.INSTANT_LANDING, Feature.INSTANT_FLY, Feature.STOP_IN_WATER, Feature.KEEP_POSE,
				Feature.INSTANT_STOP);

		this.addFeatures(SettingKeys.SECTION_FLIGHT_CONTROL, shown, editable, Feature.FULLY_CONTROLLED,
				Feature.PARTIALLY_CONTROLLED, Feature.AUTOPILOT, Feature.NO_CRASH, Feature.ELYTRA_BOOST);
		this.addTunings(Feature.FULLY_CONTROLLED, shown, editable, Tuning.FULLY_CONTROLLED_HORIZONTAL_SPEED,
				Tuning.FULLY_CONTROLLED_VERTICAL_SPEED);
		this.addTunings(Feature.PARTIALLY_CONTROLLED, shown, editable,
				Tuning.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION, Tuning.PARTIALLY_CONTROLLED_MAX_SPEED,
				Tuning.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION, Tuning.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION,
				Tuning.PARTIALLY_CONTROLLED_DESCENT_SCALE, Tuning.PARTIALLY_CONTROLLED_ACCELERATION_SCALE);
		this.addTunings(Feature.ELYTRA_BOOST, shown, editable, Tuning.ELYTRA_BOOST_DURATION);

		this.addFeatures(SettingKeys.SECTION_EQUIPMENT, shown, editable, Feature.ELYTRA_REPLACE, Feature.CHEST_SWAP);
		this.addTunings(Feature.ELYTRA_REPLACE, shown, editable, Tuning.ELYTRA_REPLACE_MIN_DURABILITY);
		this.addGroup(Feature.CHEST_SWAP.nameKey(), List.of(
				toggle(SettingKeys.CHEST_SWAP_ON_JUMP, shown.chestSwapOnJump(), editable, this.config::setChestSwapOnJump),
				toggle(SettingKeys.CHEST_SWAP_BACK, shown.chestSwapBack(), editable, this.config::setChestSwapBack)));

		SceneRules rules = shown.sceneRules();
		if (rules != null) {
			this.addSceneRules(rules, editable);
		}
	}

	/** Adds the defaults, the reset rules, and the multiplayer rules, which OneConfig mode does not have. */
	private void addSceneRules(final SceneRules rules, final boolean editable) {
		this.addGroup(SettingKeys.SECTION_DEFAULTS, List.of(
				toggle(SettingKeys.SINGLEPLAYER_DEFAULT, rules.singleplayerDefault(), editable,
						this.config::setSingleplayerDefault),
				toggle(SettingKeys.MULTIPLAYER_DEFAULT, rules.multiplayerDefault(), editable,
						this.config::setMultiplayerDefault)));
		this.addGroup(SettingKeys.SECTION_RESET, List.of(
				toggle(SettingKeys.RESET_ON_WORLD_EXIT, rules.resetOnWorldExit(), editable,
						this.config::setResetOnWorldExit),
				toggle(SettingKeys.RESET_ON_GAME_EXIT, rules.resetOnGameExit(), editable,
						this.config::setResetOnGameExit)));

		CycleButton<MultiplayerMode> multiplayerMode = CycleButton.builder(MultiplayerMode::label, rules.multiplayerMode())
				.withValues(List.of(MultiplayerMode.values()))
				.withTooltip(value -> Tooltip.create(
						CommonComponents.joinLines(value.description(), CommonComponents.EMPTY, MULTIPLAYER_WARNING)))
				.create(Component.translatable(SettingKeys.MULTIPLAYER_MODE),
						(button, value) -> this.config.setMultiplayerMode(value));
		multiplayerMode.active = editable;
		Button servers = Button.builder(Component.translatable(SettingKeys.EDIT_SERVERS),
						button -> this.minecraft.gui.setScreen(new ServerListScreen(this, this.config)))
				.tooltip(Tooltip.create(Component.translatable(SettingKeys.EDIT_SERVERS + SettingKeys.DESCRIPTION)))
				.build();
		servers.active = editable;
		this.addGroup(SettingKeys.SECTION_MULTIPLAYER, List.of(multiplayerMode, servers));
	}

	private CycleButton<ConfigMode> createModeButton(final ConfigMode mode) {
		List<ConfigMode> modes = OneConfigBridge.isAvailable()
				? List.of(ConfigMode.values())
				: List.of(ConfigMode.DISABLED, ConfigMode.CUSTOM);
		boolean oneConfigMissing = this.config.storedMode() == ConfigMode.ONECONFIG && !OneConfigBridge.isAvailable();
		return CycleButton.builder(ConfigMode::label, mode)
				.withValues(modes)
				.withTooltip(value -> Tooltip.create(oneConfigMissing && value == mode
						? Component.translatable(SettingKeys.ONECONFIG_MISSING)
						// OneConfig mode has no multiplayer rules, so it warns like the multiplayer mode does.
						: value == ConfigMode.ONECONFIG
								? CommonComponents.joinLines(value.description(), CommonComponents.EMPTY, MULTIPLAYER_WARNING)
								: value.description()))
				.create(Component.translatable(SettingKeys.MODE), (button, value) -> {
					this.config.setMode(value);
					// The settings below change their values and whether they can be edited, so start over.
					this.minecraft.gui.setScreen(new ElytraConfigScreen(this.lastScreen));
				});
	}

	private void addFeatures(final String headerKey, final ElytraSettings shown, final boolean editable,
			final Feature... features) {
		List<AbstractWidget> widgets = new ArrayList<>();
		for (Feature feature : features) {
			CycleButton<Boolean> button = toggle(feature.nameKey(), shown.isEnabled(feature), editable,
					enabled -> this.setEnabled(feature, enabled));
			this.featureButtons.put(feature, button);
			widgets.add(button);
		}
		this.addGroup(headerKey, widgets);
	}

	/**
	 * Turns {@code feature} on or off, and shows the features that turning it on turned off. Only reachable in custom
	 * mode, where the controller changes the mod's own settings.
	 */
	private void setEnabled(final Feature feature, final boolean enabled) {
		for (Feature other : ElytraClient.features().setEnabled(feature, enabled)) {
			CycleButton<Boolean> button = this.featureButtons.get(other);
			if (button != null) {
				button.setValue(false);
			}
		}
	}

	/** Adds the numeric settings of {@code feature} under its name. */
	private void addTunings(final Feature feature, final ElytraSettings shown, final boolean editable,
			final Tuning... tunings) {
		List<AbstractWidget> widgets = new ArrayList<>();
		for (Tuning tuning : tunings) {
			AbstractWidget slider = this.slider(tuning, shown.get(tuning));
			slider.active = editable;
			widgets.add(slider);
		}
		this.addGroup(feature.nameKey(), widgets);
	}

	/** Adds a header and the widgets below it: one full-width widget, or two per row. */
	private void addGroup(final String headerKey, final List<AbstractWidget> widgets) {
		if (this.list == null) {
			return;
		}
		this.list.addHeader(Component.translatable(headerKey));
		if (widgets.size() == 1) {
			this.list.addBig(widgets.getFirst());
		} else {
			this.list.addSmall(widgets);
		}
	}

	private static CycleButton<Boolean> toggle(final String key, final boolean value, final boolean editable,
			final Consumer<Boolean> setter) {
		Tooltip tooltip = Tooltip.create(Component.translatable(key + SettingKeys.DESCRIPTION));
		CycleButton<Boolean> button = CycleButton.onOffBuilder(value)
				.withTooltip(ignored -> tooltip)
				.create(Component.translatable(key), (cycleButton, newValue) -> setter.accept(newValue));
		button.active = editable;
		return button;
	}

	/**
	 * Creates a slider over the values {@code tuning} accepts, showing {@code value}. The value is saved once the slider
	 * is released.
	 */
	private AbstractWidget slider(final Tuning tuning, final double value) {
		OptionInstance<Double> option = new OptionInstance<>(
				tuning.captionKey(),
				OptionInstance.cachedConstantTooltip(Component.translatable(tuning.captionKey() + SettingKeys.DESCRIPTION)),
				(caption, current) -> Options.genericValueLabel(caption, tuning.formatValue(current)),
				new OptionInstance.IntRange(0, tuning.steps(), false).xmap(tuning::valueAt, tuning::stepOf, true),
				Codec.DOUBLE,
				value,
				newValue -> this.config.set(tuning, newValue));
		return option.createButton(this.options);
	}

	/** Shows the screen on top of whatever screen is open. */
	public static void open(final Minecraft minecraft) {
		minecraft.gui.setScreen(new ElytraConfigScreen(minecraft.gui.screen()));
	}
}
