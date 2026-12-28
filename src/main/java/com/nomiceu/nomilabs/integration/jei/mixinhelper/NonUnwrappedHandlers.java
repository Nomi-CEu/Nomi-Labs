package com.nomiceu.nomilabs.integration.jei.mixinhelper;

import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.fml.common.Loader;

import com.nomiceu.nomilabs.LabsValues;
import com.nomiceu.nomilabs.NomiLabs;

/**
 * Registrar for handlers for which to not unwrap the BookmarkItem,
 * such that we can preserve the amount.
 */
public class NonUnwrappedHandlers {

    private static final Set<Class<?>> nonUnwrappedHandlers;

    static {
        nonUnwrappedHandlers = new HashSet<>();

        registerHandler("gregtech.integration.jei.utils.ModularUIGuiHandler", true);
        registerHandler("appeng.client.gui.AEGuiHandler", Loader.isModLoaded(LabsValues.AE2_MODID));
    }

    public static Set<Class<?>> getNonUnwrappedHandlers() {
        return nonUnwrappedHandlers;
    }

    /**
     * Registers a class of handler for which to not unwrap the BookmarkItem.
     * 
     * @param className The binary name of the class, as used in Class.forName()
     * @param condition Condition of whether to register or not. Used as a mod loaded checker.
     */
    public static void registerHandler(String className, boolean condition) {
        if (!condition) return;

        try {
            nonUnwrappedHandlers.add(Class.forName(className));
        } catch (ClassNotFoundException e) {
            NomiLabs.LOGGER.throwing(e);
        }
    }
}
