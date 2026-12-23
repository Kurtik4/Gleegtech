package com.example.gleegtech.handler;

import com.example.gleegtech.ModBlocks;
import com.example.gleegtech.ModItems;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.FillBucketEvent;

/**
 * Lets an empty bucket scoop up a piss, liquid shit or tarantula yolk source block.
 *
 * Vanilla ItemBucket.onItemRightClick only knows about water and lava, so custom fluids
 * need a FillBucketEvent handler like this one. Placing a filled bucket back down is
 * handled by the ItemBucket(Block) constructor; FluidContainerRegistry registration in
 * ModFluids.registerContainers() is used for the filled-bucket <-> fluid lookups.
 */
public class BucketHandler {

    @SubscribeEvent
    public void onFillBucket(FillBucketEvent event) {
        // If another handler (or Forge itself) already produced a result, do not interfere.
        if (event.result != null) {
            return;
        }
        // Only react to a plain empty bucket.
        if (event.current == null || event.current.getItem() != Items.bucket) {
            return;
        }

        ItemStack result = tryFill(event);
        if (result != null) {
            event.result = result;
            event.setResult(Event.Result.ALLOW);
        }
    }

    private ItemStack tryFill(FillBucketEvent event) {
        World world = event.world;
        MovingObjectPosition pos = event.target;
        if (pos == null || pos.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return null;
        }

        int x = pos.blockX;
        int y = pos.blockY;
        int z = pos.blockZ;

        Block block = world.getBlock(x, y, z);
        Item filled;
        if (block == ModBlocks.pissFluid) {
            filled = ModItems.bucketPiss;
        } else if (block == ModBlocks.shitFluid) {
            filled = ModItems.bucketShit;
        } else if (block == ModBlocks.yolkFluid) {
            filled = ModItems.bucketYolk;
        } else {
            return null; // not one of our fluid blocks
        }

        // Only scoop up source blocks (metadata 0 = source in BlockFluidClassic).
        if (world.getBlockMetadata(x, y, z) != 0) {
            return null;
        }

        if (!world.canMineBlock(event.entityPlayer, x, y, z)
                || !event.entityPlayer.canPlayerEdit(x, y, z, pos.sideHit, event.current)) {
            return null;
        }

        world.setBlockToAir(x, y, z);
        return new ItemStack(filled);
    }
}