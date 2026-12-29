package com.nomiceu.nomilabs.gregtech.mixinhelper;

import net.minecraft.nbt.NBTTagCompound;

public class StockingRefreshHelper {

    public static final int DEFAULT_REFRESH_TIME = 100;
    private static final String REFRESH_TIME_KEY = "refreshTime";

    public static void write(NBTTagCompound tag, int refreshTime) {
        tag.setInteger(REFRESH_TIME_KEY, refreshTime);
    }

    public static int read(NBTTagCompound tag, int current) {
        return tag.hasKey(REFRESH_TIME_KEY) ? Math.max(1, tag.getInteger(REFRESH_TIME_KEY)) : current;
    }
}
