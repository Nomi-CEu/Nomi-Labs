package com.nomiceu.nomilabs.mixin.gregtech;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.nomiceu.nomilabs.gregtech.mixinhelper.IRefreshBeforeConsumption;
import com.nomiceu.nomilabs.gregtech.mixinhelper.RefreshTimeWidget;
import com.nomiceu.nomilabs.gregtech.mixinhelper.StockingRefreshHelper;

import appeng.api.storage.data.IAEFluidStack;
import appeng.api.storage.data.IItemList;
import appeng.fluids.util.FluidSorters;
import gregtech.api.gui.ModularUI;
import gregtech.common.metatileentities.multi.multiblockpart.appeng.MetaTileEntityMEInputHatch;
import gregtech.common.metatileentities.multi.multiblockpart.appeng.MetaTileEntityMEStockingHatch;

/**
 * Fixes Duplication Glitches.
 * Implements <a href="https://github.com/GregTechCEu/GregTech/pull/2921">GT #2921</a>
 * Allows configuring the auto-pull refresh time. Improves the performance of refreshing.
 */
@Mixin(value = MetaTileEntityMEStockingHatch.class, remap = false)
public abstract class MetaTileEntityMEStockingHatchMixin extends MetaTileEntityMEInputHatch
                                                         implements IRefreshBeforeConsumption {

    @Shadow
    @Final
    private static int CONFIG_SIZE;

    @Shadow
    private boolean autoPull;

    @Shadow
    protected abstract void clearInventory(int startIndex);

    @Shadow
    protected abstract void refreshList();

    @Unique
    private int labs$refreshTime = StockingRefreshHelper.DEFAULT_REFRESH_TIME;

    /**
     * Default Ignored Constructor
     */
    private MetaTileEntityMEStockingHatchMixin(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
    }

    @Redirect(method = "refreshList",
              at = @At(value = "INVOKE", target = "Lappeng/api/storage/data/IItemList;iterator()Ljava/util/Iterator;"),
              require = 1)
    private Iterator<IAEFluidStack> sortItemList(IItemList<IAEFluidStack> instance) {
        Comparator<IAEFluidStack> c = FluidSorters.CONFIG_BASED_SORT_BY_SIZE;
        List<IAEFluidStack> fluids = new ArrayList<>();

        for (IAEFluidStack stack : instance) {
            fluids.add(stack);
        }
        fluids.sort(c);
        return fluids.iterator();
    }

    @Inject(method = "update",
            at = @At(value = "INVOKE",
                     target = "Lgregtech/common/metatileentities/multi/multiblockpart/appeng/MetaTileEntityMEInputHatch;update()V",
                     shift = At.Shift.AFTER),
            require = 1,
            cancellable = true)
    private void checkAe2Disconnect(CallbackInfo ci) {
        if (!getWorld().isRemote && isWorkingEnabled() && !updateMEStatus()) {
            // If Disconnected from ME
            // Don't use Clear Inventory, Config Slots should not change
            // Unless is Auto Pull
            if (autoPull) clearInventory(0);
            else {
                for (int i = 0; i < CONFIG_SIZE; i++) {
                    getAEFluidHandler().getInventory()[i].setStack(null);
                }
            }
            ci.cancel();
        }
    }

    @ModifyConstant(method = "update", constant = @Constant(longValue = 100), require = 1)
    private long useRefreshTime(long original) {
        return getController() == null ? original : labs$refreshTime;
    }

    /**
     * Skips the sync after refreshing, as refreshing already updates the stacks.
     */
    @Redirect(method = "update",
              at = @At(value = "INVOKE",
                       target = "Lgregtech/common/metatileentities/multi/multiblockpart/appeng/MetaTileEntityMEStockingHatch;syncME()V"),
              require = 1)
    private void skipRedundantSync(MetaTileEntityMEStockingHatch instance) {}

    @Inject(method = "createUITemplate", at = @At("RETURN"), require = 1)
    private void addRefreshTimeWidget(CallbackInfoReturnable<ModularUI.Builder> cir) {
        cir.getReturnValue().widget(new RefreshTimeWidget(() -> labs$refreshTime, time -> {
            labs$refreshTime = time;
            markDirty();
        }));
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"), require = 1)
    private void saveRefreshTime(CallbackInfoReturnable<NBTTagCompound> cir) {
        StockingRefreshHelper.write(cir.getReturnValue(), labs$refreshTime);
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"), require = 1)
    private void loadRefreshTime(NBTTagCompound data, CallbackInfo ci) {
        labs$refreshTime = StockingRefreshHelper.read(data, labs$refreshTime);
    }

    @Inject(method = "writeConfigToTag", at = @At("RETURN"), require = 1)
    private void copyRefreshTime(CallbackInfoReturnable<NBTTagCompound> cir) {
        StockingRefreshHelper.write(cir.getReturnValue(), labs$refreshTime);
    }

    @Inject(method = "readConfigFromTag", at = @At("HEAD"), require = 1)
    private void pasteRefreshTime(NBTTagCompound tag, CallbackInfo ci) {
        labs$refreshTime = StockingRefreshHelper.read(tag, labs$refreshTime);
    }

    @Unique
    @Override
    public void labs$refreshBeforeConsumption() {
        if (isWorkingEnabled() && updateMEStatus()) {
            if (autoPull) refreshList();
            syncME();
        }
    }
}
