package com.urntt.elytra.gametest;

import static com.urntt.elytra.gametest.GameTestSupport.check;

import com.urntt.elytra.ElytraClient;
import com.urntt.elytra.Feature;
import com.urntt.elytra.FeatureController;
import com.urntt.elytra.Scene;
import com.urntt.elytra.ServerAddresses;
import com.urntt.elytra.compat.OneConfigBridge;
import com.urntt.elytra.config.ConfigMode;
import com.urntt.elytra.config.EditableSettings;
import com.urntt.elytra.config.ElytraConfig;
import com.urntt.elytra.config.ElytraValues;
import com.urntt.elytra.config.MultiplayerMode;
import com.urntt.elytra.config.SceneRules;
import com.urntt.elytra.config.Tuning;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import org.jspecify.annotations.Nullable;

/**
 * Checks the defaults, the configuration file, the configuration modes, the slider values, the contradicting
 * features, the main switch, the multiplayer rules, the reset rules, settings without scene rules, and the address
 * matching without a world. It runs first, so it also sees the configuration of a fresh installation. The other checks
 * use their own configuration files, so the game's configuration is left alone. Most controllers here read the custom
 * settings directly, whatever the configuration mode, because a new file is in OneConfig mode while OneConfig is
 * installed.
 */
@SuppressWarnings("UnstableApiUsage")
public final class ElytraLogicGameTest implements FabricClientGameTest {
	private static final Scene SERVER_A = Scene.multiplayer("a.example.com");
	private static final Scene SERVER_B = Scene.multiplayer("b.example.com:25570");
	private static final Scene UNKNOWN_SERVER = Scene.multiplayer(null);

	@Override
	public void runTest(final ClientGameTestContext context) {
		// The run directory is deleted before each run, so this is the state of a fresh installation.
		checkDefaults(context.computeOnClient(client -> ElytraClient.config()));
		check(Files.exists(ElytraConfig.defaultPath()), "the config file should be created on start");

		Path directory = createTempDirectory();
		checkDefaults(ElytraConfig.load(directory.resolve("defaults.json")));
		checkNormalization(directory);
		checkModes(directory);
		checkTuningSteps();
		checkContradictingFeatures(directory);
		checkMainSwitch(directory);
		checkMultiplayerRules(directory);
		checkResetRules(directory);
		checkWithoutSceneRules();
		checkAddressMatching();
		GameTestSupport.LOGGER.info("Logic checks passed");
	}

	private static void checkDefaults(final ElytraConfig config) {
		check(config.storedMode() == null, "no configuration mode should be chosen by default");
		check(ElytraValues.copyOf(config).equals(ElytraValues.DEFAULTS), "the settings should start at their defaults");
		for (Feature feature : Feature.values()) {
			check(!config.isEnabled(feature), feature + " should be off by default");
		}
		check(config.isEnabled(), "the main switch should be on by default");
		SceneRules rules = config.sceneRules();
		check(rules.singleplayerDefault() && rules.multiplayerDefault(), "both defaults of the main switch should be on");
		check(!rules.resetOnWorldExit() && !rules.resetOnGameExit(), "the reset rules should be off by default");
		check(config.get(Tuning.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION) == 0.08, "jump should add 0.08 by default");
		check(config.get(Tuning.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION) == 0.04, "sneak should take 0.04 by default");
		check(config.get(Tuning.ELYTRA_REPLACE_MIN_DURABILITY) == 1.0, "Elytra Replace should swap at 1 durability by default");
		check(config.get(Tuning.ELYTRA_BOOST_DURATION) == 20.0, "a boost should last 20 ticks by default");
		for (Tuning tuning : Tuning.values()) {
			check(config.get(tuning) == tuning.defaultValue(), tuning + " should start at its default");
		}
		check(config.chestSwapOnJump() && config.chestSwapBack(), "both Chest Swap options should be on by default");
		check(config.multiplayerMode() == MultiplayerMode.DISABLED, "multiplayer should be disabled by default");
		check(config.servers().isEmpty(), "the server list should be empty by default");
	}

