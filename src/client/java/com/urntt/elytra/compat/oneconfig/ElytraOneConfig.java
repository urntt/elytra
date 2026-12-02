package com.urntt.elytra.compat.oneconfig;

import com.urntt.elytra.ElytraClient;
import com.urntt.elytra.Feature;
import com.urntt.elytra.config.EditableSettings;
import com.urntt.elytra.config.ElytraValues;
import com.urntt.elytra.config.SceneRules;
import com.urntt.elytra.config.SettingKeys;
import com.urntt.elytra.config.Tuning;
import com.urntt.elytra.config.TuningRanges;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;

/**
 * The settings OneConfig manages in OneConfig mode: the main switch, which is the toggle on the mod's card and off by
 * default, the features, their numeric settings, and Chest Swap's options, with the same defaults as the mod's own.
 * There are no defaults, reset rules, or multiplayer rules; OneConfig's profiles take their place, so once the main
 * switch is on, the features apply in singleplayer and on every server. Titles, descriptions, and subcategories are the
 * mod's translation keys, which OneConfig translates.
 *
 * <p>Each feature's field is named after the feature in lower camel case, so that turning a feature on in OneConfig's
 * screen can turn off the features it contradicts.
 */
public final class ElytraOneConfig extends Config implements EditableSettings {
	/**
	 * OneConfig keeps its files in the same config directory as the mod's own {@code elytra.json} and watches them
	 * for changes, so its file needs a name of its own.
	 */
	private static final String FILE_NAME = ElytraClient.MOD_ID + "-oneconfig.json";

	/** The mod icon, as named in {@code fabric.mod.json}, as a resource path for OneConfig's mod card. */
	private static final String ICON_PATH = "/assets/" + ElytraClient.MOD_ID + "/icon.png";

	/** The toggle on the mod's OneConfig card, which is the main switch. */
	@MasterToggle
	public boolean enabled = ElytraValues.ONECONFIG_DEFAULTS.isEnabled();

	@Switch(
			title = SettingKeys.FAKE_ELYTRA,
			description = SettingKeys.FAKE_ELYTRA + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean fakeElytra = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.FAKE_ELYTRA);

	@Switch(
			title = SettingKeys.NO_GLIDING,
			description = SettingKeys.NO_GLIDING + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean noGliding = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.NO_GLIDING);

	@Switch(
			title = SettingKeys.GROUND_GLIDE,
			description = SettingKeys.GROUND_GLIDE + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean groundGlide = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.GROUND_GLIDE);

	@Switch(
			title = SettingKeys.INSTANT_LANDING,
			description = SettingKeys.INSTANT_LANDING + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean instantLanding = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.INSTANT_LANDING);

	@Switch(
			title = SettingKeys.INSTANT_FLY,
			description = SettingKeys.INSTANT_FLY + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean instantFly = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.INSTANT_FLY);

	@Switch(
			title = SettingKeys.STOP_IN_WATER,
			description = SettingKeys.STOP_IN_WATER + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean stopInWater = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.STOP_IN_WATER);

	@Switch(
			title = SettingKeys.KEEP_POSE,
			description = SettingKeys.KEEP_POSE + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean keepPose = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.KEEP_POSE);

