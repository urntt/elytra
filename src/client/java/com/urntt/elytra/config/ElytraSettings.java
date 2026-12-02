package com.urntt.elytra.config;

import com.urntt.elytra.Feature;
import org.jspecify.annotations.Nullable;

/**
 * The values the mod reads. Implemented by the mod's own configuration, by the OneConfig integration, and by the
 * constant {@link ElytraValues} sets.
 */
public interface ElytraSettings {
	/**
	 * The main switch: whether the features turned on are active now. The scene rules still decide whether the mod may
	 * act in the current scene.
	 */
	boolean isEnabled();

	/** Whether the player turned {@code feature} on. The main switch and the scene rules decide whether it acts. */
	boolean isEnabled(Feature feature);

	/** The value of a numeric setting, always one that the setting accepts. */
	double get(Tuning tuning);

	/** Whether Chest Swap equips an elytra from the inventory when the player tries to glide without one. */
	boolean chestSwapOnJump();

	/** Whether Chest Swap puts the chestplate back on after a glide it started ends. */
	boolean chestSwapBack();

	/**
	 * Where the mod may be active and what a reset restores, or {@code null} if it may be active everywhere and nothing
	 * is reset: OneConfig has no such rules, because its profiles take their place.
	 */
	@Nullable SceneRules sceneRules();
}
