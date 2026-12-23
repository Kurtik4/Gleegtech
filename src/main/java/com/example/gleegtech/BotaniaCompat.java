package com.example.gleegtech;

import java.lang.reflect.Method;
import java.util.List;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Soft Botania integration with no compile-time dependency. */
public class BotaniaCompat {

    public static final String BOTANIA = "Botania";
    private static Item petal;

    public static boolean isLoaded() {
        return Loader.isModLoaded(BOTANIA);
    }

    private static Item getPetal() {
        if (petal == null) {
            petal = GameRegistry.findItem(BOTANIA, "petal");
        }
        return petal;
    }

    /** Botania petal metadata 0 = white. */
    public static boolean isWhitePetal(ItemStack stack) {
        if (stack == null || !isLoaded()) {
            return false;
        }
        Item p = getPetal();
        return p != null && stack.getItem() == p && stack.getItemDamage() == 0;
    }

    /** Pure Daisy = Botania:specialFlower with root NBT string "type" = "puredaisy". */
    public static ItemStack createPureDaisy() {
        if (!isLoaded()) {
            return null;
        }
        Item flower = GameRegistry.findItem(BOTANIA, "specialFlower");
        if (flower == null) {
            return null;
        }
        ItemStack stack = new ItemStack(flower, 1, 0);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("type", "puredaisy");
        stack.setTagCompound(tag);
        return stack;
    }

    /**
     * Registers one Alfheim Portal (elven trade) recipe per machine: broken machine -> repaired machine.
     * The input carries the broken flag, so it matches whether or not Botania compares NBT.
     */
    public static void registerRepairTrades(List<ItemStack> machines) {
        if (machines == null || machines.isEmpty()) {
            return;
        }
        if (!isLoaded()) {
            GleegTech.LOG.warn("Botania is not installed: broken Forestry machines cannot be repaired!");
            return;
        }
        try {
            Class<?> api = Class.forName("vazkii.botania.api.BotaniaAPI");
            Method register;
            boolean arrayOutput = false;
            try {
                register = api.getMethod("registerElvenTradeRecipe", ItemStack.class, Object[].class);
            } catch (NoSuchMethodException e) {
                register = api.getMethod("registerElvenTradeRecipe", ItemStack[].class, Object[].class);
                arrayOutput = true;
            }
            int count = 0;
            for (ItemStack machine : machines) {
                ItemStack repaired = machine.copy();
                ItemStack broken = BrokenMachines.markBroken(machine);
                Object output = arrayOutput ? (Object) new ItemStack[] { repaired } : (Object) repaired;
                register.invoke(null, output, new Object[] { broken });
                count++;
            }
            GleegTech.LOG.info("Registered " + count + " Alfheim Portal repair trade(s).");
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not register Alfheim Portal repair trades", t);
        }
    }
}
