package com.example.gleegtech.block;

import java.util.Random;

import com.example.gleegtech.ModBlocks;
import com.example.gleegtech.ModFluids;
import com.example.gleegtech.GleegTech;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class BlockFluidPiss extends BlockFluidClassic {

    @SideOnly(Side.CLIENT)
    private IIcon iconStill;
    @SideOnly(Side.CLIENT)
    private IIcon iconFlow;

    public BlockFluidPiss(Fluid fluid) {
        super(fluid, Material.water);
        setBlockName("pissFluid");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side <= 1 ? iconStill : iconFlow;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        iconStill = reg.registerIcon(GleegTech.MODID + ":piss_still");
        iconFlow = reg.registerIcon(GleegTech.MODID + ":piss_flow");
        ModFluids.piss.setIcons(iconStill, iconFlow);
    }

    /**
     * Piss + water = kidney stone (like lava + water = obsidian).
     * Source piss -> kidney stone, flowing piss -> cobblestone.
     * @return true if the block was converted
     */
    private boolean tryMixWithWater(World world, int x, int y, int z) {
        if (world.isRemote) {
            return false;
        }
        boolean touchesWater = false;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            Block b = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
            if (b == Blocks.water || b == Blocks.flowing_water) {
                touchesWater = true;
                break;
            }
        }
        if (!touchesWater) {
            return false;
        }
        boolean source = world.getBlockMetadata(x, y, z) == 0;
        world.setBlock(x, y, z, source ? ModBlocks.kidneyStone : Blocks.cobblestone);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.fizz", 0.5F,
                2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
        return true;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!tryMixWithWater(world, x, y, z)) {
            super.onBlockAdded(world, x, y, z);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!tryMixWithWater(world, x, y, z)) {
            super.onNeighborBlockChange(world, x, y, z, neighbor);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!tryMixWithWater(world, x, y, z)) {
            super.updateTick(world, x, y, z, rand);
        }
    }
}
