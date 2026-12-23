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
import net.minecraftforge.fluids.FluidContainerRegistry;

/** Lets an empty bucket scoop up a piss, liquid shit or tarantula yolk source block. */
public class BucketHandler {

    @SubscribeEvent
    public void onFillBucket(FillBucketEvent event) {
        // only react to the plain empty bucket
        if (event.current == null || event.current.getItem() != Items.bucket) {
            return;
        }
        // FluidContainerRegistry already handles our registered buckets (see ModFluids.registerContainers);
        // this handler is only a fallback for source blocks the registry check misses (e.g. flowing states).
        if (FluidContainerRegistry.fillFluidContainer(null, event.current) != null) {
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
        Item filled = null;
        if (block == ModBlocks.pissFluid) {
            filled = ModItems.bucketPiss;
        } else if (block == ModBlocks.shitFluid) {
            filled = ModItems.bucketShit;
        } else if (block == ModBlocks.yolkFluid) {
            filled = ModItems.bucketYolk;
        }
        if (filled == null || world.getBlockMetadata(x, y, z) != 0) {
            return null; // not ours, or not a source block
        }
        if (!world.canMineBlock(event.entityPlayer, x, y, z)
                || !event.entityPlayer.canPlayerEdit(x, y, z, pos.sideHit, event.current)) {
            return null;
        }
        world.setBlockToAir(x, y, z);
        return new ItemStack(filled);
    }
}
