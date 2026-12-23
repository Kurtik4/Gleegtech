package com.example.gleegtech.block;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;

public class BlockKidneyStairs extends BlockStairs {

    public BlockKidneyStairs(Block parent) {
        super(parent, 0); // hardness, resistance, sound and texture are taken from the parent block
        setBlockName("kidneyStoneStairs");
        setHarvestLevel("pickaxe", 3);
        setCreativeTab(GleegTech.TAB);
    }
}
