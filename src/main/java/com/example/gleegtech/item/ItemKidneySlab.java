package com.example.gleegtech.item;

import com.example.gleegtech.ModBlocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;

public class ItemKidneySlab extends ItemSlab {

    public ItemKidneySlab(Block block) {
        super(block, ModBlocks.kidneySlab, ModBlocks.kidneySlabDouble, block == ModBlocks.kidneySlabDouble);
    }
}
