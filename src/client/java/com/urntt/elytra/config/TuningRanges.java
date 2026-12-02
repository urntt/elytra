package com.urntt.elytra.config;

/**
 * The ranges and slider steps of the numeric settings in {@link Tuning}. They are compile-time constants so that
 * OneConfig's slider annotations can use them; {@link Tuning} is the place that reads them everywhere else.
 */
public final class TuningRanges {
	public static final double FULLY_CONTROLLED_HORIZONTAL_SPEED_MIN = 0.05;
	public static final double FULLY_CONTROLLED_HORIZONTAL_SPEED_MAX = 5.0;
	public static final double FULLY_CONTROLLED_HORIZONTAL_SPEED_STEP = 0.05;

	public static final double FULLY_CONTROLLED_VERTICAL_SPEED_MIN = 0.05;
	public static final double FULLY_CONTROLLED_VERTICAL_SPEED_MAX = 3.0;
	public static final double FULLY_CONTROLLED_VERTICAL_SPEED_STEP = 0.05;

	public static final double PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_MIN = 0.0;
	public static final double PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_MAX = 0.5;
	public static final double PARTIALLY_CONTROLLED_HORIZONTAL_ACCELERATION_STEP = 0.01;

	public static final double PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_MIN = 0.0;
	public static final double PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_MAX = 0.5;
	public static final double PARTIALLY_CONTROLLED_ASCEND_ACCELERATION_STEP = 0.01;

	public static final double PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_MIN = 0.0;
	public static final double PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_MAX = 0.5;
	public static final double PARTIALLY_CONTROLLED_DESCEND_ACCELERATION_STEP = 0.01;

	public static final double PARTIALLY_CONTROLLED_DESCENT_SCALE_MIN = 0.0;
	public static final double PARTIALLY_CONTROLLED_DESCENT_SCALE_MAX = 2.0;
	public static final double PARTIALLY_CONTROLLED_DESCENT_SCALE_STEP = 0.05;

	public static final double PARTIALLY_CONTROLLED_ACCELERATION_SCALE_MIN = 0.0;
	public static final double PARTIALLY_CONTROLLED_ACCELERATION_SCALE_MAX = 3.0;
	public static final double PARTIALLY_CONTROLLED_ACCELERATION_SCALE_STEP = 0.05;

	public static final double PARTIALLY_CONTROLLED_MAX_SPEED_MIN = 0.5;
	public static final double PARTIALLY_CONTROLLED_MAX_SPEED_MAX = 10.0;
	public static final double PARTIALLY_CONTROLLED_MAX_SPEED_STEP = 0.1;

	public static final double ELYTRA_REPLACE_MIN_DURABILITY_MIN = 1;
	public static final double ELYTRA_REPLACE_MIN_DURABILITY_MAX = 100;
	public static final double ELYTRA_REPLACE_MIN_DURABILITY_STEP = 1;

	public static final double ELYTRA_BOOST_DURATION_MIN = 1;
	public static final double ELYTRA_BOOST_DURATION_MAX = 200;
	public static final double ELYTRA_BOOST_DURATION_STEP = 1;

	private TuningRanges() {
	}
}
