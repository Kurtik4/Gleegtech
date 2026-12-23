package com.example.gleegtech.item;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

/** A bucket filled with one of our fluids. Placing it spills a source block of that fluid. */
public class ItemBucketFluid extends ItemBucket {

    public ItemBucketFluid(Block fluidBlock, String unlocalizedName, String textureName) {
        super(fluidBlock);
        setUnlocalizedName(unlocalizedName);
        // Forge's bucket fill logic (FillBucketEvent) matches buckets by unlocalized name:
        // "bucket" + <fluid name with underscores removed>. Without this, our fluid source
        // blocks cannot be scooped up and our buckets are not recognized as valid containers.
        if (fluidBlock instanceof BlockFluidClassic) {
            Fluid f = ((BlockFluidClassic) fluidBlock).getFluid();
            if (f != null) {
                setBucketName("bucket" + f.getName().replace("_", ""));
            }
        }
        setTextureName(GleegTech.MODID + ":" + textureName);
        setContainerItem(Items.bucket);
        setCreativeTab(GleegTech.TAB);
    }
}
