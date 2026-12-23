package com.example.gleegtech.block;

import java.util.Random;

import com.example.gleegtech.ModBlocks;
import com.example.gleegtech.GleegTech;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockKidneySlab extends BlockSlab {

    private final boolean isDoubleSlab;

    public BlockKidneySlab(boolean isDouble) {
        super(isDouble, Material.rock);
        this.isDoubleSlab = isDouble;
        setBlockName(isDouble ? "kidneyStoneDoubleSlab" : "kidneyStoneSlab");
        setBlockTextureName(GleegTech.MODID + ":kidney_stone");
        setHardness(50.0F);
        setResistance(2000.0F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 3);
        if (!isDouble) {
            setCreativeTab(GleegTech.TAB);
        }
    }

    @Override
    public String func_150002_b(int meta) {
        return super.getUnlocalizedName();
    }

    /** Both single and double slab always drop single slab item(s). */
    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Item.getItemFromBlock(ModBlocks.kidneySlab);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(ModBlocks.kidneySlab);
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(Item.getItemFromBlock(ModBlocks.kidneySlab), isDoubleSlab ? 2 : 1, 0);
    }
}
