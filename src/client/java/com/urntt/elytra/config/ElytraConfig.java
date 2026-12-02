package com.urntt.elytra.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.urntt.elytra.ElytraClient;
import com.urntt.elytra.Feature;
import com.urntt.elytra.compat.OneConfigBridge;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The mod's own settings and the configuration mode, persisted as JSON. Every change is written to disk immediately.
 */
public final class ElytraConfig implements EditableSettings {
	private static final Logger LOGGER = LoggerFactory.getLogger(ElytraClient.MOD_ID);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	/** Feature ids that were renamed, mapped to their current ids, so saved states carry over. */
	private static final Map<String, String> RENAMED_FEATURES = Map.of("insta_stop", Feature.INSTANT_STOP.id());

	private final Path path;
	private final Settings settings;

	private ElytraConfig(final Path path, final Settings settings) {
		this.path = path;
		this.settings = settings;
	}

	/**
	 * Returns the location of the config file in the Fabric config directory.
	 */
	public static Path defaultPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(ElytraClient.MOD_ID + ".json");
	}

	/**
	 * Loads the configuration from {@code path}. A missing file is created with the defaults. A readable file is
	 * rewritten with any settings it lacks. An unreadable file falls back to the defaults and is left untouched
	 * until the next change is saved.
	 */
	public static ElytraConfig load(final Path path) {
		if (Files.notExists(path)) {
			Settings settings = new Settings();
			settings.normalize();
			ElytraConfig config = new ElytraConfig(path, settings);
			config.save();
			return config;
		}

		Settings settings;
		try {
			settings = GSON.fromJson(Files.readString(path), Settings.class);
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Failed to read config file {}, using defaults", path, e);
			Settings defaults = new Settings();
			defaults.normalize();
			return new ElytraConfig(path, defaults);
		}

		if (settings == null) {
			settings = new Settings();
		}
		settings.normalize();
		ElytraConfig config = new ElytraConfig(path, settings);
		config.save();
		return config;
	}

	/**
	 * The mode the player chose, which may name OneConfig even while OneConfig is not installed, or {@code null} until
	 * the player chooses one.
	 */
	public @Nullable ConfigMode storedMode() {
		return this.settings.mode;
	}

	/**
	 * The mode that applies. Until the player chooses one, OneConfig manages the mod while it is available. OneConfig
	 * mode falls back to the custom settings while OneConfig is not available.
	 */
	public ConfigMode effectiveMode() {
		boolean oneConfig = OneConfigBridge.isAvailable();
		ConfigMode mode = this.settings.mode;
		if (mode == null) {
			return oneConfig ? ConfigMode.ONECONFIG : ConfigMode.CUSTOM;
		}
		return mode == ConfigMode.ONECONFIG && !oneConfig ? ConfigMode.CUSTOM : mode;
	}

	public void setMode(final ConfigMode mode) {
		this.settings.mode = mode;
		this.save();
	}

	/** The settings that apply in the {@linkplain #effectiveMode() effective mode}. */
	public ElytraSettings effective() {
		return switch (this.effectiveMode()) {
			case DISABLED -> ElytraValues.DISABLED;
			case CUSTOM -> this;
			case ONECONFIG -> OneConfigBridge.settings().orElse(this);
		};
	}

	/**
	 * The settings the toggle key bindings and the reset rules change in the effective mode: none in disabled mode,
	 * OneConfig's in OneConfig mode, and the mod's own otherwise.
	 */
	public Optional<EditableSettings> editable() {
		return switch (this.effectiveMode()) {
			case DISABLED -> Optional.empty();
			case CUSTOM -> Optional.of(this);
			case ONECONFIG -> Optional.of(OneConfigBridge.settings().orElse(this));
		};
	}

	@Override
	public boolean isEnabled() {
		return this.settings.enabled;
	}

	@Override
	public void setEnabled(final boolean enabled) {
		this.settings.enabled = enabled;
		this.save();
	}

	@Override
	public boolean isEnabled(final Feature feature) {
		return this.settings.features.get(feature.id());
	}

	@Override
	public void setEnabled(final Feature feature, final boolean enabled) {
		this.settings.features.put(feature.id(), enabled);
		this.save();
	}

	@Override
	public double get(final Tuning tuning) {
		return this.settings.tuning.get(tuning.id());
	}

	public void set(final Tuning tuning, final double value) {
		this.settings.tuning.put(tuning.id(), tuning.normalize(value));
		this.save();
	}

	@Override
	public boolean chestSwapOnJump() {
		return this.settings.chestSwapOnJump;
	}

	public void setChestSwapOnJump(final boolean chestSwapOnJump) {
		this.settings.chestSwapOnJump = chestSwapOnJump;
		this.save();
	}

	@Override
	public boolean chestSwapBack() {
		return this.settings.chestSwapBack;
	}

	public void setChestSwapBack(final boolean chestSwapBack) {
		this.settings.chestSwapBack = chestSwapBack;
		this.save();
	}

	@Override
	public SceneRules sceneRules() {
		Settings s = this.settings;
		return new SceneRules(s.singleplayerDefault, s.multiplayerDefault, s.resetOnWorldExit, s.resetOnGameExit,
				s.multiplayerMode, s.servers);
	}

	public void setSingleplayerDefault(final boolean singleplayerDefault) {
		this.settings.singleplayerDefault = singleplayerDefault;
		this.save();
	}

	public void setMultiplayerDefault(final boolean multiplayerDefault) {
		this.settings.multiplayerDefault = multiplayerDefault;
		this.save();
	}

	public void setResetOnWorldExit(final boolean resetOnWorldExit) {
		this.settings.resetOnWorldExit = resetOnWorldExit;
		this.save();
	}

	public void setResetOnGameExit(final boolean resetOnGameExit) {
		this.settings.resetOnGameExit = resetOnGameExit;
		this.save();
	}

	public MultiplayerMode multiplayerMode() {
		return this.settings.multiplayerMode;
	}

	public void setMultiplayerMode(final MultiplayerMode multiplayerMode) {
		this.settings.multiplayerMode = multiplayerMode;
		this.save();
	}

	/** The server list used by the whitelist and blacklist modes. */
	public List<String> servers() {
		return List.copyOf(this.settings.servers);
	}

	public void setServers(final List<String> servers) {
		this.settings.servers = new ArrayList<>(servers);
		this.settings.normalize();
		this.save();
	}

	private void save() {
		try {
			Files.createDirectories(this.path.getParent());
			Files.writeString(this.path, GSON.toJson(this.settings));
		} catch (IOException e) {
			LOGGER.error("Failed to write config file {}", this.path, e);
		}
	}

	/**
	 * The serialized form. Field initializers are the defaults, which also apply to keys missing from the file; features
	 * and numeric settings get theirs from {@link #normalize()}.
	 */
	private static final class Settings {
		/** The mode the player chose, or {@code null} until then; Gson leaves it out of the file while it is. */
		private @Nullable ConfigMode mode;
		private boolean enabled = ElytraValues.DEFAULTS.isEnabled();
		private boolean singleplayerDefault = SceneRules.DEFAULTS.singleplayerDefault();
		private boolean multiplayerDefault = SceneRules.DEFAULTS.multiplayerDefault();
		private boolean resetOnWorldExit = SceneRules.DEFAULTS.resetOnWorldExit();
		private boolean resetOnGameExit = SceneRules.DEFAULTS.resetOnGameExit();
		private Map<String, Boolean> features = new LinkedHashMap<>();
		private Map<String, Double> tuning = new LinkedHashMap<>();
		private boolean chestSwapOnJump = ElytraValues.DEFAULTS.chestSwapOnJump();
		private boolean chestSwapBack = ElytraValues.DEFAULTS.chestSwapBack();
		private MultiplayerMode multiplayerMode = SceneRules.DEFAULTS.multiplayerMode();
		private List<String> servers = new ArrayList<>(SceneRules.DEFAULTS.servers());

		/**
		 * Fills in missing values, carries over renamed features, drops unknown keys, keeps only the first of several
		 * contradicting features turned on, rounds numbers to the values the settings accept, and tidies the server list.
		 * An unknown or missing configuration mode stays {@code null}, which counts as no choice.
		 */
		private void normalize() {
			Map<String, Boolean> saved = new LinkedHashMap<>();
			if (this.features != null) {
				RENAMED_FEATURES.forEach((oldId, newId) -> {
					if (this.features.containsKey(oldId) && !this.features.containsKey(newId)) {
						saved.put(newId, this.features.get(oldId));
					}
				});
				saved.putAll(this.features);
			}
			Map<String, Boolean> features = new LinkedHashMap<>();
			for (Feature feature : Feature.values()) {
				Boolean enabled = saved.get(feature.id());
				boolean on = enabled != null ? enabled : ElytraValues.DEFAULTS.isEnabled(feature);
				boolean contradicted = Arrays.stream(Feature.values())
						.anyMatch(other -> other.conflictsWith(feature) && Boolean.TRUE.equals(features.get(other.id())));
				features.put(feature.id(), on && !contradicted);
			}
			this.features = features;

			Map<String, Double> tuning = new LinkedHashMap<>();
			for (Tuning setting : Tuning.values()) {
				Double value = this.tuning != null ? this.tuning.get(setting.id()) : null;
				tuning.put(setting.id(), value != null ? setting.normalize(value) : ElytraValues.DEFAULTS.get(setting));
			}
			this.tuning = tuning;

			if (this.multiplayerMode == null) {
				this.multiplayerMode = SceneRules.DEFAULTS.multiplayerMode();
			}
			List<String> entries = new ArrayList<>();
			if (this.servers != null) {
				for (String entry : this.servers) {
					if (entry != null && !entry.isBlank()) {
						entries.add(entry.trim());
					}
				}
			}
			this.servers = entries;
		}
	}
}
