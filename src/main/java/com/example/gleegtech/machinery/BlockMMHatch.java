package com.example.gleegtech.machinery;

import com.example.gleegtech.GleegTech;
import com.example.gleegtech.ModFluids;
import com.example.gleegtech.api.pf.IPFReceiver;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * The three hatches of the Shit Solidifier. Each one just hosts one of Modular Machinery's own bus tile
 * entities, so MM's controller treats them exactly like its own buses.
 */
public class BlockMMHatch extends BlockContainer {

    public enum Kind {
        /** liquid shit input = MM fluid input bus */
        SHIT_INPUT,
        /** solid shit output = MM item output bus */
        SHIT_OUTPUT,
        /** PF energy input = MM energy input bus (PF after the GleegTech core mod converted MM) */
        PF_ENERGY
    }

    private final Kind kind;

    public BlockMMHatch(Kind kind, String unlocalizedName, String texture) {
        super(Material.iron);
        this.kind = kind;
        setBlockName(unlocalizedName);
        setBlockTextureName(GleegTech.MODID + ":" + texture);
        setHardness(3.0F);
        setResistance(10.0F);
        setStepSound(soundTypeMetal);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(GleegTech.TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        switch (kind) {
        case SHIT_INPUT:
            return MMBridge.newFluidBus(false);
        case SHIT_OUTPUT:
            return MMBridge.newItemBus(true);
        case PF_ENERGY:
            return MMBridge.newEnergyBus(false);
        default:
            return null;
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te == null) {
            return false;
        }
        switch (kind) {
        case SHIT_INPUT:
            return useShitInput(world, te, player);
        case SHIT_OUTPUT:
            if (!world.isRemote) {
                Object mm = MMBridge.modInstance();
                if (mm != null) {
                    player.openGui(mm, MMBridge.guiItemBus(), world, x, y, z);
                }
            }
            return true;
        case PF_ENERGY:
            if (!world.isRemote && te instanceof IPFReceiver) {
                IPFReceiver r = (IPFReceiver) te;
                player.addChatMessage(new ChatComponentTranslation("gleegtech.hatch.pf",
                        Integer.valueOf(r.getEnergyStored(ForgeDirection.UNKNOWN)),
                        Integer.valueOf(r.getMaxEnergyStored(ForgeDirection.UNKNOWN))));
                if (!r.canConnectEnergy(ForgeDirection.UNKNOWN)) {
                    player.addChatMessage(new ChatComponentTranslation("gleegtech.hatch.inactive"));
                }
            }
            return true;
        default:
            return false;
        }
    }

    /** Pour a bucket of liquid shit in, or read the tank. */
    private boolean useShitInput(World world, TileEntity te, EntityPlayer player) {
        if (!(te instanceof IFluidHandler)) {
            return false;
        }
        IFluidHandler tank = (IFluidHandler) te;
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null) {
            FluidStack contained = FluidContainerRegistry.getFluidForFilledItem(held);
            if (contained != null) {
                if (contained.getFluid() == ModFluids.shit
                        && tank.fill(ForgeDirection.UNKNOWN, contained, false) == contained.amount) {
                    if (!world.isRemote) {
                        tank.fill(ForgeDirection.UNKNOWN, contained, true);
                        ItemStack empty = FluidContainerRegistry.drainFluidContainer(held);
                        if (empty != null && !player.capabilities.isCreativeMode) {
                            if (--held.stackSize <= 0) {
                                player.inventory.setInventorySlotContents(player.inventory.currentItem, empty);
                            } else if (!player.inventory.addItemStackToInventory(empty)) {
                                player.dropPlayerItemWithRandomChoice(empty, false);
                            }
                            player.inventoryContainer.detectAndSendChanges();
                        }
                    }
                    return true;
                }
            }
        }
        if (!world.isRemote) {
            FluidTankInfo[] info = tank.getTankInfo(ForgeDirection.UNKNOWN);
            if (info != null && info.length > 0) {
                int amount = info[0].fluid == null ? 0 : info[0].fluid.amount;
                player.addChatMessage(new ChatComponentTranslation("gleegtech.hatch.shit",
                        Integer.valueOf(amount), Integer.valueOf(info[0].capacity)));
            }
        }
        return true;
    }
}
