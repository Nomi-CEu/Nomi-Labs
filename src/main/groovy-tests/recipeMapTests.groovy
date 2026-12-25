// Import Recipe Search Helpers, used for Chanced Item and Fluid Ingredients


import com.nomiceu.nomilabs.gregtech.jei.RecipeIndex
import com.nomiceu.nomilabs.groovy.ChangeRecipeBuilder

import gregtech.api.recipes.RecipeBuilder
import gregtech.api.recipes.RecipeMaps
import gregtech.api.recipes.category.GTRecipeCategory
import gregtech.api.recipes.category.RecipeCategories
import gregtech.api.recipes.ingredients.nbtmatch.NBTCondition
import gregtech.api.recipes.ingredients.nbtmatch.NBTMatcher
import gregtech.api.recipes.recipeproperties.CleanroomProperty
import gregtech.api.recipes.recipeproperties.GasCollectorDimensionProperty
import gregtech.api.recipes.recipeproperties.ResearchProperty
import gregtech.api.recipes.recipeproperties.TemperatureProperty

import static com.nomiceu.nomilabs.gregtech.jei.RecipeIndex.getRecipeIndex
import static com.nomiceu.nomilabs.groovy.GroovyHelpers.GTRecipeHelpers.*
import static gregtech.api.GTValues.*

// Find and Removing GT Recipe Helpers. Goes in Post Init.

// For running this on servers, when using recipe properties (in 2.8.10), you will need to add client-side methods
// via labs config.
// Example for Temperature Property:
// gregtech/api/recipes/recipeproperties/TemperatureProperty@drawInfo@(Lnet/minecraft/client/Minecraft;IIILjava/lang/Object;)V
// All GT Properties, in 2.8.10, require this change.

// Building Test Recipes
mods.gregtech.electrolyzer.recipeBuilder()
    .inputs(metaitem('nomilabs:dustImpureOsmiridium8020'))
    .outputs(item('minecraft:apple') * 64, item('minecraft:apple') * 64)
    .EUt(VA[LV]).duration(30)
    .buildAndRegister()

mods.gregtech.electrolyzer.recipeBuilder()
    .inputs(item('minecraft:stick'))
    .outputs(item('minecraft:apple') * 64)
    .EUt(VA[LV]).duration(30)
    .buildAndRegister()

mods.gregtech.electrolyzer.recipeBuilder()
    .inputs(item('minecraft:yellow_flower'))
    .outputs(item('minecraft:apple') * 64, item('minecraft:apple') * 64, item('minecraft:apple') * 64)
    .chancedOutput(item('minecraft:apple') * 64, 50, 1)
    .chancedFluidOutput(fluid('fluorine') * 2000, 50, 1)
    .EUt(VA[LV]).duration(30)
    .buildAndRegister()

mods.gregtech.electrolyzer.recipeBuilder()
    .inputs(metaitem('nomilabs:dustOsmiridium8020'))
    .outputs(item('minecraft:apple') * 64, item('minecraft:apple') * 64, item('minecraft:apple') * 64)
    .chancedOutput(item('minecraft:apple') * 64, 50, 1)
    .chancedFluidOutput(fluid('fluorine') * 2000, 50, 1)
    .EUt(VA[LV]).duration(30)
    .buildAndRegister()

mods.gregtech.electrolyzer.recipeBuilder()
    .inputs(metaitem('nomilabs:dustPureOsmiridium8020'))
    .outputs(item('minecraft:apple') * 64, item('minecraft:apple') * 64)
    .EUt(VA[LV]).duration(30)
    .buildAndRegister()

// Find/Remove By Input Extensions (Are Lists of: List<ItemStack> itemInputs, List<FluidStack> fluidInputs)
// mods.gregtech.<RECIPE_MAP>.removeByInput to remove, mods.gregtech.<RECIPE_MAP>.find to find (Returns null if no recipe found)
// Original: [long voltage, Inputs... (see above)] (Matches/Removes any recipe with that input, and that EUt, CHECKING AMOUNT)
// ALL FIND/REMOVE BY INPUT EXTENSIONS IGNORE THE AMOUNT!
// Three Extensions:
// [GTRecipeCategory category, Inputs... (see above)] (Matches/Removes any recipe with that input, and that category)
// [Inputs... (see above)] (Matches/Removes any recipe with that input)
// [Predicate<Recipe> predicate, Inputs... (see above)] (Matches/Removes any recipe with that input, and matching that predicate)
mods.gregtech.electrolyzer.removeByInput([item('minecraft:yellow_flower')], null)

