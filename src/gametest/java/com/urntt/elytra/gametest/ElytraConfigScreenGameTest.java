package com.urntt.elytra.gametest;

import static com.urntt.elytra.gametest.GameTestSupport.LOGGER;
import static com.urntt.elytra.gametest.GameTestSupport.check;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.urntt.elytra.ElytraClient;
import com.urntt.elytra.Feature;
import com.urntt.elytra.compat.OneConfigBridge;
import com.urntt.elytra.config.ConfigMode;
import com.urntt.elytra.config.ElytraConfig;
import com.urntt.elytra.config.ElytraConfigScreen;
import com.urntt.elytra.config.ElytraValues;
import com.urntt.elytra.config.MultiplayerMode;
import com.urntt.elytra.config.SceneRules;
import com.urntt.elytra.config.ServerListScreen;
import com.urntt.elytra.config.SettingKeys;
import com.urntt.elytra.config.Tuning;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Checks the configuration modes and the settings screen. The test client runs without OneConfig by default and with
 * it when Gradle is given {@code -PoneConfigRuntime=true}; the checks follow whichever modes are offered. It runs
 * before the tests that join a world, because the run directory starts empty, so no mode has been chosen yet. It
 * leaves custom mode selected. In English, it checks where vanilla draws the tooltips of the settings screen in every
 * mode ({@link TooltipChecks}); the server list screen has none.
 */
@SuppressWarnings("UnstableApiUsage")
public final class ElytraConfigScreenGameTest implements FabricClientGameTest {
	/** The main switch and the two Chest Swap options, besides one toggle per feature and one slider per tuning. */
	private static final int OTHER_SETTING_WIDGETS = 1 + 2;
	/** Four toggles for the defaults and reset rules, the multiplayer mode, and the server list button. */
	private static final int SCENE_RULE_WIDGETS = 4 + 2;
	/** How much of the previous screenshot, in GUI pixels, the next one shows again, so no row is cut in both. */
	private static final int PAGE_OVERLAP = 24;
	/** Mouse wheel steps between the screenshots of the OneConfig page. */
	private static final int ONECONFIG_PAGE_SCROLL = 5;
	/** Screenshots of the OneConfig page below its top. */
	private static final int ONECONFIG_PAGES = 3;
	/** A custom feature and value that differ from OneConfig's defaults, to show which settings apply. */
	private static final Feature MARKER_FEATURE = Feature.INSTANT_FLY;
	private static final Tuning MARKER_TUNING = Tuning.ELYTRA_BOOST_DURATION;

