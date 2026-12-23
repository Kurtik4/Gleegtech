package com.example.gleegtech;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Tarantula egg (Erebus) -> 10 buckets of Tarantula Yolk in the Forestry squeezer. */
public class ErebusCompat {

    public static final String EREBUS = "erebus";
    public static final String FORESTRY = "Forestry";

    /** 10 buckets = the full capacity of a Forestry squeezer's product tank. */
    public static final int YOLK_PER_EGG = 10000;

    public static void registerSqueezerRecipe() {
        if ((!Loader.isModLoaded("erebus") && !Loader.isModLoaded("Erebus")) || !Loader.isModLoaded(FORESTRY)) {
            GleegTech.LOG.info("Erebus or Forestry not loaded, skipping Tarantula Egg squeezer recipe.");
            return;
        }
        ItemStack egg = findTarantulaEgg();
        if (egg == null) {
            GleegTech.LOG.warn("Could not find the Erebus Tarantula Egg item. Set 'tarantulaEgg' in "
                    + "config/gleegtech.cfg to modid:item@meta (e.g. erebus:tarantulaEgg@0).");
            return;
        }
        try {
            Class<?> managers = Class.forName("forestry.api.recipes.RecipeManagers");
            Object squeezer = managers.getField("squeezerManager").get(null);
            Method add = Class.forName("forestry.api.recipes.ISqueezerManager").getMethod("addRecipe", int.class,
                    ItemStack[].class, FluidStack.class);
            add.invoke(squeezer, Integer.valueOf(10), new ItemStack[] { egg },
                    new FluidStack(ModFluids.yolk, YOLK_PER_EGG));
            GleegTech.LOG.info("Registered Forestry squeezer recipe: " + Item.itemRegistry.getNameForObject(egg.getItem())
                    + "@" + egg.getItemDamage() + " -> " + YOLK_PER_EGG + " mB Tarantula Yolk");
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not register the Tarantula Yolk squeezer recipe", t);
        }
    }

    public static ItemStack findTarantulaEgg() {
        String cfg = Config.tarantulaEgg == null ? "" : Config.tarantulaEgg.trim();
        if (cfg.length() > 0 && !cfg.equalsIgnoreCase("auto")) {
            return parse(cfg);
        }
        ItemStack found = null;
        for (Object key : Item.itemRegistry.getKeys()) {
            String name = String.valueOf(key);
            if (!name.toLowerCase().startsWith("erebus:")) {
                continue;
            }
            Item item = (Item) Item.itemRegistry.getObject(name);
            if (item == null) {
                continue;
            }
            int max = item.getHasSubtypes() ? 128 : 1;
            for (int meta = 0; meta < max; meta++) {
                ItemStack stack = new ItemStack(item, 1, meta);
                String unlocalized;
                try {
                    unlocalized = item.getUnlocalizedName(stack);
                } catch (Throwable t) {
                    break;
                }
                String text = (unlocalized + " " + name).toLowerCase();
                if (text.contains("tarantula") && text.contains("egg") && !text.contains("spawn")
                        && !text.contains("placer")) {
                    if (found == null) {
                        found = stack;
                    } else {
                        GleegTech.LOG.warn("More than one Tarantula Egg candidate; using the first. Also found "
                                + name + "@" + meta);
                    }
                }
            }
        }
        if (found != null) {
            return found;
        }
        // second pass: localized display name
        for (Object key : Item.itemRegistry.getKeys()) {
            String name = String.valueOf(key);
            if (!name.toLowerCase().startsWith("erebus:")) {
                continue;
            }
            Item item = (Item) Item.itemRegistry.getObject(name);
            if (item == null) {
                continue;
            }
            int max = item.getHasSubtypes() ? 128 : 1;
            for (int meta = 0; meta < max; meta++) {
                try {
                    ItemStack stack = new ItemStack(item, 1, meta);
                    if ("tarantula egg".equalsIgnoreCase(stack.getDisplayName())) {
                        return stack;
                    }
                } catch (Throwable t) {
                    break;
                }
            }
        }
        return null;
    }

    /** "modid:item@meta" (the @meta part is optional). */
    private static ItemStack parse(String s) {
        int meta = 0;
        int at = s.lastIndexOf('@');
        if (at >= 0) {
            try {
                meta = Integer.parseInt(s.substring(at + 1).trim());
            } catch (NumberFormatException e) {
                GleegTech.LOG.warn("Bad meta in tarantulaEgg config: " + s);
            }
            s = s.substring(0, at);
        }
        String cleanName = s.trim();
        Item item = (Item) Item.itemRegistry.getObject(cleanName);
        if (item == null) {
            Block block = (Block) Block.blockRegistry.getObject(cleanName);
            if (block != null) {
                item = Item.getItemFromBlock(block);
            }
        }
        if (item == null) {
            GleegTech.LOG.warn("tarantulaEgg config item not found: " + cleanName);
            return null;
        }
        return new ItemStack(item, 1, meta);
    }
}
