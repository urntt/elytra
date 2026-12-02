package com.urntt.elytra.config;

/**
 * Translation keys of the settings, shared by the configuration screen, the features, the key bindings, and the
 * OneConfig integration. They are compile-time constants so that OneConfig's option annotations can use them.
 */
public final class SettingKeys {
	private static final String PREFIX = "options.elytra.";
	/** Start of a feature's name key; the rest is the feature's id. */
	public static final String FEATURE_PREFIX = PREFIX + "feature.";
	/** Start of a numeric setting's caption key; the rest is the setting's id. */
	public static final String TUNING_PREFIX = PREFIX + "tuning.";

	public static final String TITLE = PREFIX + "title";
	public static final String MODE = PREFIX + "mode";
	public static final String ONECONFIG_MISSING = PREFIX + "mode.oneconfig.missing";
	public static final String OPEN_ONECONFIG = PREFIX + "open_oneconfig";

	public static final String SECTION_CURRENT = PREFIX + "section.current";
	public static final String SECTION_GLIDING = PREFIX + "section.gliding";
	public static final String SECTION_FLIGHT_CONTROL = PREFIX + "section.flight_control";
	public static final String SECTION_EQUIPMENT = PREFIX + "section.equipment";
	public static final String SECTION_DEFAULTS = PREFIX + "section.defaults";
	public static final String SECTION_RESET = PREFIX + "section.reset";
	public static final String SECTION_MULTIPLAYER = PREFIX + "section.multiplayer";

	/** The main switch. */
	public static final String ENABLED = PREFIX + "enabled";

	public static final String FAKE_ELYTRA = FEATURE_PREFIX + "fake_elytra";
	public static final String NO_GLIDING = FEATURE_PREFIX + "no_gliding";
	public static final String GROUND_GLIDE = FEATURE_PREFIX + "ground_glide";
	public static final String INSTANT_LANDING = FEATURE_PREFIX + "instant_landing";
	public static final String INSTANT_FLY = FEATURE_PREFIX + "instant_fly";
	public static final String STOP_IN_WATER = FEATURE_PREFIX + "stop_in_water";
	public static final String KEEP_POSE = FEATURE_PREFIX + "keep_pose";
	public static final String FULLY_CONTROLLED = FEATURE_PREFIX + "fully_controlled";
	public static final String PARTIALLY_CONTROLLED = FEATURE_PREFIX + "partially_controlled";
	public static final String NO_CRASH = FEATURE_PREFIX + "no_crash";
	public static final String AUTOPILOT = FEATURE_PREFIX + "autopilot";
	public static final String ELYTRA_REPLACE = FEATURE_PREFIX + "elytra_replace";
	public static final String CHEST_SWAP = FEATURE_PREFIX + "chest_swap";
	public static final String ELYTRA_BOOST = FEATURE_PREFIX + "elytra_boost";
	public static final String INSTANT_STOP = FEATURE_PREFIX + "instant_stop";

	public static final String FULLY_CONTROLLED_HORIZONTAL_SPEED = TUNING_PREFIX + "fully_controlled.horizontal_speed";
	public static final String FULLY_CONTROLLED_VERTICAL_SPEED = TUNING_PREFIX + "fully_controlled.vertical_speed";
	public static final String PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION =
			TUNING_PREFIX + "partially_controlled.horizontal_acceleration";
	public static final String PARTIALLY_CONTROLLED_ASCEND_ACCELERATION =
			TUNING_PREFIX + "partially_controlled.ascend_acceleration";
	public static final String PARTIALLY_CONTROLLED_DESCEND_ACCELERATION =
			TUNING_PREFIX + "partially_controlled.descend_acceleration";
	public static final String PARTIALLY_CONTROLLED_DESCENT_SCALE =
			TUNING_PREFIX + "partially_controlled.descent_scale";
	public static final String PARTIALLY_CONTROLLED_ACCELERATION_SCALE =
			TUNING_PREFIX + "partially_controlled.acceleration_scale";
	public static final String PARTIALLY_CONTROLLED_MAX_SPEED = TUNING_PREFIX + "partially_controlled.max_speed";
	public static final String ELYTRA_REPLACE_MIN_DURABILITY = TUNING_PREFIX + "elytra_replace.min_durability";
	public static final String ELYTRA_BOOST_DURATION = TUNING_PREFIX + "elytra_boost.duration";

	public static final String CHEST_SWAP_ON_JUMP = PREFIX + "chest_swap.on_jump";
	public static final String CHEST_SWAP_BACK = PREFIX + "chest_swap.back";

	public static final String SINGLEPLAYER_DEFAULT = PREFIX + "singleplayer_default";
	public static final String MULTIPLAYER_DEFAULT = PREFIX + "multiplayer_default";
	public static final String RESET_ON_WORLD_EXIT = PREFIX + "reset_on_world_exit";
	public static final String RESET_ON_GAME_EXIT = PREFIX + "reset_on_game_exit";

	public static final String MULTIPLAYER_MODE = PREFIX + "multiplayer_mode";
	public static final String MULTIPLAYER_WARNING = MULTIPLAYER_MODE + ".warning";
	public static final String EDIT_SERVERS = PREFIX + "edit_servers";

	/** Suffix of the key that describes a setting, shown as its tooltip. */
	public static final String DESCRIPTION = ".description";

	private SettingKeys() {
	}
}
