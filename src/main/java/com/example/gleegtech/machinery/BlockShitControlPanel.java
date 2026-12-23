package com.example.gleegtech.machinery;

import com.example.gleegtech.GleegTech;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockShitControlPanel extends BlockContainer {

    public BlockShitControlPanel() {
        super(Material.iron);
        setBlockName("shitControlPanel");
        setBlockTextureName(GleegTech.MODID + ":shit_control_panel");
        setHardness(5.0F);
        setResistance(10.0F);
        setStepSound(soundTypeMetal);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(GleegTech.TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return MMBridge.newController();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int dir = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int meta = 2;
        if (dir == 0) meta = 2; // North
        if (dir == 1) meta = 5; // East
        if (dir == 2) meta = 3; // South
        if (dir == 3) meta = 4; // West
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        TileEntity te = world.getTileEntity(x, y, z);
        if (!MMBridge.isController(te)) {
            return false;
        }
        if (!MMBridge.isFormed(te)) {
            MMBridge.tryForm(te, player);
            MMBridge.sanitizeController(te);
        } else {
            MMBridge.sanitizeController(te);
            world.markBlockForUpdate(x, y, z);
            Object mm = MMBridge.modInstance();
            if (mm != null) {
                player.openGui(mm, MMBridge.guiController(), world, x, y, z);
            }
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (MMBridge.isController(te)) {
            MMBridge.breakMultiblock(te);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity te = world.getTileEntity(x, y, z);
        return MMBridge.isController(te) ? MMBridge.comparator(te) : 0;
    }
}
