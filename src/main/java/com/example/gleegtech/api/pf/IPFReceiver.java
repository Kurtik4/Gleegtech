package com.example.gleegtech.api.pf;

import net.minecraftforge.common.util.ForgeDirection;

/** A block that can receive Piss-Flux. */
public interface IPFReceiver extends IPFConnection {

    int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate);

    int getEnergyStored(ForgeDirection from);

    int getMaxEnergyStored(ForgeDirection from);
}
