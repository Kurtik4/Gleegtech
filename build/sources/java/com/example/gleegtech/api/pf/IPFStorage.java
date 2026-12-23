package com.example.gleegtech.api.pf;

/** A PF buffer. */
public interface IPFStorage {

    int receiveEnergy(int maxReceive, boolean simulate);

    int extractEnergy(int maxExtract, boolean simulate);

    int getEnergyStored();

    int getMaxEnergyStored();
}
