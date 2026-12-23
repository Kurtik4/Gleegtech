package com.example.gleegtech.block;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockKidneyStone extends Block {

    public BlockKidneyStone() {
        super(Material.rock);
        setBlockName("kidneyStone");
        setBlockTextureName(GleegTech.MODID + ":kidney_stone");
        setHardness(50.0F);
        setResistance(2000.0F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 3); // diamond pickaxe required, like obsidian
        setCreativeTab(GleegTech.TAB);
    }
}
