package com.example.gleegtech.block;

import com.example.gleegtech.ModFluids;
import com.example.gleegtech.GleegTech;
import com.example.gleegtech.tile.TileChalice;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

public class BlockChalice extends BlockContainer {

    @SideOnly(Side.CLIENT)
    private IIcon iconTopEmpty;
    @SideOnly(Side.CLIENT)
    private IIcon iconTopFull;
    @SideOnly(Side.CLIENT)
    private IIcon iconSide;
    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    public BlockChalice() {
        super(Material.rock);
        setBlockName("chalice");
        setHardness(2.0F);
        setResistance(10.0F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 0);
        setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.75F, 0.9375F);
        setCreativeTab(GleegTech.TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileChalice();
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 0) {
            return iconBottom;
        }
        if (side == 1) {
            return meta == 1 ? iconTopFull : iconTopEmpty;
        }
        return iconSide;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        iconTopEmpty = reg.registerIcon(GleegTech.MODID + ":chalice_top_empty");
        iconTopFull = reg.registerIcon(GleegTech.MODID + ":chalice_top_full");
        iconSide = reg.registerIcon(GleegTech.MODID + ":chalice_side");
        iconBottom = reg.registerIcon(GleegTech.MODID + ":chalice_bottom");
        blockIcon = iconSide;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) {
            return false;
        }
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileChalice)) {
            return false;
        }
        TileChalice chalice = (TileChalice) te;

        // Filled container (bucket of piss) -> pour into chalice
        FluidStack contained = FluidContainerRegistry.getFluidForFilledItem(held);
        if (contained != null) {
            if (contained.getFluid() != ModFluids.piss) {
                return false;
            }
            if (chalice.fill(ForgeDirection.UNKNOWN, contained, false) == contained.amount) {
                if (!world.isRemote) {
                    chalice.fill(ForgeDirection.UNKNOWN, contained, true);
                    ItemStack empty = FluidContainerRegistry.drainFluidContainer(held);
                    if (empty != null) {
                        swapHeld(player, held, empty, true);
                    }
                    world.playSoundEffect(x + 0.5D, y + 0.8D, z + 0.5D, "game.neutral.swim.splash", 0.5F, 1.0F);
                }
            }
            return true;
        }

        // Empty container -> take piss out of chalice
        if (FluidContainerRegistry.isEmptyContainer(held)) {
            FluidStack available = chalice.drain(ForgeDirection.UNKNOWN, FluidContainerRegistry.BUCKET_VOLUME, false);
            if (available != null && available.amount == FluidContainerRegistry.BUCKET_VOLUME) {
                ItemStack filled = FluidContainerRegistry.fillFluidContainer(available, held);
                if (filled != null) {
                    if (!world.isRemote) {
                        chalice.drain(ForgeDirection.UNKNOWN, FluidContainerRegistry.BUCKET_VOLUME, true);
                        swapHeld(player, held, filled, false);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private void swapHeld(EntityPlayer player, ItemStack held, ItemStack result, boolean skipIfCreative) {
        if (skipIfCreative && player.capabilities.isCreativeMode) {
            return;
        }
        if (--held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, result);
        } else if (!player.inventory.addItemStackToInventory(result)) {
            player.dropPlayerItemWithRandomChoice(result, false);
        }
        player.inventoryContainer.detectAndSendChanges();
    }
}
