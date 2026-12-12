package com.missileengineering.core;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Configuration file: config/missileengineering-common.toml
 *
 * Every limit has its own "enabled" switch. Set enabled = false and the limit
 * is completely removed (for servers that have enough power).
 */
public final class MissileConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final Limit MAX_MISSILE_LENGTH = Limit.define(BUILDER, "maxMissileLength",
            "Maximum missile length in metres.", 30.0, 0.5, 1_000_000.0);
    public static final Limit MAX_MISSILE_DIAMETER = Limit.define(BUILDER, "maxMissileDiameter",
            "Maximum missile diameter in metres.", 3.0, 0.05, 1_000_000.0);
    public static final Limit MAX_COMPONENT_COUNT = Limit.define(BUILDER, "maxComponentCount",
            "Maximum number of parts in one missile design.", 64, 1, 1_000_000.0);
    public static final Limit MAX_ACTIVE_MISSILES = Limit.define(BUILDER, "maxActiveMissiles",
            "Maximum number of missiles flying at the same time.", 32, 1, 1_000_000.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private MissileConfig() {
    }

    /** One limit = an on/off switch plus a maximum value. */
    public static final class Limit {
        private final ModConfigSpec.BooleanValue enabled;
        private final ModConfigSpec.DoubleValue max;

        private Limit(ModConfigSpec.BooleanValue enabled, ModConfigSpec.DoubleValue max) {
            this.enabled = enabled;
            this.max = max;
        }

        static Limit define(ModConfigSpec.Builder builder, String name, String comment,
                            double defaultMax, double min, double top) {
            builder.comment(comment).push(name);
            ModConfigSpec.BooleanValue enabled = builder
                    .comment("Set to false to remove this limit completely.")
                    .define("enabled", true);
            ModConfigSpec.DoubleValue max = builder
                    .comment("Maximum value while the limit is enabled.")
                    .defineInRange("max", defaultMax, min, top);
            builder.pop();
            return new Limit(enabled, max);
        }

        public boolean isEnabled() {
            return enabled.get();
        }

        public double max() {
            return max.get();
        }

        /** True if the value is allowed (always true when the limit is switched off). */
        public boolean allows(double value) {
            return !enabled.get() || value <= max.get();
        }
    }
}
