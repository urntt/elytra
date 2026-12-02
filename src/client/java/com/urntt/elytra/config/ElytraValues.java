package com.urntt.elytra.config;

import com.urntt.elytra.Feature;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * An immutable set of settings.
 *
 * @param enabled         the main switch
 * @param features        the features that are turned on
 * @param tunings         the value of every numeric setting
 * @param chestSwapOnJump whether Chest Swap equips an elytra when the player tries to glide without one
 * @param chestSwapBack   whether Chest Swap puts the chestplate back on after its glide
 * @param sceneRules      where the mod may be active and what a reset restores, or {@code null} for everywhere and
 *                        nothing
 */
public record ElytraValues(
		boolean enabled,
		Set<Feature> features,
		Map<Tuning, Double> tunings,
		boolean chestSwapOnJump,
		boolean chestSwapBack,
		@Nullable SceneRules sceneRules) implements ElytraSettings {
	/** The defaults of the mod's own settings: the main switch is on, every feature is off, and servers are ruled out. */
	public static final ElytraValues DEFAULTS = new ElytraValues(true, Set.of(), defaultTunings(), true, true,
			SceneRules.DEFAULTS);

	/**
	 * The defaults of the OneConfig settings: the main switch is off until the player turns it on with the toggle on the
	 * mod's OneConfig card, and then the features apply in singleplayer and on every server.
	 */
	public static final ElytraValues ONECONFIG_DEFAULTS = new ElytraValues(false, Set.of(), defaultTunings(),
			DEFAULTS.chestSwapOnJump(), DEFAULTS.chestSwapBack(), null);

	/** Applied in disabled mode: the main switch and every feature are off, and nothing would turn them on. */
	public static final ElytraValues DISABLED = new ElytraValues(false, Set.of(), defaultTunings(),
			DEFAULTS.chestSwapOnJump(), DEFAULTS.chestSwapBack(), SceneRules.DEFAULTS);

	public ElytraValues {
		features = Set.copyOf(features);
		tunings = Map.copyOf(tunings);
	}

	@Override
	public boolean isEnabled() {
		return this.enabled;
	}

	@Override
	public boolean isEnabled(final Feature feature) {
		return this.features.contains(feature);
	}

	@Override
	public double get(final Tuning tuning) {
		Double value = this.tunings.get(tuning);
		return value != null ? tuning.normalize(value) : tuning.defaultValue();
	}

	/** Copies the current values of {@code settings}. */
	public static ElytraValues copyOf(final ElytraSettings settings) {
		Set<Feature> features = EnumSet.noneOf(Feature.class);
		for (Feature feature : Feature.values()) {
			if (settings.isEnabled(feature)) {
				features.add(feature);
			}
		}
		Map<Tuning, Double> tunings = new EnumMap<>(Tuning.class);
		for (Tuning tuning : Tuning.values()) {
			tunings.put(tuning, settings.get(tuning));
		}
		return new ElytraValues(settings.isEnabled(), features, tunings, settings.chestSwapOnJump(),
				settings.chestSwapBack(), settings.sceneRules());
	}

	private static Map<Tuning, Double> defaultTunings() {
		Map<Tuning, Double> tunings = new EnumMap<>(Tuning.class);
		for (Tuning tuning : Tuning.values()) {
			tunings.put(tuning, tuning.defaultValue());
		}
		return tunings;
	}
}
