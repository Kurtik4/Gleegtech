package com.example.gleegtech;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class ModFluids {

    public static Fluid piss;
    public static Fluid shit;
    public static Fluid yolk;

    public static void register() {
        FluidRegistry.registerFluid(new Fluid("piss").setDensity(1010));
        // always use the registry's instance (in case the name was already registered)
        piss = FluidRegistry.getFluid("piss");

        // viscosity 6000 = same as vanilla lava -> same slow flow speed
        FluidRegistry.registerFluid(new Fluid("shit").setDensity(1200).setViscosity(6000));
        shit = FluidRegistry.getFluid("shit");

        // same lava-like flow as liquid shit
        FluidRegistry.registerFluid(new Fluid("tarantula_yolk").setDensity(1100).setViscosity(6000));
        yolk = FluidRegistry.getFluid("tarantula_yolk");
    }

    /** Must be called after the fluid blocks exist. */
    public static void linkBlocks() {
        if (piss.getBlock() == null) {
            piss.setBlock(ModBlocks.pissFluid);
        }
        if (shit.getBlock() == null) {
            shit.setBlock(ModBlocks.shitFluid);
        }
        if (yolk.getBlock() == null) {
            yolk.setBlock(ModBlocks.yolkFluid);
        }
    }

    /** Must be called after the bucket items exist. */
    public static void registerContainers() {
        linkBlocks();
        FluidContainerRegistry.registerFluidContainer(new FluidContainerRegistry.FluidContainerData(
                new FluidStack(piss, FluidContainerRegistry.BUCKET_VOLUME),
                new ItemStack(ModItems.bucketPiss),
                new ItemStack(Items.bucket)));
        FluidContainerRegistry.registerFluidContainer(new FluidContainerRegistry.FluidContainerData(
                new FluidStack(shit, FluidContainerRegistry.BUCKET_VOLUME),
                new ItemStack(ModItems.bucketShit),
                new ItemStack(Items.bucket)));
        FluidContainerRegistry.registerFluidContainer(new FluidContainerRegistry.FluidContainerData(
                new FluidStack(yolk, FluidContainerRegistry.BUCKET_VOLUME),
                new ItemStack(ModItems.bucketYolk),
                new ItemStack(Items.bucket)));
    }
}
