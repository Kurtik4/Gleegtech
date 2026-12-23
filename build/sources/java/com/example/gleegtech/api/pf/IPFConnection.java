package com.example.gleegtech.api.pf;

import net.minecraftforge.common.util.ForgeDirection;

/** Piss-Flux (PF): anything that can connect to a PF network on a given side. */
public interface IPFConnection {

    /** @return true if this block connects to PF on the given side */
    boolean canConnectEnergy(ForgeDirection from);
}
