package com.finchy.pipeorgans.compat;

import net.fabricmc.loader.api.FabricLoader;

public class ModCompat {
    public static final boolean CREATE_CONNECTED =
            FabricLoader.getInstance().isModLoaded("create_connected");
}
