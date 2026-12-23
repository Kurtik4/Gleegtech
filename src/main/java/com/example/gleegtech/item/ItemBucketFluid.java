package com.example.gleegtech.item;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;

/**
 * A bucket filled with one of our fluids. Placing it spills a source block of that fluid.
 *
 * Note (1.7.10): the mapping between an empty bucket and a filled bucket is done entirely
 * through FluidContainerRegistry.registerFluidContainer(...) - see ModFluids.registerContainers().
 * There is no setBucketName(...) method on ItemBucket / Item in this version.
 */
public class ItemBucketFluid extends ItemBucket {

    public ItemBucketFluid(Block fluidBlock, String unlocalizedName, String textureName) {
        super(fluidBlock);
        setUnlocalizedName(unlocalizedName);
        setTextureName(GleegTech.MODID + ":" + textureName);
        setContainerItem(Items.bucket);
        setCreativeTab(GleegTech.TAB);
    }
}