// Find/Remove By Output
// This is deterministic. The order of the recipes is sorted by insertion idx.
// Outputs Specification: List<ItemStack> itemOutputs, List<FluidStack> fluidOutputs, List<ChancedItemOutput> chancedItemOutputs, List<ChancedFluidOutput> chancedFluidOutputs
// (You can also exclude the Chanced Items and Fluids, e.g. List<ItemStack> itemOutputs, List<FluidStack> fluidOutputs)
// Chanced Item/Fluid Outputs: chanced(item/fluid, chance, chanceBoost)
// mods.gregtech.<RECIPE_MAP>.removeByOutput to remove, mods.gregtech.<RECIPE_MAP>.findByOutput to find (Returns null if no recipes found)
// ALL FIND/REMOVE BY OUTPUT OPTIONS IGNORE THE AMOUNT!
// Four Options:
// [long voltage, Outputs... (see above)] (Matches/Removes any recipe with that output, and that EUt)
// [GTRecipeCategory category, Outputs... (see above)] (Matches/Removes any recipe with that output, and that category)
// [Outputs... (see above)] (Matches/Removes any recipe with that output)
// [Predicate<Recipe> predicate, Outputs... (see above)] (Matches/Removes any recipe with that output, and matching that predicate)
mods.gregtech.electrolyzer.removeByOutput([item('minecraft:apple') * 64, item('minecraft:apple') * 64, item('minecraft:apple') * 64], null, [chanced(item('minecraft:apple') * 64, 50, 1)], [chanced(fluid('fluorine') * 2000, 50, 1)])

// NBT Helpers for Recipe Builder
// inputNBT version with IIngredient
// wildInputNBT (parameter of IIngredient)
mods.gregtech.assembler.recipeBuilder()
    .inputNBT(ore('dyeBlue'), NBTMatcher.ANY, NBTCondition.ANY)
    .inputWildNBT(ore('dyeRed')) // Same as above (Except the OreDict of course)
    .outputs(item('minecraft:apple') * 64)
    .EUt(VA[LV]).duration(30)
    .buildAndRegister()

// Replace Recipes
// A RemoveByOutput on the recipe builder's recipe map, with the outputs (and other info) specified up to that point, will be conducted.
// Remember that RemoveByOutput ignores amount!

// Variations: `replace(Predicate<Recipe> condition)`, `replaceInCategory()`,
// `replaceWithVoltage()`, `replaceWithExactVoltage()`

// It is also important to note that the removal is conducted AS SOON AS the function is called, NOT on build.
// This behaviour may be useful in ensuring that 'replacements'/'removals' are only conducted once when multiple recipes are being
// added to replace one (e.g. adding assembler recipes for three different rubbers, or all types of capacitors, etc.)

// Example: Changing the Recipe for Multi-Layer Fiber Reinforced Circuit Board (with Recycling)
mods.gregtech.chemical_reactor.recipeBuilder()
    .inputs(metaitem('board.wetware') * 6, metaitem('circuit_assembler.iv') * 5)
    .fluidInputs(fluid('rhodium') * 144)
    .outputs(metaitem('board.multilayer.fiber_reinforced') * 12)
    .EUt(VA[OpV]).duration(1_000_000)
    .replace().buildAndRegister()

// Change Recipes
// NOTE THAT PROPERTIES ARE NOT TRANSFERRED! (CLEANROOM, ASSEMBLY RESEARCH, ETC.)
// THIS IS BECAUSE BUILDERS CAN APPLY THESE THEMSELVES (e.g. Primitive), CAUSING DUPE PROPERTIES!

// Can use Any of the Find by Input or Output Methods (`changeByInput` & `changeByOutput`)
// Simply the normal find method parameters, and returning a consumer of a ChangeRecipeBuilder (for Input)
// and a consumer of a Stream of ChangeRecipeBuilders (for Output)

// If error occurs (could not find recipes), a dummy recipe builder is returned for input, and an empty stream is returned for output.
// Can also call `changeAllRecipes` to change all recipes, filtering by predicate, category, both, or none.

