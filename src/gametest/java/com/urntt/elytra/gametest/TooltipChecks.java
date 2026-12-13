package com.urntt.elytra.gametest;

import static com.urntt.elytra.gametest.GameTestSupport.LOGGER;
import static com.urntt.elytra.gametest.GameTestSupport.check;

import com.mojang.blaze3d.platform.Window;
import com.urntt.elytra.gametest.mixin.AbstractWidgetAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/**
 * Checks where vanilla draws the tooltip of every widget on the open screen. The test window is 854 x 480, the
 * smallest the game allows, so the GUI is 240 pixels high: a tooltip too long to fit below a widget near the top is
 * drawn above the cursor instead and runs off the top of the screen. The checks run in English, which is usually the
 * longest language.
 */
@SuppressWarnings("UnstableApiUsage")
final class TooltipChecks {
	/** The GUI height of the smallest window, 854 x 480, at the automatic GUI scale. */
	private static final int SMALLEST_GUI_HEIGHT = 240;
	/** The language the tooltips are checked in. */
	private static final String LANGUAGE = "en_us";
	/** Ticks to wait for a hovered widget's tooltip. */
	private static final int TOOLTIP_TIMEOUT_TICKS = 20;
	/** Tooltips with at least this many lines are kept as screenshots, for a human look. */
	private static final int SCREENSHOT_LINES = 8;

	private TooltipChecks() {
	}

	/**
	 * Hovers every widget of the open screen that has a tooltip with the real mouse, scrolling the rows of its lists
	 * into view, and checks that vanilla draws that widget's tooltip, and that it fits on the screen. Scrolls the lists
	 * back to the top afterwards.
	 *
	 * @param name names the screen in the log and in screenshot names
	 */
	static void checkScreen(final ClientGameTestContext context, final String name) {
		context.runOnClient(client -> {
			check(client.getWindow().getGuiScaledHeight() == SMALLEST_GUI_HEIGHT, "tooltips should be checked in the "
					+ "smallest GUI, " + SMALLEST_GUI_HEIGHT + " pixels high, was " + client.getWindow().getGuiScaledHeight());
			check(LANGUAGE.equals(client.options.languageCode), "tooltips should be checked in " + LANGUAGE + ", was "
					+ client.options.languageCode);
		});

		int checked = 0;
		for (AbstractWidget widget : context.computeOnClient(client -> withTooltip(outsideLists(screen(client))))) {
			checkTooltip(context, name, widget, checked++);
		}
		List<ContainerObjectSelectionList<?>> lists = context.computeOnClient(client -> lists(screen(client)));
		for (ContainerObjectSelectionList<?> list : lists) {
			int rows = context.computeOnClient(client -> list.children().size());
			for (int row = 0; row < rows; row++) {
				int index = row;
				List<AbstractWidget> widgets = context.computeOnClient(client -> {
					ContainerObjectSelectionList.Entry<?> entry = list.children().get(index);
					List<AbstractWidget> found = new ArrayList<>();
					collect(entry.children(), found);
					return withTooltip(found);
				});
				if (widgets.isEmpty()) {
					continue;
				}
				scrollIntoView(context, list, index);
				for (AbstractWidget widget : widgets) {
					checkTooltip(context, name, widget, checked++);
				}
			}
			context.runOnClient(client -> list.setScrollAmount(0));
		}
		context.waitTicks(2);
		check(checked > 0, "no widget with a tooltip found on " + name);
		LOGGER.info("Checked the tooltips of {} widgets on {}", checked, name);
	}

	/**
	 * Scrolls the list so that the row is fully visible. The list positions its rows on every scroll, but their widgets
	 * only while it renders them, so wait for that.
	 */
	private static void scrollIntoView(final ClientGameTestContext context, final ContainerObjectSelectionList<?> list,
			final int index) {
		boolean scrolled = context.computeOnClient(client -> {
			ContainerObjectSelectionList.Entry<?> entry = list.children().get(index);
			if (entry.getY() >= list.getY() && entry.getY() + entry.getHeight() <= list.getBottom()) {
				return false;
			}
			list.setScrollAmount(list.scrollAmount() + entry.getY() - list.getY());
			return true;
		});
		if (scrolled) {
			context.waitTicks(2);
		}
		context.runOnClient(client -> {
			ContainerObjectSelectionList.Entry<?> entry = list.children().get(index);
			check(entry.getY() >= list.getY() && entry.getY() + entry.getHeight() <= list.getBottom(),
					"row " + index + " could not be scrolled into view");
		});
	}

