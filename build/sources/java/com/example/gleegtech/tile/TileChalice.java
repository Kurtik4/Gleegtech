package com.example.gleegtech.tile;

import java.util.List;

import com.example.gleegtech.BotaniaCompat;
import com.example.gleegtech.ModFluids;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

public class TileChalice extends TileEntity implements IFluidHandler {

    public static final int CAPACITY = 4 * FluidContainerRegistry.BUCKET_VOLUME;
    /** Same as Botania's Pure Daisy apothecary recipe: 4 white petals. */
    public static final int PETALS_NEEDED = 4;

    private final FluidTank tank = new FluidTank(CAPACITY);
    private int tickCounter = 0;

    // ---------------------------------------------------------------- logic

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        if (++tickCounter % 10 != 0) {
            return;
        }
        syncMeta();
        tryInfuse();
    }

    private void tryInfuse() {
        if (tank.getFluidAmount() < FluidContainerRegistry.BUCKET_VOLUME) {
            return;
        }
        if (!BotaniaCompat.isLoaded()) {
            return;
        }
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(xCoord, yCoord + 0.5D, zCoord,
                xCoord + 1.0D, yCoord + 1.5D, zCoord + 1.0D);
        List list = worldObj.getEntitiesWithinAABB(EntityItem.class, box);
        if (list == null || list.isEmpty()) {
            return;
        }

        int petals = 0;
        for (Object o : list) {
            EntityItem ei = (EntityItem) o;
            if (!ei.isDead && BotaniaCompat.isWhitePetal(ei.getEntityItem())) {
                petals += ei.getEntityItem().stackSize;
            }
        }
        if (petals < PETALS_NEEDED) {
            return;
        }

        ItemStack daisy = BotaniaCompat.createPureDaisy();
        if (daisy == null) {
            return;
        }

        // consume petals
        int toRemove = PETALS_NEEDED;
        for (Object o : list) {
            if (toRemove <= 0) {
                break;
            }
            EntityItem ei = (EntityItem) o;
            ItemStack s = ei.getEntityItem();
            if (ei.isDead || !BotaniaCompat.isWhitePetal(s)) {
                continue;
            }
            int take = Math.min(toRemove, s.stackSize);
            s.stackSize -= take;
            toRemove -= take;
            if (s.stackSize <= 0) {
                ei.setDead();
            } else {
                ei.setEntityItemStack(s);
            }
        }

        // consume piss
        tank.drain(FluidContainerRegistry.BUCKET_VOLUME, true);
        syncMeta();
        markDirty();

        // spawn pure daisy
        EntityItem out = new EntityItem(worldObj, xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, daisy);
        out.motionX = (worldObj.rand.nextDouble() - 0.5D) * 0.1D;
        out.motionY = 0.25D;
        out.motionZ = (worldObj.rand.nextDouble() - 0.5D) * 0.1D;
        worldObj.spawnEntityInWorld(out);
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.splash", 0.8F, 1.2F);
    }

    /** Block metadata: 0 = empty, 1 = contains piss (used to switch the top texture). */
    private void syncMeta() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        int want = tank.getFluidAmount() > 0 ? 1 : 0;
        if (worldObj.getBlockMetadata(xCoord, yCoord, zCoord) != want) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, want, 2);
        }
    }

    // ------------------------------------------------------------------ NBT

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        tank.readFromNBT(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tank.writeToNBT(tag);
    }

    // ------------------------------------------------------- IFluidHandler

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (resource == null || resource.getFluid() != ModFluids.piss) {
            return 0;
        }
        int filled = tank.fill(resource, doFill);
        if (doFill && filled > 0) {
            markDirty();
            syncMeta();
        }
        return filled;
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        if (resource == null || !resource.isFluidEqual(tank.getFluid())) {
            return null;
        }
        return drain(from, resource.amount, doDrain);
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        FluidStack drained = tank.drain(maxDrain, doDrain);
        if (doDrain && drained != null && drained.amount > 0) {
            markDirty();
            syncMeta();
        }
        return drained;
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) {
        return fluid == ModFluids.piss;
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid) {
        return tank.getFluid() != null && tank.getFluid().getFluid() == fluid;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        return new FluidTankInfo[] { tank.getInfo() };
    }
}
