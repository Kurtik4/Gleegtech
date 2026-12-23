package com.example.gleegtech;

import com.example.gleegtech.api.pf.IPFConnection;
import com.example.gleegtech.api.pf.IPFHandler;
import com.example.gleegtech.api.pf.IPFReceiver;
import com.example.gleegtech.asm.GleegCorePlugin;

import cpw.mods.fml.common.Loader;

/** Startup sanity check: did the core mod really turn Forestry's RF into PF? Results go to the log. */
public class PFCheck {

    public static void run() {
        checkModularMachinery();
        if (!Loader.isModLoaded(BrokenMachines.FORESTRY)) {
            GleegTech.LOG.info("Forestry not installed: nothing to convert to PF.");
            return;
        }
        try {
            boolean machines = IPFHandler.class.isAssignableFrom(Class.forName("forestry.core.tiles.IPowerHandler"));
            boolean engines = IPFConnection.class.isAssignableFrom(Class.forName("forestry.core.tiles.TileEngine"));
            boolean climatiser = IPFHandler.class
                    .isAssignableFrom(Class.forName("forestry.apiculture.multiblock.TileAlvearyClimatiser"));
            if (machines && engines && climatiser) {
                GleegTech.LOG.info("Piss-Flux active: Forestry engines produce PF and Forestry machines run on PF ("
                        + GleegCorePlugin.patchedClasses.size() + " classes converted).");
            } else {
                GleegTech.LOG.error("Piss-Flux is NOT active (machines=" + machines + ", engines=" + engines
                        + ", climatisers=" + climatiser + "). Forestry is still on RF. "
                        + "The GleegTech core mod did not load: put the jar in the mods folder, or in a dev "
                        + "environment add the JVM argument -Dfml.coreMods.load="
                        + "com.example.gleegtech.asm.GleegCorePlugin");
            }
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not verify Piss-Flux conversion", t);
        }
    }

    private static void checkModularMachinery() {
        if (!Loader.isModLoaded("modularmachinery")) {
            return;
        }
        try {
            boolean bus = IPFReceiver.class
                    .isAssignableFrom(Class.forName("hellfirepvp.modularmachinery.common.tiles.TileEnergyBus"));
            if (bus) {
                GleegTech.LOG.info("Piss-Flux active in Modular Machinery: the energy bus (PF Energy Hatch) takes PF.");
            } else {
                GleegTech.LOG.error("The Modular Machinery energy bus is still RF, so the PF Energy Hatch of the "
                        + "Shit Solidifier cannot get power. The GleegTech core mod did not load (see above).");
            }
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not verify the Modular Machinery PF conversion", t);
        }
    }
}