	@Switch(
			title = SettingKeys.INSTANT_STOP,
			description = SettingKeys.INSTANT_STOP + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_GLIDING)
	public boolean instantStop = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.INSTANT_STOP);

	@Switch(
			title = SettingKeys.FULLY_CONTROLLED,
			description = SettingKeys.FULLY_CONTROLLED + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_FLIGHT_CONTROL)
	public boolean fullyControlled = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.FULLY_CONTROLLED);

	@Switch(
			title = SettingKeys.PARTIALLY_CONTROLLED,
			description = SettingKeys.PARTIALLY_CONTROLLED + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_FLIGHT_CONTROL)
	public boolean partiallyControlled = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.PARTIALLY_CONTROLLED);

	@Switch(
			title = SettingKeys.AUTOPILOT,
			description = SettingKeys.AUTOPILOT + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_FLIGHT_CONTROL)
	public boolean autopilot = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.AUTOPILOT);

	@Switch(
			title = SettingKeys.NO_CRASH,
			description = SettingKeys.NO_CRASH + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_FLIGHT_CONTROL)
	public boolean noCrash = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.NO_CRASH);

	@Switch(
			title = SettingKeys.ELYTRA_BOOST,
			description = SettingKeys.ELYTRA_BOOST + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_FLIGHT_CONTROL)
	public boolean elytraBoost = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.ELYTRA_BOOST);

	@Slider(
			title = SettingKeys.FULLY_CONTROLLED_HORIZONTAL_SPEED,
			description = SettingKeys.FULLY_CONTROLLED_HORIZONTAL_SPEED + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.FULLY_CONTROLLED,
			min = (float) TuningRanges.FULLY_CONTROLLED_HORIZONTAL_SPEED_MIN,
			max = (float) TuningRanges.FULLY_CONTROLLED_HORIZONTAL_SPEED_MAX,
			step = (float) TuningRanges.FULLY_CONTROLLED_HORIZONTAL_SPEED_STEP,
			formatter = UnitFormatter.BlocksPerTick.class)
	public float fullyControlledHorizontalSpeed = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.FULLY_CONTROLLED_HORIZONTAL_SPEED);

	@Slider(
			title = SettingKeys.FULLY_CONTROLLED_VERTICAL_SPEED,
			description = SettingKeys.FULLY_CONTROLLED_VERTICAL_SPEED + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.FULLY_CONTROLLED,
			min = (float) TuningRanges.FULLY_CONTROLLED_VERTICAL_SPEED_MIN,
			max = (float) TuningRanges.FULLY_CONTROLLED_VERTICAL_SPEED_MAX,
			step = (float) TuningRanges.FULLY_CONTROLLED_VERTICAL_SPEED_STEP,
			formatter = UnitFormatter.BlocksPerTick.class)
	public float fullyControlledVerticalSpeed = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.FULLY_CONTROLLED_VERTICAL_SPEED);

	@Slider(
			title = SettingKeys.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION,
			description = SettingKeys.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.PARTIALLY_CONTROLLED,
			min = (float) TuningRanges.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_MIN,
			max = (float) TuningRanges.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_MAX,
			step = (float) TuningRanges.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_STEP,
			formatter = UnitFormatter.BlocksPerTickPerTick.class)
	public float partiallyControlledHorizontalAcceleration = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION);

	@Slider(
			title = SettingKeys.PARTIALLY_CONTROLLED_MAX_SPEED,
			description = SettingKeys.PARTIALLY_CONTROLLED_MAX_SPEED + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.PARTIALLY_CONTROLLED,
			min = (float) TuningRanges.PARTIALLY_CONTROLLED_MAX_SPEED_MIN,
			max = (float) TuningRanges.PARTIALLY_CONTROLLED_MAX_SPEED_MAX,
			step = (float) TuningRanges.PARTIALLY_CONTROLLED_MAX_SPEED_STEP,
			formatter = UnitFormatter.BlocksPerTick.class)
	public float partiallyControlledMaxSpeed = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.PARTIALLY_CONTROLLED_MAX_SPEED);

	@Slider(
			title = SettingKeys.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION,
			description = SettingKeys.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.PARTIALLY_CONTROLLED,
			min = (float) TuningRanges.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_MIN,
			max = (float) TuningRanges.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_MAX,
			step = (float) TuningRanges.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_STEP,
			formatter = UnitFormatter.BlocksPerTickPerTick.class)
	public float partiallyControlledAscendAcceleration = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION);

	@Slider(
			title = SettingKeys.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION,
			description = SettingKeys.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.PARTIALLY_CONTROLLED,
			min = (float) TuningRanges.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_MIN,
			max = (float) TuningRanges.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_MAX,
			step = (float) TuningRanges.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_STEP,
			formatter = UnitFormatter.BlocksPerTickPerTick.class)
	public float partiallyControlledDescendAcceleration = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION);

	@Slider(
			title = SettingKeys.PARTIALLY_CONTROLLED_DESCENT_SCALE,
			description = SettingKeys.PARTIALLY_CONTROLLED_DESCENT_SCALE + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.PARTIALLY_CONTROLLED,
			min = (float) TuningRanges.PARTIALLY_CONTROLLED_DESCENT_SCALE_MIN,
			max = (float) TuningRanges.PARTIALLY_CONTROLLED_DESCENT_SCALE_MAX,
			step = (float) TuningRanges.PARTIALLY_CONTROLLED_DESCENT_SCALE_STEP,
			formatter = UnitFormatter.Percent.class)
	public float partiallyControlledDescentScale = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.PARTIALLY_CONTROLLED_DESCENT_SCALE);

	@Slider(
			title = SettingKeys.PARTIALLY_CONTROLLED_ACCELERATION_SCALE,
			description = SettingKeys.PARTIALLY_CONTROLLED_ACCELERATION_SCALE + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.PARTIALLY_CONTROLLED,
			min = (float) TuningRanges.PARTIALLY_CONTROLLED_ACCELERATION_SCALE_MIN,
			max = (float) TuningRanges.PARTIALLY_CONTROLLED_ACCELERATION_SCALE_MAX,
			step = (float) TuningRanges.PARTIALLY_CONTROLLED_ACCELERATION_SCALE_STEP,
			formatter = UnitFormatter.Percent.class)
	public float partiallyControlledAccelerationScale = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.PARTIALLY_CONTROLLED_ACCELERATION_SCALE);

	@Slider(
			title = SettingKeys.ELYTRA_BOOST_DURATION,
			description = SettingKeys.ELYTRA_BOOST_DURATION + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.ELYTRA_BOOST,
			min = (float) TuningRanges.ELYTRA_BOOST_DURATION_MIN,
			max = (float) TuningRanges.ELYTRA_BOOST_DURATION_MAX,
			step = (float) TuningRanges.ELYTRA_BOOST_DURATION_STEP,
			formatter = UnitFormatter.Ticks.class)
	public float elytraBoostDuration = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.ELYTRA_BOOST_DURATION);

	@Switch(
			title = SettingKeys.ELYTRA_REPLACE,
			description = SettingKeys.ELYTRA_REPLACE + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_EQUIPMENT)
	public boolean elytraReplace = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.ELYTRA_REPLACE);

	@Switch(
			title = SettingKeys.CHEST_SWAP,
			description = SettingKeys.CHEST_SWAP + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.SECTION_EQUIPMENT)
	public boolean chestSwap = ElytraValues.ONECONFIG_DEFAULTS.isEnabled(Feature.CHEST_SWAP);

	@Slider(
			title = SettingKeys.ELYTRA_REPLACE_MIN_DURABILITY,
			description = SettingKeys.ELYTRA_REPLACE_MIN_DURABILITY + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.ELYTRA_REPLACE,
			min = (float) TuningRanges.ELYTRA_REPLACE_MIN_DURABILITY_MIN,
			max = (float) TuningRanges.ELYTRA_REPLACE_MIN_DURABILITY_MAX,
			step = (float) TuningRanges.ELYTRA_REPLACE_MIN_DURABILITY_STEP,
			formatter = UnitFormatter.Durability.class)
	public float elytraReplaceMinDurability = (float) ElytraValues.ONECONFIG_DEFAULTS.get(Tuning.ELYTRA_REPLACE_MIN_DURABILITY);

	@Switch(
			title = SettingKeys.CHEST_SWAP_ON_JUMP,
			description = SettingKeys.CHEST_SWAP_ON_JUMP + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.CHEST_SWAP)
	public boolean chestSwapOnJump = ElytraValues.ONECONFIG_DEFAULTS.chestSwapOnJump();

	@Switch(
			title = SettingKeys.CHEST_SWAP_BACK,
			description = SettingKeys.CHEST_SWAP_BACK + SettingKeys.DESCRIPTION,
			subcategory = SettingKeys.CHEST_SWAP)
	public boolean chestSwapBack = ElytraValues.ONECONFIG_DEFAULTS.chestSwapBack();

	public ElytraOneConfig() {
		super(FILE_NAME, ICON_PATH, ElytraClient.MOD_ID, Category.UTILITY);
		for (Feature feature : Feature.values()) {
			// Turning a feature on in OneConfig's screen turns off the features it contradicts, as the toggle keys do.
			this.<Boolean>addCallback(fieldName(feature), enabled -> {
				if (Boolean.TRUE.equals(enabled)) {
					for (Feature other : Feature.values()) {
						if (feature.conflictsWith(other)) {
							this.getProperty(fieldName(other)).setAs(false);
						}
					}
				}
				return false;
			});
		}
	}

	/** Keeps only the first of several contradicting features turned on, as the mod's own configuration does. */
	@Override
	protected void onInitialized(final Tree tree) {
		boolean changed = false;
		for (Feature feature : Feature.values()) {
			if (this.isEnabled(feature)) {
				for (Feature other : Feature.values()) {
					if (other.ordinal() > feature.ordinal() && feature.conflictsWith(other) && this.isEnabled(other)) {
						this.setField(other, false);
						changed = true;
					}
				}
			}
		}
		if (changed) {
			this.save();
		}
	}

	@Override
	public boolean isEnabled() {
		return this.enabled;
	}

	@Override
	public void setEnabled(final boolean enabled) {
		this.enabled = enabled;
		this.save();
	}

	@Override
	public boolean isEnabled(final Feature feature) {
		return switch (feature) {
			case FAKE_ELYTRA -> this.fakeElytra;
			case NO_GLIDING -> this.noGliding;
			case GROUND_GLIDE -> this.groundGlide;
			case INSTANT_LANDING -> this.instantLanding;
			case INSTANT_FLY -> this.instantFly;
			case STOP_IN_WATER -> this.stopInWater;
			case KEEP_POSE -> this.keepPose;
			case FULLY_CONTROLLED -> this.fullyControlled;
			case PARTIALLY_CONTROLLED -> this.partiallyControlled;
			case NO_CRASH -> this.noCrash;
			case AUTOPILOT -> this.autopilot;
			case ELYTRA_REPLACE -> this.elytraReplace;
			case CHEST_SWAP -> this.chestSwap;
			case ELYTRA_BOOST -> this.elytraBoost;
			case INSTANT_STOP -> this.instantStop;
		};
	}

	@Override
	public void setEnabled(final Feature feature, final boolean enabled) {
		this.setField(feature, enabled);
		this.save();
	}

	@Override
	public double get(final Tuning tuning) {
		float value = switch (tuning) {
			case FULLY_CONTROLLED_HORIZONTAL_SPEED -> this.fullyControlledHorizontalSpeed;
			case FULLY_CONTROLLED_VERTICAL_SPEED -> this.fullyControlledVerticalSpeed;
			case PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION -> this.partiallyControlledHorizontalAcceleration;
			case PARTIALLY_CONTROLLED_ASCEND_ACCELERATION -> this.partiallyControlledAscendAcceleration;
			case PARTIALLY_CONTROLLED_DESCEND_ACCELERATION -> this.partiallyControlledDescendAcceleration;
			case PARTIALLY_CONTROLLED_DESCENT_SCALE -> this.partiallyControlledDescentScale;
			case PARTIALLY_CONTROLLED_ACCELERATION_SCALE -> this.partiallyControlledAccelerationScale;
			case PARTIALLY_CONTROLLED_MAX_SPEED -> this.partiallyControlledMaxSpeed;
			case ELYTRA_REPLACE_MIN_DURABILITY -> this.elytraReplaceMinDurability;
			case ELYTRA_BOOST_DURATION -> this.elytraBoostDuration;
		};
		return tuning.normalize(value);
	}

	@Override
	public boolean chestSwapOnJump() {
		return this.chestSwapOnJump;
	}

	@Override
	public boolean chestSwapBack() {
		return this.chestSwapBack;
	}

	/** OneConfig has no scene rules; its profiles take their place. */
	@Override
	public @Nullable SceneRules sceneRules() {
		return ElytraValues.ONECONFIG_DEFAULTS.sceneRules();
	}

	private void setField(final Feature feature, final boolean enabled) {
		switch (feature) {
			case FAKE_ELYTRA -> this.fakeElytra = enabled;
			case NO_GLIDING -> this.noGliding = enabled;
			case GROUND_GLIDE -> this.groundGlide = enabled;
			case INSTANT_LANDING -> this.instantLanding = enabled;
			case INSTANT_FLY -> this.instantFly = enabled;
			case STOP_IN_WATER -> this.stopInWater = enabled;
			case KEEP_POSE -> this.keepPose = enabled;
			case FULLY_CONTROLLED -> this.fullyControlled = enabled;
			case PARTIALLY_CONTROLLED -> this.partiallyControlled = enabled;
			case NO_CRASH -> this.noCrash = enabled;
			case AUTOPILOT -> this.autopilot = enabled;
			case ELYTRA_REPLACE -> this.elytraReplace = enabled;
			case CHEST_SWAP -> this.chestSwap = enabled;
			case ELYTRA_BOOST -> this.elytraBoost = enabled;
			case INSTANT_STOP -> this.instantStop = enabled;
		}
	}

	/** The name of {@code feature}'s field, which is also the name of its OneConfig property. */
	private static String fieldName(final Feature feature) {
		String[] words = feature.name().toLowerCase(Locale.ROOT).split("_");
		StringBuilder name = new StringBuilder(words[0]);
		for (int i = 1; i < words.length; i++) {
			name.append(Character.toUpperCase(words[i].charAt(0))).append(words[i].substring(1));
		}
		return name.toString();
	}
}