// Note: Calling `replaceAndRegister` removes the original recipe **AND** adds the new one.
// calling `buildAndRegister` just adds the new one.

// When copying properties, it is important to check that the property is 'safe', e.g. its `drawInfo` method has
// @SideOnly(Side.CLIENT) annotation. Else, this method must have SideOnly added (e.g. via PR + Nomi Labs config)

// IMPORTANT: changeEach<TYPE> and changeAll<TYPE> functions use the list from the ORIGINAL RECIPE; hence changes DO NOT stack.
// change<TYPE> and remove<TYPE> functions use the list from the CURRENT BUILDER, hence changes DO stack.
// Also, since remove<TYPE> uses indices from start of operation, it is best to condense all remove operations to one call,
// to remove changing indices due to removals from middle of lists.

// Example 1: Changing All PBF recipes to be half duration
// Using Change All Recipes
mods.gregtech.primitive_blast_furnace.changeAllRecipes()
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeDuration(duration -> (int) (duration / 2))
                .replaceAndRegister()
    }

// Example 2: Making All Electronic Circuit Recipes Output Double and require an Apple, whilst Changing (Adding) Recycling
mods.gregtech.circuit_assembler.changeByOutput([metaitem('circuit.electronic') * 2], null) // Excluding Chanced Output Specification
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeEachOutput { stack ->
            stack.count *= 2
            return stack
        }.builder { RecipeBuilder recipe ->
            recipe.inputs(item('minecraft:apple'))
                    .changeRecycling()
        }.replaceAndRegister()
    }

// Example 3: Changing a Macerator Recipe to Double the Chance of the Final Chanced Output
mods.gregtech.macerator.changeByInput([metaitem('plant_ball') * 2], null)
    .changeChancedOutput(-1) { // -1 = Last (we can use negative indices to count from end of list)
        chanced(it.ingredient, it.chance * 2, it.chanceBoost)
    }
    .replaceAndRegister()

// Example 4: Changing the Circuit Meta of a Recipe
mods.gregtech.assembler.changeByOutput([item('minecraft:iron_bars') * 4], null)
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeCircuitMeta { meta -> meta * 2 }
            .builder { RecipeBuilder recipe ->
                recipe.notConsumable(fluid('water') * 1000)
            }
            .replaceAndRegister()
    }

// Example 5: Adding Alternative Chemical Reactor Recipes
// Alternative = `buildAndRegister` not `replaceAndRegister`
mods.gregtech.chemical_reactor.changeByOutput(null, [fluid('polytetrafluoroethylene')]) // Change By Output ignores Amount
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeCircuitMeta { meta -> meta + 10 }
            .builder { RecipeBuilder recipe ->
                recipe.fluidInputs(fluid('rhodium') * 144)
            }
            .changeDuration { duration -> (int) (duration / 2) }
            .changeEachFluidOutput { output ->
                output.amount *= 2
                return output
            }
            .buildAndRegister()
    }

// Example 6: Doubling the Output of the Crystal Processor Assembly Circuit Recipes
mods.gregtech.circuit_assembler.changeByOutput([metaitem('circuit.crystal_assembly')], null)
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeEachOutput { stack ->
            stack.count *= 2
            return stack
        }.copyProperties(CleanroomProperty.instance) // Copy the CLEANROOM Property!
        .replaceAndRegister()
    }

// Example 7: Adding an Alternative Blast Furnace Recipe for Red Steel, with Double Output but Double Temperature
// Alternative = `buildAndRegister` not `replaceAndRegister`
mods.gregtech.electric_blast_furnace.changeByOutput([metaitem('ingotRedSteel')], null)
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeEachOutput { stack ->
                stack.count *= 2
                return stack
            }.changeCircuitMeta { meta -> meta + 10 }
            /*
             * It is important that you, somehow, make a copy of the input property, and not modify the property itself!
             * Otherwise, reloading may not work correctly, and can cause modifications to be applied on top of each other!
             *
             * Note that the `changeProperty` method does not allow for property string keys, you must input an object.
             *
             * Note that this is not needed for the TemperatureProperty, as it simply stores an integer.
             * (Also note that you would do `copyProperties(TemperatureProperty.instance)` to copy the temperature property.
             */
            .changeProperty(TemperatureProperty.instance, temp -> temp * 2)
            .buildAndRegister()
    }