	@Override
	public void runTest(final ClientGameTestContext context) {
		ElytraConfig config = ElytraClient.config();
		boolean oneConfigInstalled = FabricLoader.getInstance().isModLoaded(OneConfigBridge.MOD_ID);
		check(OneConfigBridge.isAvailable() == oneConfigInstalled,
				"OneConfig mode should be available exactly when OneConfig is installed (installed: " + oneConfigInstalled
						+ ")");

		ConfigMode unchosen = oneConfigInstalled ? ConfigMode.ONECONFIG : ConfigMode.CUSTOM;
		check(config.storedMode() == null, "no mode should be chosen yet, was " + config.storedMode());
		check(config.effectiveMode() == unchosen, "without a choice, the mode should be " + unchosen + ", was "
				+ config.effectiveMode());
		ElytraValues applied = context.computeOnClient(client -> ElytraValues.copyOf(config.effective()));
		ElytraValues expectedDefaults = oneConfigInstalled ? ElytraValues.ONECONFIG_DEFAULTS : ElytraValues.DEFAULTS;
		check(applied.equals(expectedDefaults), "without a choice, " + unchosen + " mode's defaults should apply, was "
				+ applied);

		context.setScreen(() -> new ElytraConfigScreen(null));
		parkCursor(context);
		context.takeScreenshot("elytra-config-default");
		checkSettingWidgets(context, unchosen);

		checkModeCycle(context, config, oneConfigInstalled ? List.of(ConfigMode.values())
				: List.of(ConfigMode.DISABLED, ConfigMode.CUSTOM), unchosen);
		if (!oneConfigInstalled) {
			// A saved OneConfig mode without OneConfig shows the custom settings and says why on the mode button.
			context.runOnClient(client -> config.setMode(ConfigMode.ONECONFIG));
			context.setScreen(() -> new ElytraConfigScreen(null));
			context.waitTicks(2);
			checkSettingWidgets(context, ConfigMode.CUSTOM);
			TooltipChecks.checkScreen(context, "config-oneconfig-missing");
		}
		context.runOnClient(client -> config.setMode(ConfigMode.CUSTOM));

		context.runOnClient(client -> {
			ElytraClient.features().setEnabled(Feature.PARTIALLY_CONTROLLED, true);
			ElytraClient.features().setEnabled(Feature.ELYTRA_BOOST, true);
			ElytraClient.features().setEnabled(Feature.INSTANT_STOP, true);
			config.setMultiplayerMode(MultiplayerMode.WHITELIST);
			config.setServers(List.of("mc.example.com", "192.168.1.5"));
		});
		for (String language : List.of("en_us", "zh_cn")) {
			setLanguage(context, language);
			screenshotAllOptions(context, language);
		}
		setLanguage(context, "en_us");
		context.runOnClient(client -> {
			for (Feature feature : Feature.values()) {
				config.setEnabled(feature, false);
			}
			config.setMultiplayerMode(SceneRules.DEFAULTS.multiplayerMode());
			config.setServers(SceneRules.DEFAULTS.servers());
		});
		context.setScreen(() -> null);
	}

	/**
	 * Clicks the mode button through every offered mode, in the button's order, and back to {@code start}. OneConfig
	 * mode is only offered while OneConfig is installed.
	 */
	private static void checkModeCycle(final ClientGameTestContext context, final ElytraConfig config,
			final List<ConfigMode> modes, final ConfigMode start) {
		double markerValue = MARKER_TUNING.valueAt(MARKER_TUNING.stepOf(MARKER_TUNING.defaultValue()) + 1);
		context.runOnClient(client -> {
			config.setEnabled(MARKER_FEATURE, true);
			config.set(MARKER_TUNING, markerValue);
		});

		int first = modes.indexOf(start);
		for (int i = 1; i <= modes.size(); i++) {
			ConfigMode expected = modes.get((first + i) % modes.size());
			clickWidget(context, widget -> widget instanceof CycleButton<?> cycle && cycle.getValue() instanceof ConfigMode);
			context.waitForScreen(ElytraConfigScreen.class);
			check(config.storedMode() == expected, "the mode button should switch to " + expected + ", was "
					+ config.storedMode());
			check(ElytraConfig.load(ElytraConfig.defaultPath()).storedMode() == expected,
					"the " + expected + " mode should be saved");
			checkSettingWidgets(context, expected);
			parkCursor(context);
			context.takeScreenshot("elytra-config-" + expected.name().toLowerCase(Locale.ROOT));
			TooltipChecks.checkScreen(context, "config-" + expected.name().toLowerCase(Locale.ROOT));

			ElytraValues applied = context.computeOnClient(client -> ElytraValues.copyOf(config.effective()));
			switch (expected) {
				case DISABLED -> check(applied.equals(ElytraValues.DISABLED),
						"disabled mode should apply the disabled values, was " + applied);
				case ONECONFIG -> {
					check(!applied.isEnabled(MARKER_FEATURE)
									&& applied.get(MARKER_TUNING) == MARKER_TUNING.defaultValue()
									&& applied.sceneRules() == null,
							"OneConfig mode should apply OneConfig's settings, which have no scene rules, was " + applied);
					checkOneConfigPage(context);
				}
				case CUSTOM -> check(applied.isEnabled(MARKER_FEATURE) && applied.get(MARKER_TUNING) == markerValue,
						"custom mode should apply the custom settings, was " + applied);
			}
		}

		context.runOnClient(client -> {
			config.setEnabled(MARKER_FEATURE, false);
			config.set(MARKER_TUNING, MARKER_TUNING.defaultValue());
		});
	}

