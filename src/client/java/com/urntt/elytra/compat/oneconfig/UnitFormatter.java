package com.urntt.elytra.compat.oneconfig;

import com.urntt.elytra.config.Tuning;
import org.polyfrost.oneconfig.api.config.v1.ValueFormatter;

/**
 * Shows a slider's value in OneConfig the way the mod's own screen shows it. OneConfig creates the formatter named in
 * a slider annotation through its no-argument constructor, so there is one subclass per unit.
 */
public abstract class UnitFormatter implements ValueFormatter {
	private final Tuning.Unit unit;

	UnitFormatter(final Tuning.Unit unit) {
		this.unit = unit;
	}

	@Override
	public String format(final Number value) {
		return this.unit.format(value.doubleValue()).getString();
	}

	public static final class BlocksPerTick extends UnitFormatter {
		public BlocksPerTick() {
			super(Tuning.Unit.BLOCKS_PER_TICK);
		}
	}

	public static final class BlocksPerTickPerTick extends UnitFormatter {
		public BlocksPerTickPerTick() {
			super(Tuning.Unit.BLOCKS_PER_TICK_PER_TICK);
		}
	}

	public static final class Percent extends UnitFormatter {
		public Percent() {
			super(Tuning.Unit.PERCENT);
		}
	}

	public static final class Durability extends UnitFormatter {
		public Durability() {
			super(Tuning.Unit.DURABILITY);
		}
	}

	public static final class Ticks extends UnitFormatter {
		public Ticks() {
			super(Tuning.Unit.TICKS);
		}
	}
}
