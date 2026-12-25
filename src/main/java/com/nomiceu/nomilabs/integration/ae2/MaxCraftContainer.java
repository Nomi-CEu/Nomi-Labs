package com.nomiceu.nomilabs.integration.ae2;

public interface MaxCraftContainer {

    String ACTION = "Labs$MaxCraft";

    void labs$startMaxCraft();

    long labs$getMaxCraftResult();

    // Changes each time a search finishes, as the result can repeat
    long labs$getMaxCraftId();
}