	private static void checkNormalization(final Path directory) {
		Path path = directory.resolve("normalize.json");
		write(path, """
				{
					"mode": "bogus",
					"enabled": false,
					"features": {"fake_elytra": true, "no_gliding": true, "autopilot": true, "fully_controlled": true,
						"insta_stop": true, "removed_feature": true},
					"tuning": {"fully_controlled.horizontal_speed": 99.0, "partially_controlled.ascend_acceleration": 0.083,
						"elytra_boost.duration": -5},
					"multiplayerMode": "bogus",
					"servers": [" a.example.com ", ""]
				}
				""");
		ElytraConfig config = ElytraConfig.load(path);
		check(config.storedMode() == null, "an unknown configuration mode should count as no choice");
		check(config.isEnabled(Feature.FAKE_ELYTRA) && !config.isEnabled(Feature.NO_GLIDING),
				"of two contradicting features only the first should stay on");
		check(config.isEnabled(Feature.FULLY_CONTROLLED) && !config.isEnabled(Feature.AUTOPILOT),
				"of two flight controls only the first should stay on");
		check(!config.isEnabled(), "saved settings should be kept");
		check(config.isEnabled(Feature.INSTANT_STOP), "Insta Stop's saved state should carry over to Instant Stop");
		check(!config.isEnabled(Feature.ELYTRA_BOOST), "missing features should be off");
		check(config.get(Tuning.FULLY_CONTROLLED_HORIZONTAL_SPEED) == 5.0, "values above the range should be clamped");
		check(config.get(Tuning.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION) == 0.08, "values should be rounded to a step");
		check(config.get(Tuning.ELYTRA_BOOST_DURATION) == 1.0, "values below the range should be clamped");
		check(config.multiplayerMode() == MultiplayerMode.DISABLED, "an unknown mode should fall back to disabled");
		check(config.servers().equals(List.of("a.example.com")), "entries should be trimmed and blanks dropped");
		String saved = read(path);
		check(!saved.contains("removed_feature") && !saved.contains("insta_stop"),
				"unknown and renamed features should be dropped from the file");
		check(!saved.contains("\"mode\""), "an unknown configuration mode should be dropped from the file");
		check(saved.contains("\"chestSwapBack\"") && saved.contains("\"resetOnGameExit\"")
						&& saved.contains("\"elytra_replace.min_durability\""),
				"missing settings should be written to the file");

		write(path, "{ not json");
		check(ElytraConfig.load(path).isEnabled(), "an unreadable file should fall back to defaults");
		check(read(path).equals("{ not json"), "an unreadable file should be left untouched");
	}

	/**
	 * Checks the configuration modes: until the player chooses one, OneConfig mode while OneConfig is installed and
	 * custom mode otherwise; OneConfig mode only while OneConfig is installed; and disabled mode turning every feature
	 * off and ignoring the toggle keys and reset rules.
	 */
	private static void checkModes(final Path directory) {
		ConfigMode unchosen = OneConfigBridge.isAvailable() ? ConfigMode.ONECONFIG : ConfigMode.CUSTOM;
		Path path = directory.resolve("modes.json");
		ElytraConfig config = ElytraConfig.load(path);
		check(config.storedMode() == null, "no mode should be chosen by default");
		check(!read(path).contains("\"mode\""), "a mode that was not chosen should be left out of the file");
		check(config.effectiveMode() == unchosen, "without a choice, the mode should be " + unchosen + ", was "
				+ config.effectiveMode());

		Path older = directory.resolve("modes-1.2.0.json");
		write(older, """
				{"enabled": false, "features": {"instant_fly": true}, "tuning": {"elytra_boost.duration": 40.0},
					"multiplayerMode": "whitelist", "servers": ["a.example.com"]}
				""");
		ElytraConfig upgraded = ElytraConfig.load(older);
		check(upgraded.storedMode() == null && !upgraded.isEnabled() && upgraded.isEnabled(Feature.INSTANT_FLY)
						&& upgraded.get(Tuning.ELYTRA_BOOST_DURATION) == 40.0
						&& upgraded.multiplayerMode() == MultiplayerMode.WHITELIST,
				"a 1.2.0 file should load without a chosen mode and keep its settings");

		config.setMode(ConfigMode.CUSTOM);
		check(read(path).contains("\"mode\": \"custom\""), "a chosen mode should be saved");
		check(config.effectiveMode() == ConfigMode.CUSTOM, "a chosen custom mode should apply");

		config.setMode(ConfigMode.ONECONFIG);
		ElytraConfig reloaded = ElytraConfig.load(path);
		check(reloaded.storedMode() == ConfigMode.ONECONFIG, "OneConfig mode should be saved");
		check(reloaded.effectiveMode() == unchosen, "OneConfig mode should apply only while OneConfig is installed, "
				+ "expected " + unchosen + ", was " + reloaded.effectiveMode());

		config.setEnabled(true);
		config.setEnabled(Feature.INSTANT_FLY, true);
		config.setSingleplayerDefault(false);
		config.setResetOnWorldExit(true);
		config.setMode(ConfigMode.DISABLED);
		FeatureController controller = new FeatureController(config::effective, config::editable);
		controller.onJoin(Scene.SINGLEPLAYER);
		check(config.isEnabled(), "disabled mode should not apply the reset rules");
		check(!controller.isActive(Feature.INSTANT_FLY), "disabled mode should keep every feature off");
		check(ElytraValues.copyOf(config.effective()).equals(ElytraValues.DISABLED),
				"disabled mode should apply the disabled values");
		check(config.editable().isEmpty() && !controller.isAvailable(), "disabled mode should offer nothing to edit");
		check(controller.toggle().outcome() == FeatureController.Outcome.UNAVAILABLE && config.isEnabled(),
				"toggling the main switch should be unavailable in disabled mode");
		for (Feature feature : Feature.values()) {
			boolean before = config.isEnabled(feature);
			check(controller.toggle(feature).outcome() == FeatureController.Outcome.UNAVAILABLE,
					"toggling " + feature + " should be unavailable in disabled mode");
			check(config.isEnabled(feature) == before, "toggling " + feature + " in disabled mode should change nothing");
		}
		check(controller.setEnabled(Feature.FULLY_CONTROLLED, true).isEmpty()
						&& !config.isEnabled(Feature.FULLY_CONTROLLED),
				"turning a feature on in disabled mode should change nothing");

		config.setMode(ConfigMode.CUSTOM);
		check(controller.isActive(Feature.INSTANT_FLY), "custom mode should apply the custom settings again");
	}