// Example 8: Doubling the Output of the Fusion MK I Controller Assembly Line Recipe (With Recycling)
mods.gregtech.assembly_line.changeByOutput([metaitem('fusion_reactor.luv')], null)
    .forEach { ChangeRecipeBuilder builder ->
        builder.changeEachOutput { stack ->
                stack.count *= 2
                return stack
            }.builder { RecipeBuilder recipe -> recipe.changeRecycling() }
            .copyProperties(ResearchProperty.instance)
            .replaceAndRegister()
    }

// Example 9: Removing Last Two Inputs of Good Integrated Circuit Recipe, Replace with Apple + Log
mods.gregtech.circuit_assembler.changeByOutput([metaitem('circuit.good_integrated')], null) // Ignores count, so even though recipe outputs 2, we can stick with 1
    .forEach { ChangeRecipeBuilder builder ->
        builder.removeInputs(-2, -1) // off list state at beginning of operation, so we use -1 and -2. Indices can be in any order. Note: Circuits & Non Consumables are included in the list.
            .builder { RecipeBuilder recipe ->
                recipe.inputs(item('minecraft:apple'), item('minecraft:log'))
            }.replaceAndRegister()
    }

// See {@link com.nomiceu.nomilabs.groovy.ChangeRecipeBuilder} for more functions!

/**
 * Custom JEI Ordering
 * See {@link com.nomiceu.nomilabs.gregtech.jei.RecipeIndex} for implementation details.
 * See functions in VirtualisedRecipeMapMixin, RecipeBuilderMixin, ChangeRecipeBuilder, and RecipeIndex.
 */

// Random reordering
// Make glass bottle solidification have primary index 3, secondary index 1
// (be right after the original index 3 recipe: gelled toulene)
getRecipeIndex(mods.gregtech.fluid_solidifier.findByOutput([item('minecraft:glass_bottle')], null).get(0))
    .setIdx(3, 1)

// Pre-Example: Default behaviour; appended at end
mods.gregtech.autoclave.recipeBuilder()
    .inputs(ore('blockCactus') * 4)
    .fluidInputs(fluid('water') * 10000)
    .outputs(metaitem('carbon.fibers') * 10)
    .EUt(VA[ZPM]).duration(200)
    .buildAndRegister()

// Example 1: Having a recipe be shown first
// (Should be first recipe shown when search for category, and when search for how to make carbon fibers)
mods.gregtech.autoclave.recipeBuilder()
    .inputs(metaitem('dustTinyDiamond'))
    .fluidInputs(fluid('glass') * (L / 2))
    .outputs(metaitem('carbon.fibers'))
    .EUt(VA[MV]).duration(10)
    .setIdx { RecipeIndex idx -> idx.toFirst() }
    .buildAndRegister()

// Example 2: Having a recipe be shown first for this output
mods.gregtech.autoclave.recipeBuilder()
    .inputs(metaitem('dustSmallDiamond') * 1)
    .fluidInputs(fluid('glass') * L)
    .outputs(metaitem('carbon.fibers') * 2)
    .EUt(VA[HV]).duration(10)
    .setIdxFirstByOutput()
    .buildAndRegister()

// Example 3: Having mutliple recipes right before another recipe
// First: find the recipe
var epoxyFiberRecipe = mods.gregtech.autoclave.find([metaitem('dustCarbon')], [fluid('epoxy')])
mods.gregtech.autoclave.recipeBuilder()
    .inputs(metaitem('dustDiamond'))
    .fluidInputs(fluid('glass') * (L * 2))
    .outputs(metaitem('carbon.fibers') * 3)
    .EUt(VA[EV]).duration(10)
    .setIdx { RecipeIndex idx -> idx.toBefore(epoxyFiberRecipe) }
    .buildAndRegister()

// This one should appear after;
// As even though the indices are the same it should respect insertion order
mods.gregtech.autoclave.recipeBuilder()
    .inputs(metaitem('dustIridium'))
    .fluidInputs(fluid('glass') * (L * 2))
    .outputs(metaitem('carbon.fibers') * 3)
    .EUt(VA[EV]).duration(10)
    .setIdx { RecipeIndex idx -> idx.toBefore(epoxyFiberRecipe) }
    .buildAndRegister()