	/** In OneConfig mode, the screen links to the mod's OneConfig page. */
	private static void checkOneConfigPage(final ClientGameTestContext context) {
		clickWidget(context, widget -> widget instanceof Button && hasKey(widget, SettingKeys.OPEN_ONECONFIG));
		context.waitFor(client -> client.gui.screen() != null && !(client.gui.screen() instanceof ElytraConfigScreen));
		context.waitTicks(20);
		context.takeScreenshot("elytra-oneconfig-page-1");
		double[] center = screenCenter(context);
		for (int page = 2; page <= ONECONFIG_PAGES + 1; page++) {
			context.getInput().setCursorPos(center[0], center[1]);
			context.getInput().scroll(-ONECONFIG_PAGE_SCROLL);
			context.waitTicks(20);
			context.takeScreenshot("elytra-oneconfig-page-" + page);
		}
		String screen = context.computeOnClient(client -> client.gui.screen().getClass().getName());
		LOGGER.info("Open in OneConfig shows {}", screen);
		context.setScreen(() -> new ElytraConfigScreen(null));
		// The option list positions its widgets while rendering, so let it render before clicking.
		context.waitTicks(2);
	}

	/** Shows the whole screen from top to bottom, one screenshot per page, then the server list screen. */
	private static void screenshotAllOptions(final ClientGameTestContext context, final String language) {
		// Recipe toasts would cover the top right corner.
		context.runOnClient(client -> client.gui.toastManager().clear());
		context.setScreen(() -> new ElytraConfigScreen(null));
		parkCursor(context);
		for (int page = 1; ; page++) {
			context.takeScreenshot("elytra-config-" + language + "-" + page);
			boolean scrolled = context.computeOnClient(client -> {
				AbstractScrollArea list = optionList(client);
				if (list.scrollAmount() >= list.maxScrollAmount()) {
					return false;
				}
				list.setScrollAmount(list.scrollAmount() + list.getHeight() - PAGE_OVERLAP);
				return true;
			});
			if (!scrolled) {
				break;
			}
			context.waitTick();
		}

		context.setScreen(() -> new ServerListScreen(new ElytraConfigScreen(null), ElytraClient.config()));
		parkCursor(context);
		context.takeScreenshot("elytra-server-list-" + language);
	}

	private static AbstractScrollArea optionList(final Minecraft client) {
		Screen screen = Objects.requireNonNull(client.gui.screen(), "no screen is open");
		return screen.children().stream()
				.filter(AbstractScrollArea.class::isInstance)
				.map(AbstractScrollArea.class::cast)
				.findFirst()
				.orElseThrow(() -> new AssertionError("the settings screen has no option list"));
	}

	/** The center of the window, in the cursor coordinates the test input uses. */
	private static double[] screenCenter(final ClientGameTestContext context) {
		return context.computeOnClient(client -> {
			Window window = client.getWindow();
			return new double[] {window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0};
		});
	}

	private static void setLanguage(final ClientGameTestContext context, final String code) {
		CompletableFuture<Void> reload = context.computeOnClient(client -> {
			client.getLanguageManager().setSelected(code);
			client.options.languageCode = code;
			return client.reloadResourcePacks();
		});
		context.waitFor(client -> reload.isDone() && client.gui.overlay() == null);
	}

	/** Clicks the first widget of the open screen that matches, with the real mouse. */
	private static void clickWidget(final ClientGameTestContext context, final Predicate<AbstractWidget> matches) {
		double[] position = context.computeOnClient(client -> {
			AbstractWidget widget = widgets(client).stream()
					.filter(matches)
					.findFirst()
					.orElseThrow(() -> new AssertionError("widget to click not found"));
			Window window = client.getWindow();
			double scale = window.getScreenWidth() / (double) window.getGuiScaledWidth();
			return new double[] {(widget.getX() + widget.getWidth() / 2.0) * scale,
					(widget.getY() + widget.getHeight() / 2.0) * scale};
		});
		context.getInput().setCursorPos(position[0], position[1]);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTick();
	}