	private static void checkTooltip(final ClientGameTestContext context, final String name,
			final AbstractWidget widget, final int number) {
		double[] position = context.computeOnClient(client -> {
			Window window = client.getWindow();
			double scale = window.getScreenWidth() / (double) window.getGuiScaledWidth();
			return new double[] {(widget.getX() + widget.getWidth() / 2.0) * scale,
					(widget.getY() + widget.getHeight() / 2.0) * scale};
		});
		context.getInput().setCursorPos(position[0], position[1]);
		context.runOnClient(client -> TooltipRecorder.clear());

		String label = context.computeOnClient(client -> widget.getMessage().getString());
		TooltipRecorder.Frame frame = null;
		for (int tick = 0; frame == null; tick++) {
			check(tick < TOOLTIP_TIMEOUT_TICKS, "no tooltip was drawn for " + label + " on " + name);
			context.waitTick();
			frame = context.computeOnClient(client -> TooltipRecorder.last());
		}
		int expectedLines = context.computeOnClient(client -> tooltip(widget).toCharSequence(client).size());
		LOGGER.info("Tooltip of {} on {}: {} lines, {}", label, name, frame.lines(), frame);
		check(frame.lines() == expectedLines, "the tooltip drawn while hovering " + label + " on " + name + " has "
				+ frame.lines() + " lines, but its own tooltip has " + expectedLines);
		check(frame.fitsOnScreen(), "the tooltip of " + label + " on " + name + " does not fit on the screen: " + frame);
		if (frame.lines() >= SCREENSHOT_LINES) {
			context.takeScreenshot("elytra-tooltip-" + name + "-" + number);
		}
	}

	private static Tooltip tooltip(final AbstractWidget widget) {
		return Objects.requireNonNull(((AbstractWidgetAccessor) widget).elytraGametest$tooltip().get(),
				"the widget has no tooltip");
	}

	private static List<AbstractWidget> withTooltip(final List<AbstractWidget> widgets) {
		return widgets.stream()
				.filter(widget -> ((AbstractWidgetAccessor) widget).elytraGametest$tooltip().get() != null)
				.toList();
	}

	private static Screen screen(final Minecraft client) {
		return Objects.requireNonNull(client.gui.screen(), "no screen is open");
	}

	/** The screen's widgets that are not in a list, such as the buttons at the bottom. */
	private static List<AbstractWidget> outsideLists(final Screen screen) {
		List<AbstractWidget> widgets = new ArrayList<>();
		collectOutsideLists(screen.children(), widgets);
		return widgets;
	}

	private static void collectOutsideLists(final List<? extends GuiEventListener> listeners,
			final List<AbstractWidget> widgets) {
		for (GuiEventListener listener : listeners) {
			if (listener instanceof ContainerObjectSelectionList<?>) {
				continue;
			}
			if (listener instanceof AbstractWidget widget) {
				widgets.add(widget);
			}
			if (listener instanceof ContainerEventHandler container) {
				collectOutsideLists(container.children(), widgets);
			}
		}
	}

	private static List<ContainerObjectSelectionList<?>> lists(final Screen screen) {
		List<ContainerObjectSelectionList<?>> lists = new ArrayList<>();
		collectLists(screen.children(), lists);
		return lists;
	}

	private static void collectLists(final List<? extends GuiEventListener> listeners,
			final List<ContainerObjectSelectionList<?>> lists) {
		for (GuiEventListener listener : listeners) {
			if (listener instanceof ContainerObjectSelectionList<?> list) {
				lists.add(list);
			} else if (listener instanceof ContainerEventHandler container) {
				collectLists(container.children(), lists);
			}
		}
	}

	private static void collect(final @Nullable List<? extends GuiEventListener> listeners,
			final List<AbstractWidget> widgets) {
		if (listeners == null) {
			return;
		}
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
