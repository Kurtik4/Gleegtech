package com.example.gleegtech.api.pf;

import net.minecraftforge.common.util.ForgeDirection;

/** A block that can give out Piss-Flux. */
public interface IPFProvider extends IPFConnection {

    int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate);

    int getEnergyStored(ForgeDirection from);

    int getMaxEnergyStored(ForgeDirection from);
}
