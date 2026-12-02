package com.urntt.elytra;

import com.urntt.elytra.config.SettingKeys;
import java.util.Optional;
import net.minecraft.network.chat.Component;

/**
 * The features the player can turn on and off individually, each with its own toggle key. All features are off by
 * default, and the mod's main switch ({@code ElytraSettings.isEnabled()}) gates all of them at once.
 */
public enum Feature {
	FAKE_ELYTRA(SettingKeys.FAKE_ELYTRA, Group.GLIDE_PERMISSION),
	NO_GLIDING(SettingKeys.NO_GLIDING, Group.GLIDE_PERMISSION),
	GROUND_GLIDE(SettingKeys.GROUND_GLIDE, Group.LANDING),
	INSTANT_LANDING(SettingKeys.INSTANT_LANDING, Group.LANDING),
	INSTANT_FLY(SettingKeys.INSTANT_FLY, null),
	STOP_IN_WATER(SettingKeys.STOP_IN_WATER, null),
	KEEP_POSE(SettingKeys.KEEP_POSE, null),
	FULLY_CONTROLLED(SettingKeys.FULLY_CONTROLLED, Group.FLIGHT_CONTROL),
	PARTIALLY_CONTROLLED(SettingKeys.PARTIALLY_CONTROLLED, Group.FLIGHT_CONTROL),
	NO_CRASH(SettingKeys.NO_CRASH, null),
	AUTOPILOT(SettingKeys.AUTOPILOT, Group.FLIGHT_CONTROL),
	ELYTRA_REPLACE(SettingKeys.ELYTRA_REPLACE, null),
	CHEST_SWAP(SettingKeys.CHEST_SWAP, null),
	ELYTRA_BOOST(SettingKeys.ELYTRA_BOOST, null),
	INSTANT_STOP(SettingKeys.INSTANT_STOP, null);

	/**
	 * Features that contradict each other. Turning one on turns the others in its group off.
	 */
	public enum Group {
		/** Gliding without an elytra versus never gliding. */
		GLIDE_PERMISSION,
		/** Gliding on along the ground versus standing up the moment the glide touches it. */
		LANDING,
		/** Ways of steering a glide that replace or override each other. */
		FLIGHT_CONTROL
	}

	private final String nameKey;
	private final String id;
	private final Optional<Group> group;

	Feature(final String nameKey, final Group group) {
		this.nameKey = nameKey;
		this.id = nameKey.substring(SettingKeys.FEATURE_PREFIX.length());
		this.group = Optional.ofNullable(group);
	}

	/** The name used in the configuration file and in the toggle key's name: the last part of the name key. */
	public String id() {
		return this.id;
	}

	public Optional<Group> group() {
		return this.group;
	}

	/** Returns whether turning this feature on turns {@code other} off. */
	public boolean conflictsWith(final Feature other) {
		return other != this && this.group.isPresent() && this.group.equals(other.group);
	}

	/**
	 * Translation key of the feature's name, used on the configuration screen, in action bar messages, and in OneConfig.
	 * Adding {@link SettingKeys#DESCRIPTION} gives its description.
	 */
	public String nameKey() {
		return this.nameKey;
	}

	public Component displayName() {
		return Component.translatable(this.nameKey());
	}

	/** Translation key of the key binding that toggles the feature. */
	public String toggleKeyName() {
		return "key.elytra.toggle." + this.id;
	}
}
