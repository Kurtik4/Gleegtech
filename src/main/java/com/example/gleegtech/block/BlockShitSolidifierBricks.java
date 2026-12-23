package com.example.gleegtech.block;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** The structural block of the Shit Solidifier multiblock. */
public class BlockShitSolidifierBricks extends Block {

    public BlockShitSolidifierBricks() {
        super(Material.rock);
        setBlockName("shitSolidifierBricks");
        setBlockTextureName(GleegTech.MODID + ":shit_solidifier_bricks");
        setHardness(3.0F);
        setResistance(15.0F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(GleegTech.TAB);
    }
}
