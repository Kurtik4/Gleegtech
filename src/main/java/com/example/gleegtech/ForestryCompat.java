package com.example.gleegtech;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Registers dirt + piss -> liquid shit in Forestry's fermenter (via reflection, no compile dependency). */
public class ForestryCompat {

    public static void registerFermenterRecipes() {
        if (!Loader.isModLoaded(BrokenMachines.FORESTRY)) {
            return;
        }
        try {
            Class<?> managers = Class.forName("forestry.api.recipes.RecipeManagers");
            Object fermenter = managers.getField("fermenterManager").get(null);
            if (fermenter == null) {
                GleegTech.LOG.warn("Forestry fermenter manager is null, liquid shit recipe not registered");
                return;
            }
            Class<?> api = Class.forName("forestry.api.recipes.IFermenterManager");
            Method add = api.getMethod("addRecipe", ItemStack.class, int.class, float.class,
                    FluidStack.class, FluidStack.class);

            // output amount 1 and liquid amount 1: Forestry scales both by the fermentation value
            FluidStack output = new FluidStack(ModFluids.shit, 1);
            FluidStack liquid = new FluidStack(ModFluids.piss, 1);
            add.invoke(fermenter, new ItemStack(Blocks.dirt, 1, 0), Integer.valueOf(Config.shitFermentValue),
                    Float.valueOf((float) Config.shitFermentModifier), output, liquid);
            GleegTech.LOG.info("Registered Forestry fermenter recipe: dirt + piss -> liquid shit");
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not register the Forestry fermenter recipe (dirt + piss -> liquid shit)", t);
        }
    }
}
