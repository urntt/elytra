package com.urntt.elytra.config;

import com.urntt.elytra.Feature;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The numeric settings, with their defaults and the ranges the configuration screen offers. Velocities are in blocks
 * per tick, accelerations in blocks per tick added each tick, as the game itself measures them.
 */
public enum Tuning {
	FULLY_CONTROLLED_HORIZONTAL_SPEED(SettingKeys.FULLY_CONTROLLED_HORIZONTAL_SPEED, Feature.FULLY_CONTROLLED,
			Unit.BLOCKS_PER_TICK, 1.0, TuningRanges.FULLY_CONTROLLED_HORIZONTAL_SPEED_MIN,
			TuningRanges.FULLY_CONTROLLED_HORIZONTAL_SPEED_MAX, TuningRanges.FULLY_CONTROLLED_HORIZONTAL_SPEED_STEP),
	FULLY_CONTROLLED_VERTICAL_SPEED(SettingKeys.FULLY_CONTROLLED_VERTICAL_SPEED, Feature.FULLY_CONTROLLED,
			Unit.BLOCKS_PER_TICK, 0.5, TuningRanges.FULLY_CONTROLLED_VERTICAL_SPEED_MIN,
			TuningRanges.FULLY_CONTROLLED_VERTICAL_SPEED_MAX, TuningRanges.FULLY_CONTROLLED_VERTICAL_SPEED_STEP),
	PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION(SettingKeys.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION,
			Feature.PARTIALLY_CONTROLLED, Unit.BLOCKS_PER_TICK_PER_TICK, 0.05,
			TuningRanges.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_MIN,
			TuningRanges.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_MAX,
			TuningRanges.PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_STEP),
	PARTIALLY_CONTROLLED_ASCEND_ACCELERATION(SettingKeys.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION,
			Feature.PARTIALLY_CONTROLLED, Unit.BLOCKS_PER_TICK_PER_TICK, 0.08,
			TuningRanges.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_MIN,
			TuningRanges.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_MAX,
			TuningRanges.PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_STEP),
	PARTIALLY_CONTROLLED_DESCEND_ACCELERATION(SettingKeys.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION,
			Feature.PARTIALLY_CONTROLLED, Unit.BLOCKS_PER_TICK_PER_TICK, 0.04,
			TuningRanges.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_MIN,
			TuningRanges.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_MAX,
			TuningRanges.PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_STEP),
	/** Multiplier of the gravity that pulls a glide down. */
	PARTIALLY_CONTROLLED_DESCENT_SCALE(SettingKeys.PARTIALLY_CONTROLLED_DESCENT_SCALE, Feature.PARTIALLY_CONTROLLED,
			Unit.PERCENT, 1.0, TuningRanges.PARTIALLY_CONTROLLED_DESCENT_SCALE_MIN,
			TuningRanges.PARTIALLY_CONTROLLED_DESCENT_SCALE_MAX, TuningRanges.PARTIALLY_CONTROLLED_DESCENT_SCALE_STEP),
	/** Multiplier of the speed a glide gains by turning height into forward speed. */
	PARTIALLY_CONTROLLED_ACCELERATION_SCALE(SettingKeys.PARTIALLY_CONTROLLED_ACCELERATION_SCALE,
			Feature.PARTIALLY_CONTROLLED, Unit.PERCENT, 1.0, TuningRanges.PARTIALLY_CONTROLLED_ACCELERATION_SCALE_MIN,
			TuningRanges.PARTIALLY_CONTROLLED_ACCELERATION_SCALE_MAX,
			TuningRanges.PARTIALLY_CONTROLLED_ACCELERATION_SCALE_STEP),
	PARTIALLY_CONTROLLED_MAX_SPEED(SettingKeys.PARTIALLY_CONTROLLED_MAX_SPEED, Feature.PARTIALLY_CONTROLLED,
			Unit.BLOCKS_PER_TICK, 3.0, TuningRanges.PARTIALLY_CONTROLLED_MAX_SPEED_MIN,
			TuningRanges.PARTIALLY_CONTROLLED_MAX_SPEED_MAX, TuningRanges.PARTIALLY_CONTROLLED_MAX_SPEED_STEP),
	ELYTRA_REPLACE_MIN_DURABILITY(SettingKeys.ELYTRA_REPLACE_MIN_DURABILITY, Feature.ELYTRA_REPLACE, Unit.DURABILITY, 1,
			TuningRanges.ELYTRA_REPLACE_MIN_DURABILITY_MIN, TuningRanges.ELYTRA_REPLACE_MIN_DURABILITY_MAX,
			TuningRanges.ELYTRA_REPLACE_MIN_DURABILITY_STEP),
	ELYTRA_BOOST_DURATION(SettingKeys.ELYTRA_BOOST_DURATION, Feature.ELYTRA_BOOST, Unit.TICKS, 20,
			TuningRanges.ELYTRA_BOOST_DURATION_MIN, TuningRanges.ELYTRA_BOOST_DURATION_MAX,
			TuningRanges.ELYTRA_BOOST_DURATION_STEP);

