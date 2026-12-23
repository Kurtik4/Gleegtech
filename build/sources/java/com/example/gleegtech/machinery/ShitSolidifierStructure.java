package com.example.gleegtech.machinery;

import com.example.gleegtech.GleegTech;
import com.example.gleegtech.ModBlocks;
import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.constructable.IConstructable;
import com.gtnewhorizon.structurelib.item.ItemConstructableTrigger;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class ShitSolidifierStructure implements IConstructable {

    public static final ShitSolidifierStructure INSTANCE = new ShitSolidifierStructure();

    public static boolean isLoaded() {
        return Loader.isModLoaded("structurelib");
    }

    public static void registerEvents() {
        if (isLoaded()) {
            MinecraftForge.EVENT_BUS.register(INSTANCE);
        }
    }

    public static int transformX(int localX, int localZ, int facing) {
        switch (facing) {
        case 3:
            return -localX;
        case 4:
            return localZ;
        case 5:
            return -localZ;
        case 2:
        default:
            return localX;
        }
    }

    public static int transformZ(int localX, int localZ, int facing) {
        switch (facing) {
        case 3:
            return -localZ;
        case 4:
            return -localX;
        case 5:
            return localX;
        case 2:
        default:
            return localZ;
        }
    }

    private static int normalizeFacing(int meta) {
        switch (meta) {
        case 2:
        case 3:
        case 4:
        case 5:
            return meta;
        default:
            return 2;
        }
    }

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.world.getBlock(event.x, event.y, event.z);
        if (block != ModBlocks.shitControlPanel) {
            return;
        }
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemConstructableTrigger)) {
            return;
        }

        int meta = event.world.getBlockMetadata(event.x, event.y, event.z);
        int facing = normalizeFacing(meta);

        if (event.world.isRemote) {
            if (event.entityPlayer.isSneaking()) {
                HologramRenderer.clear();
            } else {
                HologramRenderer.show(event.x, event.y, event.z, facing);
            }
            return;
        }

        event.setCanceled(true);

        if (event.entityPlayer.isSneaking()) {
            buildStructure(event.world, event.x, event.y, event.z, facing, event.entityPlayer);
            TileEntity te = event.world.getTileEntity(event.x, event.y, event.z);
            if (MMBridge.isController(te)) {
                MMBridge.tryForm(te, event.entityPlayer);
                MMBridge.sanitizeController(te);
            }
        } else {
            spawnDirectHologram(event.world, event.x, event.y, event.z, facing);
            String dirName = ForgeDirection.getOrientation(facing).name();
            event.entityPlayer.addChatMessage(
                    new ChatComponentText("\u00a7a[GleegTech] Hologram projected (" + dirName + ")"));
        }
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event.world == null || event.world.isRemote) {
            return;
        }
        for (Object obj : event.getChunk().chunkTileEntityMap.values()) {
            if (obj instanceof TileEntity) {
                TileEntity te = (TileEntity) obj;
                if (MMBridge.isController(te)) {
                    MMBridge.rebindBusesIfEmpty(te);
                    MMBridge.sanitizeController(te);
                }
            }
        }
    }


    private void spawnDirectHologram(World world, int cx, int cy, int cz, int facing) {
        Block bricks = GameRegistry.findBlock(GleegTech.MODID, "shit_solidifier_bricks");
        if (bricks == null) {
            return;
        }

        for (int z = 0; z != 3; z++) {
            for (int y = -1; y != 2; y++) {
                for (int x = -1; x != 2; x++) {
                    if ((x == 0 && y == 0 && z == 0) || (x == 0 && y == 0 && z == 1)) {
                        continue;
                    }
                    Block target = getTargetBlock(x, y, z, bricks);
                    if (target != null) {
                        int wx = cx + transformX(x, z, facing);
                        int wy = cy + y;
                        int wz = cz + transformZ(x, z, facing);
                        StructureLibAPI.hintParticle(world, wx, wy, wz, target, 0);
                    }
                }
            }
        }
    }

    private void buildStructure(World world, int cx, int cy, int cz, int facing, EntityPlayer player) {
        Block bricks = GameRegistry.findBlock(GleegTech.MODID, "shit_solidifier_bricks");
        if (bricks == null) {
            return;
        }

        for (int z = 0; z != 3; z++) {
            for (int y = -1; y != 2; y++) {
                for (int x = -1; x != 2; x++) {
                    if ((x == 0 && y == 0 && z == 0) || (x == 0 && y == 0 && z == 1)) {
                        continue;
                    }
                    int wx = cx + transformX(x, z, facing);
                    int wy = cy + y;
                    int wz = cz + transformZ(x, z, facing);

                    if (!world.isAirBlock(wx, wy, wz) && !world.getBlock(wx, wy, wz).getMaterial().isReplaceable()) {
                        continue;
                    }

                    Block target = getTargetBlock(x, y, z, bricks);
                    if (target != null) {
                        if (player.capabilities.isCreativeMode || consumeBlockFromInventory(player, target)) {
                            world.setBlock(wx, wy, wz, target, 0, 3);
                        }
                    }
                }
            }
        }
        player.inventoryContainer.detectAndSendChanges();
    }

    private Block getTargetBlock(int x, int y, int z, Block bricks) {
        if (x == -1 && y == 0 && z == 0) {
            return ModBlocks.shitInputHatch;
        } else if (x == 1 && y == 0 && z == 0) {
            return ModBlocks.shitOutputHatch;
        } else if (x == 0 && y == -1 && z == 0) {
            return ModBlocks.pfEnergyHatch;
        }
        return bricks;
    }

    private boolean consumeBlockFromInventory(EntityPlayer player, Block target) {
        for (int i = 0; i != player.inventory.mainInventory.length; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack != null && Block.getBlockFromItem(stack.getItem()) == target) {
                stack.stackSize--;
                if (stack.stackSize == 0) {
                    player.inventory.mainInventory[i] = null;
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public IStructureDefinition<ShitSolidifierStructure> getStructureDefinition() {
        return null;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
    }

    @Override
    public String[] getStructureDescription(ItemStack stackSize) {
        return new String[] { "3x3x3 Hollow Cube" };
    }
}
