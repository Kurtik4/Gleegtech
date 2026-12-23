package com.example.gleegtech.asm;

import net.minecraft.launchwrapper.IClassTransformer;

/** Converts every Forestry and Modular Machinery class from RF to PF while it is being loaded. */
public class PFClassTransformer implements IClassTransformer {

    /** Start the game with -Dgleegtech.pf=false to keep Forestry on plain RF (debugging). */
    private static final boolean DISABLED = "false".equalsIgnoreCase(System.getProperty("gleegtech.pf"));

    /** Forestry (engines/machines) and Modular Machinery (its energy bus = the Shit Solidifier PF hatch). */
    private static boolean isTarget(String name) {
        return name.startsWith("forestry.") || name.startsWith("hellfirepvp.modularmachinery.");
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || name == null || !isTarget(name)) {
            return basicClass;
        }
        if (DISABLED) {
            return basicClass;
        }
        if (!PFClassPatcher.mightNeedPatch(basicClass)) {
            return basicClass;
        }
        try {
            byte[] patched = PFClassPatcher.patch(basicClass);
            if (patched != basicClass) {
                GleegCorePlugin.patchedClasses.add(name);
            }
            return patched;
        } catch (RuntimeException e) {
            // never take the game down because of one class: log and leave it untouched
            System.err.println("[GleegTech] Could not convert " + name + " to PF: " + e);
            return basicClass;
        }
    }
}
