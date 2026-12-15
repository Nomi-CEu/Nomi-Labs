package com.nomiceu.nomilabs.mixin.ae2;

import java.util.concurrent.Future;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.nomiceu.nomilabs.NomiLabs;
import com.nomiceu.nomilabs.integration.ae2.LabsMaxCraftSearch;
import com.nomiceu.nomilabs.integration.ae2.MaxCraftContainer;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingGrid;
import appeng.api.networking.crafting.ICraftingJob;
import appeng.api.networking.security.IActionHost;
import appeng.api.storage.data.IAEItemStack;
import appeng.container.AEBaseContainer;
import appeng.container.guisync.GuiSync;
import appeng.container.implementations.ContainerCraftAmount;
import appeng.me.helpers.MachineSource;

/**
 * Finds the max craftable amount, for Max Craft.
 * <p>
 * Uses a machine source, as AE2 recalculates failed player jobs, which is extremely slow for huge amounts.
 */
@Mixin(value = ContainerCraftAmount.class, remap = false)
public abstract class ContainerCraftAmountMixin extends AEBaseContainer implements MaxCraftContainer {

    @Unique
    private static final int LABS$RESULT_SYNC_ID = 0;

    @Unique
    private static final int LABS$ID_SYNC_ID = 1;

    // Longs, as ints are synced as shorts
    @Unique
    @GuiSync(LABS$RESULT_SYNC_ID)
    public long labs$maxCraftResult = 0L;

    @Unique
    @GuiSync(LABS$ID_SYNC_ID)
    public long labs$maxCraftId = 0L;

    @Unique
    private LabsMaxCraftSearch labs$maxCraftSearch = null;

    /**
     * Mandatory Ignored Constructor
     */
    private ContainerCraftAmountMixin(InventoryPlayer ip, Object anchor) {
        super(ip, anchor);
    }

    @Shadow
    public abstract IAEItemStack getItemToCraft();

    @Shadow
    public abstract IGrid getGrid();

    @Shadow
    public abstract World getWorld();

    @Inject(method = "detectAndSendChanges", at = @At("HEAD"), remap = true)
    private void tickMaxCraftSearch(CallbackInfo ci) {
        if (labs$maxCraftSearch == null) return;

        try {
            // Network can be lost, e.g. wireless terminal out of range
            if (!labs$hasGrid()) {
                labs$cancelMaxCraft();
                labs$finishMaxCraft(0);
                return;
            }

            if (!labs$maxCraftSearch.tick()) return;
            labs$finishMaxCraft(labs$maxCraftSearch.getResult());
        } catch (RuntimeException e) {
            NomiLabs.LOGGER.error("[Max Craft] Failed to find the max craftable amount!", e);
            labs$cancelMaxCraft();
            labs$finishMaxCraft(0);
        }
    }

    @Unique
    @Override
    public void labs$startMaxCraft() {
        if (labs$maxCraftSearch != null) return;

        if (getItemToCraft() == null || !labs$hasGrid()) {
            labs$finishMaxCraft(0);
            return;
        }

        long maxBytes = labs$largestCpuStorage();
        // AE2 can overflow the bytes for huge amounts
        labs$maxCraftSearch = new LabsMaxCraftSearch(this::labs$startJob,
                job -> !job.isSimulation() && job.getByteTotal() >= 0 && job.getByteTotal() <= maxBytes);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        labs$cancelMaxCraft();
    }

    @Unique
    @Override
    public long labs$getMaxCraftResult() {
        return labs$maxCraftResult;
    }

    @Unique
    @Override
    public long labs$getMaxCraftId() {
        return labs$maxCraftId;
    }

    @Unique
    private boolean labs$hasGrid() {
        if (!(getTarget() instanceof IActionHost host)) return false;

        IGridNode node = host.getActionableNode();
        return node != null && node.getGrid() != null;
    }

    @Unique
    private long labs$largestCpuStorage() {
        ICraftingGrid craftingGrid = getGrid().getCache(ICraftingGrid.class);
        return craftingGrid.getCpus().stream()
                .mapToLong(ICraftingCPU::getAvailableStorage)
                .max()
                .orElse(Long.MAX_VALUE);
    }

    @Unique
    private Future<ICraftingJob> labs$startJob(int amount) {
        // Copy, as AE2 changes the stack size
        IAEItemStack toCraft = getItemToCraft().copy();
        toCraft.setStackSize(amount);

        IGrid grid = getGrid();
        ICraftingGrid craftingGrid = grid.getCache(ICraftingGrid.class);
        return craftingGrid.beginCraftingJob(getWorld(), grid, new MachineSource((IActionHost) getTarget()), toCraft,
                null);
    }

    @Unique
    private void labs$cancelMaxCraft() {
        if (labs$maxCraftSearch == null) return;

        labs$maxCraftSearch.cancel();
        labs$maxCraftSearch = null;
    }

    @Unique
    private void labs$finishMaxCraft(long result) {
        labs$maxCraftSearch = null;
        labs$maxCraftResult = result;
        labs$maxCraftId++;
    }
}
