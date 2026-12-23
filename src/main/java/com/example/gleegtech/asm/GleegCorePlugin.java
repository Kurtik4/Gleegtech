package com.example.gleegtech.asm;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/**
 * Core mod that turns Forestry's Redstone Flux (RF) energy into GleegTech's Piss-Flux (PF).
 * Must NOT reference any Minecraft class (it is loaded before Minecraft).
 */
@IFMLLoadingPlugin.Name("GleegTechCore")
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.SortingIndex(1001)
@IFMLLoadingPlugin.TransformerExclusions({ "com.example.gleegtech.asm." })
public class GleegCorePlugin implements IFMLLoadingPlugin {

    /** Names of Forestry classes that were converted (for the startup sanity check). */
    public static final Set<String> patchedClasses = Collections.synchronizedSet(new TreeSet<String>());

    @Override
    public String[] getASMTransformerClass() {
        return new String[] { PFClassTransformer.class.getName() };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
