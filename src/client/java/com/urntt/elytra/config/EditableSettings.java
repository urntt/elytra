package com.urntt.elytra.config;

import com.urntt.elytra.Feature;

/**
 * Settings that the toggle key bindings and the reset rules can change: the mod's own settings and the ones
 * registered with OneConfig.
 */
public interface EditableSettings extends ElytraSettings {
	/** Changes and saves the main switch. */
	void setEnabled(boolean enabled);

	/**
	 * Changes and saves whether {@code feature} is turned on. It leaves contradicting features alone; the feature
	 * controller turns them off.
	 */
	void setEnabled(Feature feature, boolean enabled);
}
