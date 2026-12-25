package com.nomiceu.nomilabs.integration.ae2;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.IntFunction;
import java.util.function.Predicate;

import com.nomiceu.nomilabs.NomiLabs;

import appeng.api.networking.crafting.ICraftingJob;

/**
 * Finds the max craftable amount, by testing each bit of an int from the highest down.
 * <p>
 * Advanced once per tick, as jobs must be started on the server thread, and should not be waited on.
 */
public class LabsMaxCraftSearch {

    private static final int BITS = Integer.SIZE - 1;

    private final IntFunction<Future<ICraftingJob>> jobStarter;
    private final Predicate<ICraftingJob> craftable;

    private int bit = BITS - 1;
    private int result = 0;
    private Future<ICraftingJob> currentJob = null;

    public LabsMaxCraftSearch(IntFunction<Future<ICraftingJob>> jobStarter, Predicate<ICraftingJob> craftable) {
        this.jobStarter = jobStarter;
        this.craftable = craftable;
    }

    public boolean tick() {
        while (bit >= 0) {
            if (currentJob == null)
                currentJob = jobStarter.apply(result | (1 << bit));

            if (!currentJob.isDone()) return false;

            if (isCraftable(currentJob)) result |= 1 << bit;
            currentJob = null;
            bit--;
        }
        return true;
    }

    public void cancel() {
        if (currentJob == null) return;

        currentJob.cancel(true);
        currentJob = null;
    }

    public int getResult() {
        return result;
    }

    // A failed job counts as not craftable, so smaller amounts are kept
    private boolean isCraftable(Future<ICraftingJob> job) {
        try {
            return craftable.test(job.get());
        } catch (InterruptedException | ExecutionException e) {
            NomiLabs.LOGGER.warn("[Max Craft] A crafting job failed, treating it as not craftable!", e);
            return false;
        }
    }
}
