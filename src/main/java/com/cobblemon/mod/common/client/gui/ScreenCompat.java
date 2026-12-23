/*
 * Copyright (C) 2023 Cobblemon Contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.cobblemon.mod.common.client.gui;

import net.minecraft.client.Minecraft;

/**
 * Closes the current screen. 26.x declares Gui#setScreen non-null, so Kotlin will not take null for it; Java callers
 * are not checked this way, and null still closes the screen as it did in 1.21.1.
 */
public final class ScreenCompat {
    private ScreenCompat() {}

    public static void clearScreen(Minecraft minecraft) {
        minecraft.getGui().setScreen(null);
    }
}