	public enum Unit {
		BLOCKS_PER_TICK,
		BLOCKS_PER_TICK_PER_TICK,
		PERCENT,
		DURABILITY,
		TICKS;

		/** Formats a value for a slider label. Tooltips explain the units that the label leaves out to stay short. */
		public Component format(final double value) {
			return switch (this) {
				case BLOCKS_PER_TICK, BLOCKS_PER_TICK_PER_TICK -> Component.literal("%.2f".formatted(value));
				case PERCENT -> Component.translatable("options.elytra.unit.percent", Math.round(value * 100.0));
				case DURABILITY -> Component.literal(Long.toString(Math.round(value)));
				case TICKS -> Component.translatable("options.elytra.unit.ticks", Math.round(value));
			};
		}
	}

	/** All ranges and steps are multiples of 0.01, so six decimals represent every value exactly. */
	private static final double VALUE_PRECISION = 1.0E6;

	private final String id;
	private final String captionKey;
	private final Feature feature;
	private final Unit unit;
	private final double defaultValue;
	private final double min;
	private final double max;
	private final double step;

	Tuning(final String captionKey, final Feature feature, final Unit unit, final double defaultValue, final double min,
			final double max, final double step) {
		this.id = captionKey.substring(SettingKeys.TUNING_PREFIX.length());
		this.captionKey = captionKey;
		this.feature = feature;
		this.unit = unit;
		this.defaultValue = defaultValue;
		this.min = min;
		this.max = max;
		this.step = step;
	}

	/** The name used in the configuration file: the last part of the caption key. */
	public String id() {
		return this.id;
	}

	/** The feature this setting belongs to. */
	public Feature feature() {
		return this.feature;
	}

	public double defaultValue() {
		return this.defaultValue;
	}

	/** Number of slider steps above the minimum. */
	public int steps() {
		return (int) Math.round((this.max - this.min) / this.step);
	}

	public double valueAt(final int step) {
		double value = this.min + Mth.clamp(step, 0, this.steps()) * this.step;
		// Drop floating-point noise such as 1.0000000000000002, so values stay readable in the config file.
		return Math.round(value * VALUE_PRECISION) / VALUE_PRECISION;
	}

	public int stepOf(final double value) {
		return Mth.clamp((int) Math.round((value - this.min) / this.step), 0, this.steps());
	}

	/** Rounds {@code value} to the nearest value the setting accepts. */
	public double normalize(final double value) {
		return Double.isFinite(value) ? this.valueAt(this.stepOf(value)) : this.defaultValue;
	}

	/** Translation key of the setting's caption; adding {@link SettingKeys#DESCRIPTION} gives its description. */
	public String captionKey() {
		return this.captionKey;
	}

	public Unit unit() {
		return this.unit;
	}

	public Component formatValue(final double value) {
		return this.unit.format(value);
	}
}
