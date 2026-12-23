package com.example.gleegtech;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    /** A piss lake attempts to spawn in 1 out of N chunks. 0 disables worldgen. */
    public static int lakeChance = 30;

    /** Replace every Forestry machine crafting recipe with one that yields a BROKEN machine. */
    public static boolean breakForestryMachines = true;
    /** Extra Forestry block registry names (e.g. "Forestry:foo") to treat as machines. */
    public static String[] forestryIncludeBlocks = new String[0];
    /** Forestry block registry names that must keep their normal recipe. */
    public static String[] forestryExcludeBlocks = new String[0];

    /** Forestry fermenter: units of fermentation per dirt (about mB of liquid shit per dirt). */
    public static int shitFermentValue = 500;
    public static double shitFermentModifier = 1.0D;

    /** "auto" = search Erebus for the Tarantula Egg, or "modid:item@meta" (e.g. Erebus:xyz@3). */
    public static String tarantulaEgg = "auto";
    /** Overwrite the Modular Machinery JSON files GleegTech generates (otherwise they are only created when missing). */
    public static boolean rewriteMachineryFiles = false;

    public static void load(File file) {
        Configuration cfg = new Configuration(file);
        try {
            cfg.load();
            String g = Configuration.CATEGORY_GENERAL;
            lakeChance = cfg.get(g, "lakeChance", 30,
                    "Underground piss lakes spawn in 1 out of N chunks (0 = disabled)").getInt(30);
            breakForestryMachines = cfg.get(g, "breakForestryMachines", true,
                    "Forestry machine crafting recipes produce BROKEN machines that must be repaired in the Alfheim Portal").getBoolean(true);
            forestryIncludeBlocks = cfg.get(g, "forestryIncludeBlocks", new String[0],
                    "Extra Forestry block registry names to treat as machines, e.g. Forestry:engine").getStringList();
            forestryExcludeBlocks = cfg.get(g, "forestryExcludeBlocks", new String[0],
                    "Forestry block registry names that keep their normal recipe, e.g. Forestry:mail").getStringList();
            shitFermentValue = cfg.get(g, "shitFermentValue", 500,
                    "Forestry fermenter: fermentation value of 1 dirt (dirt + piss -> liquid shit)").getInt(500);
            shitFermentModifier = cfg.get(g, "shitFermentModifier", 1.0D,
                    "Forestry fermenter: output modifier for dirt + piss -> liquid shit").getDouble(1.0D);
            tarantulaEgg = cfg.get(g, "tarantulaEgg", "auto",
                    "Item squeezed into Tarantula Yolk: auto (searches Erebus) or modid:item@meta").getString();
            rewriteMachineryFiles = cfg.get(g, "rewriteMachineryFiles", false,
                    "Regenerate config/modularmachinery/*/gleegtech_*.json on every start (overwrites your edits)").getBoolean(false);
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }
}
