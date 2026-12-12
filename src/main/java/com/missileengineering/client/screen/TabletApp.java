package com.missileengineering.client.screen;

import com.missileengineering.MissileEngineering;
import net.minecraft.network.chat.Component;

/** The nine apps of the tablet, in menu order. "stage" = development stage that will build it. */
public enum TabletApp {
    DESIGNER("designer", 2),
    TARGETS("targets", 4),
    LAUNCH("launch", 6),
    TRACKING("tracking", 7),
    MAP("map", 7),
    DATABASE("database", 7),
    TELEMETRY("telemetry", 7),
    PARTS("parts", 1),
    DIAGNOSTICS("diagnostics", 1);

    private final String key;
    private final int stage;

    TabletApp(String key, int stage) {
        this.key = key;
        this.stage = stage;
    }

    public int stage() {
        return stage;
    }

    public Component title() {
        return Component.translatable("tablet." + MissileEngineering.MODID + ".app." + key);
    }

    public Component description() {
        return Component.translatable("tablet." + MissileEngineering.MODID + ".app." + key + ".desc");
    }
}