	private static void checkTuningSteps() {
		for (Tuning tuning : Tuning.values()) {
			check(tuning.valueAt(tuning.stepOf(tuning.defaultValue())) == tuning.defaultValue(),
					tuning + "'s default should be a slider value");
			for (int step = 0; step <= tuning.steps(); step++) {
				check(tuning.stepOf(tuning.valueAt(step)) == step, tuning + " should map slider step " + step + " back");
			}
		}
	}

	private static void checkContradictingFeatures(final Path directory) {
		ElytraConfig config = ElytraConfig.load(directory.resolve("conflicts.json"));
		FeatureController controller = customController(config);
		controller.onJoin(Scene.SINGLEPLAYER);

		check(controller.setEnabled(Feature.AUTOPILOT, true).isEmpty(), "nothing should be turned off yet");
		check(controller.setEnabled(Feature.PARTIALLY_CONTROLLED, true).equals(List.of(Feature.AUTOPILOT)),
				"Partially Controlled Flying should turn Autopilot off");
		FeatureController.ToggleResult result = controller.toggle(Feature.FULLY_CONTROLLED);
		check(result.outcome() == FeatureController.Outcome.ENABLED
						&& result.turnedOff().equals(List.of(Feature.PARTIALLY_CONTROLLED)),
				"toggling Fully Controlled Flying on should turn Partially Controlled Flying off");
		check(controller.toggle(Feature.NO_GLIDING).turnedOff().isEmpty(), "No Gliding contradicts nothing that is on");
		check(controller.toggle(Feature.FAKE_ELYTRA).turnedOff().equals(List.of(Feature.NO_GLIDING)),
				"Fake Elytra should turn No Gliding off");
		check(controller.setEnabled(Feature.GROUND_GLIDE, true).isEmpty(), "Ground Glide contradicts nothing that is on");
		check(controller.setEnabled(Feature.INSTANT_LANDING, true).equals(List.of(Feature.GROUND_GLIDE)),
				"Instant Landing should turn Ground Glide off");
		check(controller.setEnabled(Feature.FULLY_CONTROLLED, false).isEmpty(), "turning off should not affect others");
		check(controller.isActive(Feature.FAKE_ELYTRA) && !controller.isActive(Feature.FULLY_CONTROLLED),
				"the states should match what was set");
	}

