package com.example.gleegtech.item;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;

/** A bucket filled with one of our fluids. Placing it spills a source block of that fluid. */
public class ItemBucketFluid extends ItemBucket {

    public ItemBucketFluid(Block fluidBlock, String unlocalizedName, String textureName) {
        super(fluidBlock);
        setUnlocalizedName(unlocalizedName);
        setTextureName(GleegTech.MODID + ":" + textureName);
        setContainerItem(Items.bucket);
        setCreativeTab(GleegTech.TAB);
    }
}