	/** Moves the cursor into a corner, so that no tooltip covers the screenshot. */
	private static void parkCursor(final ClientGameTestContext context) {
		context.getInput().setCursorPos(0, 0);
		context.waitTicks(2);
	}

	/**
	 * Checks that every widget that edits a setting is there, that they can only be edited in custom mode, and that the
	 * toggles show the values that apply. OneConfig mode has no defaults, reset rules, or multiplayer rules, so their
	 * widgets are left out there.
	 */
	private static void checkSettingWidgets(final ClientGameTestContext context, final ConfigMode mode) {
		int expected = Feature.values().length + Tuning.values().length + OTHER_SETTING_WIDGETS
				+ (mode == ConfigMode.ONECONFIG ? 0 : SCENE_RULE_WIDGETS);
		boolean editable = mode == ConfigMode.CUSTOM;
		context.runOnClient(client -> {
			List<AbstractWidget> settings = widgets(client).stream()
					.filter(widget -> widget instanceof CycleButton<?> cycle
							&& (cycle.getValue() instanceof Boolean || cycle.getValue() instanceof MultiplayerMode)
							|| widget instanceof AbstractSliderButton
							|| widget instanceof Button && hasKey(widget, SettingKeys.EDIT_SERVERS))
					.toList();
			check(settings.size() == expected, "expected " + expected + " setting widgets in " + mode + " mode, found "
					+ settings.size() + ": " + widgets(client).stream()
							.map(widget -> widget.getClass().getSimpleName() + "[" + widget.getMessage().getString() + "]")
							.toList());
			check(settings.stream().allMatch(widget -> widget.active == editable), "settings should "
					+ (editable ? "be editable" : "be greyed out") + " in " + mode + " mode");

			ElytraValues applied = ElytraValues.copyOf(ElytraClient.config().effective());
			for (AbstractWidget widget : settings) {
				if (!(widget instanceof CycleButton<?> cycle && cycle.getValue() instanceof Boolean shown)) {
					continue;
				}
				Optional<String> caption = captionKey(widget);
				Optional<Boolean> value = caption.flatMap(key -> key.equals(SettingKeys.ENABLED)
						? Optional.of(applied.isEnabled())
						: Arrays.stream(Feature.values())
								.filter(feature -> feature.nameKey().equals(key))
								.findFirst()
								.map(applied::isEnabled));
				value.ifPresent(expectedValue -> check(shown == expectedValue, caption.get() + " should show "
						+ expectedValue + " in " + mode + " mode"));
			}
		});
	}

	/** The translation key of the caption of an option button, whose message is "caption: value". */
	private static Optional<String> captionKey(final AbstractWidget widget) {
		if (widget.getMessage().getContents() instanceof TranslatableContents contents
				&& contents.getKey().equals("options.generic_value")
				&& contents.getArgs().length > 0
				&& contents.getArgs()[0] instanceof Component caption
				&& caption.getContents() instanceof TranslatableContents captionContents) {
			return Optional.of(captionContents.getKey());
		}
		return Optional.empty();
	}

	/** Whether the widget's message is the translation of {@code key}. */
	private static boolean hasKey(final AbstractWidget widget, final String key) {
		return widget.getMessage().getContents() instanceof TranslatableContents contents && contents.getKey().equals(key);
	}

	private static List<AbstractWidget> widgets(final Minecraft client) {
		Screen screen = Objects.requireNonNull(client.gui.screen(), "no screen is open");
		List<AbstractWidget> widgets = new ArrayList<>();
		collect(screen.children(), widgets);
		return widgets;
	}

	private static void collect(final List<? extends GuiEventListener> listeners, final List<AbstractWidget> widgets) {
		for (GuiEventListener listener : listeners) {
			if (listener instanceof AbstractWidget widget) {
				widgets.add(widget);
			}
			if (listener instanceof ContainerEventHandler container) {
				collect(container.children(), widgets);
			}
		}
	}
}