	/**
	 * The main switch gates every feature without changing the features' own states.
	 */
	private static void checkMainSwitch(final Path directory) {
		ElytraConfig config = ElytraConfig.load(directory.resolve("main-switch.json"));
		FeatureController controller = customController(config);
		controller.onJoin(Scene.SINGLEPLAYER);
		controller.setEnabled(Feature.INSTANT_FLY, true);
		check(controller.isActive(Feature.INSTANT_FLY), "a feature should act while the main switch is on");

		check(controller.toggle().outcome() == FeatureController.Outcome.DISABLED, "the main switch should turn off");
		check(!controller.isActive(Feature.INSTANT_FLY), "no feature should act while the main switch is off");
		check(config.isEnabled(Feature.INSTANT_FLY), "the main switch should leave the feature turned on");
		check(controller.toggle().outcome() == FeatureController.Outcome.ENABLED, "the main switch should turn on again");
		check(controller.isActive(Feature.INSTANT_FLY), "the feature should act again");
	}

	private static void checkMultiplayerRules(final Path directory) {
		ElytraConfig config = ElytraConfig.load(directory.resolve("rules.json"));
		FeatureController controller = customController(config);
		Feature probe = Feature.ELYTRA_BOOST;
		config.setEnabled(probe, true);

		check(!controller.isActive(probe), "nothing should be active outside a world");
		controller.onJoin(Scene.SINGLEPLAYER);
		check(controller.isActive(probe), "singleplayer should always be allowed");

		controller.onJoin(SERVER_A);
		check(!controller.isAllowed() && !controller.isActive(probe), "the disabled mode should rule out every server");
		check(controller.toggle(probe).outcome() == FeatureController.Outcome.BLOCKED, "toggling should be blocked");
		check(config.isEnabled(probe), "a blocked toggle should leave the state unchanged");

		config.setServers(List.of("a.example.com"));
		config.setMultiplayerMode(MultiplayerMode.WHITELIST);
		check(controller.isActive(probe), "a whitelisted server should be allowed");
		controller.onJoin(SERVER_B);
		check(!controller.isAllowed(), "a server missing from the whitelist should be ruled out");
		controller.onJoin(UNKNOWN_SERVER);
		check(!controller.isAllowed(), "an unknown address should not count as whitelisted");

		config.setMultiplayerMode(MultiplayerMode.BLACKLIST);
		check(controller.isAllowed(), "an unknown address should not count as blacklisted");
		controller.onJoin(SERVER_B);
		check(controller.isAllowed(), "a server missing from the blacklist should be allowed");
		controller.onJoin(SERVER_A);
		check(!controller.isAllowed(), "a blacklisted server should be ruled out");

		controller.onDisconnect();
		check(!controller.isActive(probe), "nothing should be active after disconnecting");
	}

	/**
	 * The reset rules restore the main switch on joining an allowed world. Restarting the game is not possible in a
	 * game test, so this is also where "reset on game exit" is covered: a fresh controller stands for a game that has
	 * just started.
	 */
	private static void checkResetRules(final Path directory) {
		ElytraConfig config = ElytraConfig.load(directory.resolve("reset.json"));
		config.setEnabled(Feature.INSTANT_FLY, true);
		config.setResetOnGameExit(true);
		config.setEnabled(false);

		FeatureController controller = customController(config);
		controller.onJoin(SERVER_A);
		check(!config.isEnabled(), "a ruled-out server should not apply the game exit reset");
		controller.onDisconnect();
		controller.onJoin(Scene.SINGLEPLAYER);
		check(config.isEnabled(), "the first allowed world after starting should restore the default");
		controller.onDisconnect();
		config.setEnabled(false);
		controller.onJoin(Scene.SINGLEPLAYER);
		check(!config.isEnabled(), "later worlds should keep the state without reset on world exit");
		controller.onDisconnect();

		config.setResetOnWorldExit(true);
		controller.onJoin(Scene.SINGLEPLAYER);
		check(config.isEnabled(), "reset on world exit should restore the singleplayer default");
		controller.onDisconnect();

		config.setMultiplayerMode(MultiplayerMode.WHITELIST);
		config.setServers(List.of("a.example.com"));
		config.setMultiplayerDefault(false);
		controller.onJoin(SERVER_A);
		check(!config.isEnabled(), "an allowed server should restore the server default");
		check(config.isEnabled(Feature.INSTANT_FLY), "a reset should only change the main switch");
		controller.onDisconnect();
	}

