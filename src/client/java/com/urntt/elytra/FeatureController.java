package com.urntt.elytra;

import com.urntt.elytra.config.EditableSettings;
import com.urntt.elytra.config.ElytraSettings;
import com.urntt.elytra.config.SceneRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * Decides whether each feature is active right now, from the settings of the configuration mode and the current
 * {@link Scene}. It is the only place that combines the main switch, the feature toggles, the contradicting feature
 * groups, and the scene rules (defaults, reset rules, and multiplayer rules). Settings without scene rules, which
 * OneConfig's are, allow every scene and reset nothing.
 */
public final class FeatureController {
	/** Outcome of {@link #toggle()} and {@link #toggle(Feature)}. */
	public enum Outcome {
		ENABLED,
		DISABLED,
		/** The current server is not allowed, so the toggle state was left unchanged. */
		BLOCKED,
		/** Disabled mode is selected, so nothing was changed. */
		UNAVAILABLE
	}

	/**
	 * @param outcome what the toggle did
	 * @param turnedOff contradicting features that were turned off because the toggled feature was turned on
	 */
	public record ToggleResult(Outcome outcome, List<Feature> turnedOff) {
		private static ToggleResult of(final Outcome outcome) {
			return new ToggleResult(outcome, List.of());
		}
	}

	private final Supplier<ElytraSettings> settings;
	private final Supplier<Optional<EditableSettings>> editable;
	private Scene scene = Scene.NONE;
	private boolean allowedWorldJoinedSinceStart = false;

	/**
	 * @param settings the settings that apply right now
	 * @param editable the settings the toggle keys and the reset rules change right now, or none if nothing may
	 *                 change them
	 */
	public FeatureController(final Supplier<ElytraSettings> settings,
			final Supplier<Optional<EditableSettings>> editable) {
		this.settings = settings;
		this.editable = editable;
	}

	public Scene scene() {
		return this.scene;
	}

	/**
	 * Called when the player joins a world. On an allowed scene, restores the main switch to the scene's default if a
	 * reset rule applies: always with "reset on world exit", and for the first allowed world since the game started
	 * with "reset on game exit". Applying the reset on join instead of on exit lets it pick the next scene's default
	 * and also works after a crash. Disabled mode and settings without scene rules change nothing.
	 */
	public void onJoin(final Scene scene) {
		this.scene = scene;
		if (!this.isAllowed()) {
			return;
		}

		boolean firstWorld = !this.allowedWorldJoinedSinceStart;
		this.allowedWorldJoinedSinceStart = true;
		this.editable.get().ifPresent(settings -> {
			SceneRules rules = settings.sceneRules();
			if (rules != null && (rules.resetOnWorldExit() || (rules.resetOnGameExit() && firstWorld))) {
				settings.setEnabled(scene instanceof Scene.Singleplayer
						? rules.singleplayerDefault()
						: rules.multiplayerDefault());
			}
		});
	}

	public void onDisconnect() {
		this.scene = Scene.NONE;
	}

	/** The settings that apply right now. */
	public ElytraSettings settings() {
		return this.settings.get();
	}

	/** Whether a configuration mode is selected whose settings may change, which every mode but disabled is. */
	public boolean isAvailable() {
		return this.editable.get().isPresent();
	}

	/**
	 * Returns whether {@code feature} should act now: the main switch and the feature are on, and the scene rules allow
	 * the mod here.
	 */
	public boolean isActive(final Feature feature) {
		ElytraSettings settings = this.settings.get();
		return settings.isEnabled() && settings.isEnabled(feature) && this.isAllowed(settings);
	}

	/**
	 * Returns whether the multiplayer rules allow the mod in the current scene.
	 */
	public boolean isAllowed() {
		return this.isAllowed(this.settings.get());
	}

	private boolean isAllowed(final ElytraSettings settings) {
		SceneRules rules = settings.sceneRules();
		return switch (this.scene) {
			case Scene.None none -> false;
			case Scene.Singleplayer singleplayer -> true;
			case Scene.Multiplayer multiplayer -> rules == null || switch (rules.multiplayerMode()) {
				case DISABLED -> false;
				case WHITELIST -> isListed(rules.servers(), multiplayer.address());
				case BLACKLIST -> !isListed(rules.servers(), multiplayer.address());
			};
		};
	}

	/**
	 * Turns {@code feature} on or off in the settings of the configuration mode and saves it. Turning a feature on
	 * turns off the features it contradicts. Disabled mode changes nothing.
	 *
	 * @return the contradicting features that were turned off
	 */
	public List<Feature> setEnabled(final Feature feature, final boolean enabled) {
		return this.editable.get().map(settings -> setEnabled(settings, feature, enabled)).orElse(List.of());
	}

	/**
	 * Flips and saves the main switch in the settings of the configuration mode, unless disabled mode is selected or the
	 * current server is not allowed.
	 */
	public ToggleResult toggle() {
		Optional<EditableSettings> editable = this.editable.get();
		if (editable.isEmpty()) {
			return ToggleResult.of(Outcome.UNAVAILABLE);
		}
		if (this.isBlocked()) {
			return ToggleResult.of(Outcome.BLOCKED);
		}
		EditableSettings settings = editable.get();
		boolean enabled = !settings.isEnabled();
		settings.setEnabled(enabled);
		return ToggleResult.of(enabled ? Outcome.ENABLED : Outcome.DISABLED);
	}

	/**
	 * Flips and saves {@code feature} in the settings of the configuration mode, unless disabled mode is selected or the
	 * current server is not allowed.
	 */
	public ToggleResult toggle(final Feature feature) {
		Optional<EditableSettings> editable = this.editable.get();
		if (editable.isEmpty()) {
			return ToggleResult.of(Outcome.UNAVAILABLE);
		}
		if (this.isBlocked()) {
			return ToggleResult.of(Outcome.BLOCKED);
		}
		EditableSettings settings = editable.get();
		boolean enabled = !settings.isEnabled(feature);
		List<Feature> turnedOff = setEnabled(settings, feature, enabled);
		return new ToggleResult(enabled ? Outcome.ENABLED : Outcome.DISABLED, turnedOff);
	}

	private boolean isBlocked() {
		return this.scene instanceof Scene.Multiplayer && !this.isAllowed();
	}

	private static List<Feature> setEnabled(final EditableSettings settings, final Feature feature,
			final boolean enabled) {
		List<Feature> turnedOff = new ArrayList<>();
		if (enabled) {
			for (Feature other : Feature.values()) {
				if (feature.conflictsWith(other) && settings.isEnabled(other)) {
					settings.setEnabled(other, false);
					turnedOff.add(other);
				}
			}
		}
		settings.setEnabled(feature, enabled);
		return turnedOff;
	}

	private static boolean isListed(final List<String> servers, final @Nullable String address) {
		return address != null && servers.stream().anyMatch(entry -> ServerAddresses.matches(entry, address));
	}
}
