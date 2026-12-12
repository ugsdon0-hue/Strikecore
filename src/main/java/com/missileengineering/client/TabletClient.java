package com.missileengineering.client;

import com.missileengineering.client.screen.TabletScreen;
import net.minecraft.client.Minecraft;

/** Client-only helper. Never call this from server code. */
public final class TabletClient {
    private TabletClient() {
    }

    public static void openTablet() {
        Minecraft.getInstance().setScreen(new TabletScreen());
    }
}