// Example 4: Having a recipe right after another recipe
mods.gregtech.autoclave.recipeBuilder()
    .inputs(metaitem('dustTinyDiamond'))
    .fluidInputs(fluid('glass') * (L * 2))
    .outputs(metaitem('carbon.fibers') * 3)
    .EUt(VA[EV]).duration(10)
    .setIdx { RecipeIndex idx -> idx.toAfter(epoxyFiberRecipe) }
    .buildAndRegister()

// Example 5: Replacing a recipe, keeping the same index
// Gas Collector: from normal air, nether air, ender air to normal air, liquid glass, ender air
mods.gregtech.gas_collector.changeByOutput(null, [fluid('nether_air')])
    .forEach { ChangeRecipeBuilder builder ->
        builder.builder { RecipeBuilder recipe ->
            recipe.clearFluidOutputs()
                .fluidOutputs(fluid('glass'))
        }.copyProperties(GasCollectorDimensionProperty.instance)
        .atSameIdx()
        .replaceAndRegister()
    }

// Example 6: Should be able to move a recipe to be the first of its output
// Aluminium ingot into fluid: make it be the first one seen when 'R' is pressed on liquid aluminium
var ingotToLiquidAlRecipe = mods.gregtech.extractor.find([metaitem('ingotAluminium')], null)
RecipeIndex.getRecipeIndex(ingotToLiquidAlRecipe).toFirstByOutput(ingotToLiquidAlRecipe)

// Example 7: Should be able to make a new recipe that appears first for its output
// A new red alloy dust recipe that appears first for macerator recycling
mods.gregtech.macerator.recipeBuilder()
    .inputs(item('minecraft:sponge', 1))
    .outputs(metaitem('dustRedAlloy'))
    .category(RecipeCategories.MACERATOR_RECYCLING)
    .EUt(VA[LV]).duration(10)
    .setIdxFirstByOutput()
    .buildAndRegister()

// Example 8: Should be able to move the third recipe in an output list to be the second
// Red Alloy Plates: goes water, distilled water, lubricant.
// Make the order be water, lubricant, distilled water
var redAlloyPlateIndices = RecipeIndex.findRecipeIndicesByOutput(GTRecipeCategory.getByName(RecipeMaps.CUTTER_RECIPES.unlocalizedName), [metaitem('plateRedAlloy')], null)

// Swap the 2nd and 3rd ones' primary indices
redAlloyPlateIndices[1].setIdx(redAlloyPlateIndices[2].originalIdx, 0)
redAlloyPlateIndices[2].setIdx(redAlloyPlateIndices[1].originalIdx, 0)

// Example 9: Should be able to replace an entire bunch of recipes
// Should be able to remove this, and the recipes return to the previous order.
// Gs Reload shouldn't make this change order.
// Aluminium Cable: Should be rubber, silicone, styrene-butadiene.
// We only replace rubber, styrene-butadiene. Order should stay the same. The ones we change should stay the same.
var singleAluminiumRecipes = mods.gregtech.assembler.changeByOutput([metaitem('cableGtSingleAluminium')], null)
for (int i : [0, 2]) {
    singleAluminiumRecipes[i].builder { RecipeBuilder recipe -> recipe.inputs(item('minecraft:dirt')) }
        .atSameIdx()
        .replaceAndRegister()
}

// Example 10: Should be able to reverse the order of a bunch of recipes (Complex index shuffling)
// Should be able to remove this, and the recipes return to the previous order.
// Gs Reload shouldn't make this change order.
// Aluminium 2x Cable: Should be rubber, silicone, styrene-butadiene. We reverse this order.
var doubleAluminiumRecipes = mods.gregtech.assembler.findByOutput([metaitem('cableGtDoubleAluminium')], null)
// Its sorted by insertion order; but since we haven't modified their indices, insertion order is their JEI order.
// We can get a 'master' primary idx and build off that
var firstPrimaryIdx = RecipeIndex.getRecipeIndex(doubleAluminiumRecipes[0]).primaryIdx
for (int i = 0; i < doubleAluminiumRecipes.size(); i++) {
    // By preserving the primary idx of the first one; the relative position of these three recipes
    // to other recipes in the cateogry remain the same.
    // -i reverses order; as then their (secondary) indices would be 0, -1, -2.
    RecipeIndex.getRecipeIndex(doubleAluminiumRecipes[i]).setIdx(firstPrimaryIdx, -i)
}