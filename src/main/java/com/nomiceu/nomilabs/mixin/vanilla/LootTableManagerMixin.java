package com.nomiceu.nomilabs.mixin.vanilla;

import net.minecraft.world.storage.loot.LootTableManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cleanroommc.groovyscript.compat.vanilla.VanillaModule;

/**
 * Implements <a href="https://github.com/CleanroomMC/GroovyScript/pull/395">GrS #395</a>.
 * Should be removed if that PR is merged and a release is made.
 */
@Mixin(LootTableManager.class)
public class LootTableManagerMixin {

    // We inject at HEAD instead of like GrS at the tail because we need to make sure we are called before GrS
    // The invalidation of the GrS compat map can also happen at any time in this function
    @Inject(method = "reloadLootTables", at = @At("HEAD"))
    private void invalidateGrsMap(CallbackInfo ci) {
        VanillaModule.INSTANCE.loot.tables.clear();
    }
}
