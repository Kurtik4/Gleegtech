package com.example.gleegtech.world;

import java.util.Random;

import com.example.gleegtech.Config;
import com.example.gleegtech.ModBlocks;

import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Underground 10x10x10 piss lake + a 1-wide shaft of piss rising to the surface
 * and ending in a small fountain 3 blocks above ground.
 *
 * Everything is kept inside the 16x16 area [chunk*16+8, chunk*16+24) which is the safe populate
 * area, so no cascading chunk generation happens.
 */
public class WorldGenPissLake implements IWorldGenerator {

    private static final int SIZE = 10;

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world,
            IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0) {
            return;
        }
        if (Config.lakeChance <= 0 || rand.nextInt(Config.lakeChance) != 0) {
            return;
        }

        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;
        int cx = baseX + 5 + rand.nextInt(6); // lake box = [cx-5, cx+4]
        int cz = baseZ + 5 + rand.nextInt(6);

        int surfaceY = world.getTopSolidOrLiquidBlock(cx, cz); // first non-solid block above ground
        if (surfaceY < 0 || surfaceY > 240) {
            return;
        }
        if (world.getBlock(cx, surfaceY, cz).getMaterial().isLiquid()) {
            return; // ocean / lake / river
        }

        int minSurface = surfaceY;
        int[] offsets = { -5, 5 };
        for (int ox : offsets) {
            for (int oz : offsets) {
                minSurface = Math.min(minSurface, world.getTopSolidOrLiquidBlock(cx + ox, cz + oz));
            }
        }

        int minCenter = 12;
        int maxCenter = Math.min(minSurface - 15, 48);
        if (maxCenter < minCenter) {
            return;
        }
        int centerY = minCenter + rand.nextInt(maxCenter - minCenter + 1);

        int bx = cx - SIZE / 2;
        int by = centerY - SIZE / 2;
        int bz = cz - SIZE / 2;

        // ---- the lake: a rough ellipsoid that fits in a 10x10x10 box
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                for (int k = 0; k < SIZE; k++) {
                    double dx = i - 4.5D;
                    double dy = j - 4.5D;
                    double dz = k - 4.5D;
                    double d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 <= 25.0D - rand.nextDouble() * 4.0D) {
                        place(world, bx + i, by + j, bz + k);
                    }
                }
            }
        }

        // ---- shaft from lake top to the surface, then the fountain above ground
        int shaftStart = by + SIZE; // first block above the box's top layer
        int fountainTop = Math.min(surfaceY + 2, 250);
        for (int y = shaftStart - 1; y <= fountainTop; y++) {
            place(world, cx, y, cz);
        }
    }

    private void place(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) == Blocks.bedrock) {
            return;
        }
        // flag 2: send to clients, don't notify neighbours (no chunk-gen cascades).
        // onBlockAdded() of the fluid block still schedules its own update tick.
        world.setBlock(x, y, z, ModBlocks.pissFluid, 0, 2);
    }
}
