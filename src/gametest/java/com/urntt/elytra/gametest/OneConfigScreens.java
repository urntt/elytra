package com.urntt.elytra.gametest;

import org.polyfrost.oneconfig.api.ui.v1.OneConfigUI;

/**
 * Opens OneConfig's screens. This class references OneConfig's UI API, so only call it while OneConfig is installed;
 * otherwise it is never loaded.
 */
final class OneConfigScreens {
	private OneConfigScreens() {
	}

	/** Opens OneConfig's mod list, whose cards show each mod's toggle. */
	static void openModList() {
		OneConfigUI.open();
	}
}
