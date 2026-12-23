package com.example.gleegtech;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Wraps an existing recipe: identical ingredients/shape, but the result is flagged as broken. */
public class BrokenMachineRecipe implements IRecipe {

    private final IRecipe original;

    public BrokenMachineRecipe(IRecipe original) {
        this.original = original;
    }

    public IRecipe getOriginal() {
        return original;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return original.matches(inv, world);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        return BrokenMachines.markBroken(original.getCraftingResult(inv));
    }

    @Override
    public int getRecipeSize() {
        return original.getRecipeSize();
    }

    @Override
    public ItemStack getRecipeOutput() {
        return BrokenMachines.markBroken(original.getRecipeOutput());
    }
}
