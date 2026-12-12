package com.missileengineering.part;

import com.mojang.serialization.Codec;
import com.missileengineering.MissileEngineering;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** The kinds of parts a missile can be built from. */
public enum PartCategory implements StringRepresentable {
    TARGETING_SYSTEM,
    GUIDANCE_COMPUTER,
    NAVIGATION_COMPUTER,
    SENSOR,
    FUEL_TANK,
    ENGINE,
    THRUSTER,
    BOOSTER_STAGE,
    WARHEAD,
    DETONATOR,
    STABILIZER,
    FIN,
    COUNTERMEASURE,
    OTHER;

    public static final Codec<PartCategory> CODEC = StringRepresentable.fromEnum(PartCategory::values);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("part_category." + MissileEngineering.MODID + "." + getSerializedName());
    }
}