	/**
	 * Settings without scene rules, as OneConfig's are, start with the main switch off. Once it is on, every scene
	 * allows the features, joining a world resets nothing, and contradicting features still turn each other off.
	 */
	private static void checkWithoutSceneRules() {
		check(ElytraValues.ONECONFIG_DEFAULTS.sceneRules() == null, "OneConfig's settings should have no scene rules");
		SettingsWithoutSceneRules settings = new SettingsWithoutSceneRules();
		check(!settings.isEnabled(), "OneConfig's main switch should be off by default");
		FeatureController controller = new FeatureController(() -> settings, () -> Optional.of(settings));
		controller.setEnabled(Feature.INSTANT_FLY, true);
		controller.onJoin(SERVER_A);
		check(controller.isAllowed() && !controller.isActive(Feature.INSTANT_FLY),
				"without scene rules, a server should be allowed while the main switch is off");
		check(controller.toggle().outcome() == FeatureController.Outcome.ENABLED,
				"the main switch should work on any server without scene rules");
		check(controller.toggle(Feature.AUTOPILOT).turnedOff().isEmpty()
						&& controller.toggle(Feature.FULLY_CONTROLLED).turnedOff().equals(List.of(Feature.AUTOPILOT)),
				"contradicting features should turn each other off without scene rules too");
		controller.onDisconnect();

		for (Scene scene : List.of(Scene.SINGLEPLAYER, SERVER_A, SERVER_B, UNKNOWN_SERVER)) {
			controller.onJoin(scene);
			check(controller.isActive(Feature.INSTANT_FLY), "without scene rules, features should act in " + scene);
			check(settings.isEnabled(), "without scene rules, joining " + scene + " should reset nothing");
			controller.onDisconnect();
		}
	}

	/** A controller that reads the custom settings of {@code config}, whatever its mode. */
	private static FeatureController customController(final ElytraConfig config) {
		return new FeatureController(() -> config, () -> Optional.of(config));
	}

	/** Editable settings without scene rules, standing in for OneConfig's, which only exist while it is installed. */
	private static final class SettingsWithoutSceneRules implements EditableSettings {
		private final Set<Feature> features = EnumSet.noneOf(Feature.class);
		private boolean enabled = ElytraValues.ONECONFIG_DEFAULTS.isEnabled();

		@Override
		public boolean isEnabled() {
			return this.enabled;
		}

		@Override
		public void setEnabled(final boolean enabled) {
			this.enabled = enabled;
		}

		@Override
		public boolean isEnabled(final Feature feature) {
			return this.features.contains(feature);
		}

		@Override
		public void setEnabled(final Feature feature, final boolean enabled) {
			if (enabled) {
				this.features.add(feature);
			} else {
				this.features.remove(feature);
			}
		}

		@Override
		public double get(final Tuning tuning) {
			return ElytraValues.ONECONFIG_DEFAULTS.get(tuning);
		}

		@Override
		public boolean chestSwapOnJump() {
			return ElytraValues.ONECONFIG_DEFAULTS.chestSwapOnJump();
		}

		@Override
		public boolean chestSwapBack() {
			return ElytraValues.ONECONFIG_DEFAULTS.chestSwapBack();
		}

		@Override
		public @Nullable SceneRules sceneRules() {
			return null;
		}
	}

	private static void checkAddressMatching() {
		checkMatch("mc.example.com", "mc.example.com", true);
		checkMatch("MC.Example.com", "mc.example.COM:25565", true);
		checkMatch("mc.example.com", "mc.example.com:25566", true);
		checkMatch("mc.example.com:25566", "mc.example.com", false);
		checkMatch("mc.example.com", "play.example.com", false);
		checkMatch("192.168.1.5", "192.168.1.5:51234", true);
		checkMatch("[::1]:25565", "[::1]", true);
		checkMatch("bücher.example", "xn--bcher-kva.example", true);
		checkMatch("localhost", "localhost:41234", true);
		for (String invalid : List.of("", "   ", "mc.example.com:abc", "mc.example.com:99999", "mc example.com")) {
			check(!ServerAddresses.isValid(invalid), "'" + invalid + "' should be invalid");
		}
	}

	private static void checkMatch(final String entry, final String address, final boolean expected) {
		check(ServerAddresses.matches(entry, address) == expected,
				"'" + entry + "' should " + (expected ? "" : "not ") + "match '" + address + "'");
	}

	private static Path createTempDirectory() {
		try {
			return Files.createTempDirectory("elytra-gametest");
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void write(final Path path, final String content) {
		try {
			Files.writeString(path, content);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static String read(final Path path) {
		try {
			return Files.readString(path);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
