package com.example.gleegtech;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;

/**
 * A "broken" machine is the real Forestry machine item (so it looks exactly the same) carrying
 * the NBT flag below. It cannot be placed; an Alfheim Portal trade turns it into a normal one.
 */
public class BrokenMachines {

    public static final String TAG = "gleegBroken";
    public static final String FORESTRY = "Forestry";

    public static boolean isBroken(ItemStack stack) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().getBoolean(TAG);
    }

    /** Returns a COPY of the stack flagged as broken (null stays null). */
    public static ItemStack markBroken(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        ItemStack copy = stack.copy();
        NBTTagCompound tag = copy.hasTagCompound() ? copy.getTagCompound() : new NBTTagCompound();
        tag.setBoolean(TAG, true);
        copy.setTagCompound(tag);
        return copy;
    }

    /** Checks whether the output is a real Forestry machine or analyzer (excluding hives, farms, and decor). */
    public static boolean isForestryMachine(ItemStack out) {
        if (out == null || out.getItem() == null) {
            return false;
        }
        GameRegistry.UniqueIdentifier itemId = GameRegistry.findUniqueIdentifierFor(out.getItem());
        if (itemId == null || !FORESTRY.equals(itemId.modId)) {
            return false;
        }
        String itemName = itemId.modId + ":" + itemId.name;
        if (contains(Config.forestryExcludeBlocks, itemName)) {
            return false;
        }
        if (contains(Config.forestryIncludeBlocks, itemName)) {
            return true;
        }

        // Include analyzers (items, not blocks)
        String lowerItemName = itemId.name.toLowerCase();
        if (lowerItemName.contains("alyzer")) {
            return true;
        }

        Block block = Block.getBlockFromItem(out.getItem());
        if (block == null || block == Blocks.air || !block.hasTileEntity(out.getItemDamage())) {
            return false;
        }

        String className = block.getClass().getName().toLowerCase();
        // Exclude multiblock farms (ffarm), beehives/apiaries, and decor
        if (lowerItemName.contains("ffarm") || className.contains(".farming.")) {
            return false;
        }
        if (className.contains(".apiculture.") || lowerItemName.contains("alveary")
                || lowerItemName.contains("apiary") || lowerItemName.contains("beehouse")) {
            return false;
        }
        if (lowerItemName.contains("candle") || lowerItemName.contains("stump")
                || lowerItemName.contains("mail") || lowerItemName.contains("chest")
                || lowerItemName.contains("escritoire")) {
            return false;
        }

        // Keep factory machines and engines
        return className.contains(".factory.") || className.contains(".energy.") || lowerItemName.contains("engine");
    }

    private static boolean contains(String[] list, String name) {
        if (list == null) {
            return false;
        }
        for (String s : list) {
            if (s != null && s.trim().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /** Swaps every Forestry machine recipe for a wrapper that outputs the broken version. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void replaceForestryMachineRecipes() {
        if (!Config.breakForestryMachines) {
            return;
        }
        if (!Loader.isModLoaded(FORESTRY)) {
            return;
        }
        List list = CraftingManager.getInstance().getRecipeList();
        List<ItemStack> machines = new ArrayList<ItemStack>();
        Set<String> seen = new HashSet<String>();
        int replaced = 0;

        for (int i = 0; i < list.size(); i++) {
            Object o = list.get(i);
            if (!(o instanceof IRecipe) || o instanceof BrokenMachineRecipe) {
                continue;
            }
            IRecipe recipe = (IRecipe) o;
            ItemStack out;
            try {
                out = recipe.getRecipeOutput();
            } catch (Throwable t) {
                continue;
            }
            if (!isForestryMachine(out)) {
                continue;
            }
            list.set(i, new BrokenMachineRecipe(recipe));
            replaced++;

            String key = Item.itemRegistry.getNameForObject(out.getItem()) + "@" + out.getItemDamage();
            if (seen.add(key)) {
                machines.add(new ItemStack(out.getItem(), 1, out.getItemDamage()));
                GleegTech.LOG.info("Forestry machine now crafts broken: " + key);
            }
        }
        GleegTech.LOG.info("Replaced " + replaced + " Forestry machine recipe(s) covering "
                + machines.size() + " machine type(s).");

        BotaniaCompat.registerRepairTrades(machines);
    }
}
