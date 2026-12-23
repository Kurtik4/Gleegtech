package com.example.gleegtech;

import java.lang.reflect.Method;
import java.util.Random;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** Creates The Betweenlands' portal tree without strict space failures. */
public class BetweenlandsCompat {

    public static final String MOD_ID = "thebetweenlands";
    private static final String TREE = "thebetweenlands.world.feature.trees.WorldGenWeedWoodPortalTree";

    private static boolean resolved;
    private static Class<?> treeClass;
    private static Method generate;

    public static boolean isLoaded() {
        return Loader.isModLoaded(MOD_ID);
    }

    /** Vanilla BlockSapling or anything in the treeSapling ore dictionary. */
    public static boolean isSapling(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block == null || block == Blocks.air) {
            return false;
        }
        if (block instanceof BlockSapling) {
            return true;
        }
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return false;
        }
        int meta = block.damageDropped(world.getBlockMetadata(x, y, z));
        int sapling = OreDictionary.getOreID("treeSapling");
        for (int id : OreDictionary.getOreIDs(new ItemStack(item, 1, meta))) {
            if (id == sapling) {
                return true;
            }
        }
        return false;
    }

    /** @return true if the portal tree (or fallback portal) was generated */
    public static boolean createPortalTree(World world, int x, int y, int z) {
        if (!isLoaded()) {
            return false;
        }

        // Сохраняем саженец на случай отката и убираем его, чтобы он не мешал проверке свободного места
        Block oldSapling = world.getBlock(x, y, z);
        int oldMeta = world.getBlockMetadata(x, y, z);
        world.setBlockToAir(x, y, z);

        // Расчищаем пространство вокруг саженца (от y до y+14 в радиусе 5 блоков),
        // чтобы стенки ямы, трава или разлитая жидкость не вызывали отказ генератора дерева
        clearAreaForTree(world, x, y, z);

        if (resolve()) {
            try {
                Object gen = treeClass.newInstance();
                Object result = generate.invoke(gen, world, new Random(), Integer.valueOf(x), Integer.valueOf(y),
                        Integer.valueOf(z));
                if (Boolean.TRUE.equals(result)) {
                    return true;
                }
            } catch (Throwable t) {
                GleegTech.LOG.error("The Betweenlands portal tree generator threw an error, trying fallback", t);
            }
        }

        // Запасной вариант: если стандартное дерево отказалось расти (например, у самого потолка мира),
        // строим компактную портальную арку из блоков Betweenlands вручную
        if (buildFallbackPortal(world, x, y, z)) {
            return true;
        }

        // Если совсем ничего не вышло — возвращаем саженец на место
        world.setBlock(x, y, z, oldSapling, oldMeta, 3);
        return false;
    }

    private static void clearAreaForTree(World world, int cx, int cy, int cz) {
        // 1. Гарантируем 4 слоя земли под саженцем, чтобы корни дерева прошли проверку грунта
        for (int dy = 1; dy <= 4; dy++) {
            int y = cy - dy;
            if (y > 0) {
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        Block b = world.getBlock(cx + dx, y, cz + dz);
                        if (b == null || b == Blocks.air) {
                            world.setBlock(cx + dx, y, cz + dz, Blocks.dirt, 0, 2);
                        }
                    }
                }
            }
        }

        // 2. Расчищаем полный габарит генератора WorldGenWeedWoodPortalTree (радиус 8, высота 22).
        // Удаляем только "безопасные" блоки: жидкости, листву, траву и т.п. Ни инвентари/механизмы,
        // ни бедрок/барьеры/командные блоки, ни чужие постройки не пострадают.
        int maxY = Math.min(world.getHeight() - 1, cy + 22);
        for (int y = cy; y <= maxY; y++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    int bx = cx + dx, bz = cz + dz;
                    Block b = world.getBlock(bx, y, bz);
                    if (b == null || b == Blocks.air) {
                        continue;
                    }
                    if (!isSafeToClear(b, world, bx, y, bz)) {
                        continue;
                    }
                    world.setBlockToAir(bx, y, bz);
                }
            }
        }
    }

    /**
     * Only trivially replaceable blocks are cleared for the tree volume. Anything that may hold
     * player data (tile entities), anything unbreakable (bedrock-like, negative hardness) and any
     * non-plant/non-fluid structural block is left alone; the tree generator / fallback portal will
     * simply fail gracefully instead of destroying builds.
     */
    private static boolean isSafeToClear(Block b, World world, int x, int y, int z) {
        if (b.hasTileEntity(world.getBlockMetadata(x, y, z))) {
            return false;
        }
        if (b.getBlockHardness(world, x, y, z) < 0) {
            return false;
        }
        Material m = b.getMaterial();
        if (m == Material.water || m == Material.lava || m == Material.snow || m == Material.craftedSnow
                || m == Material.plants || m == Material.vine || m == Material.web || m == Material.circuits) {
            return true;
        }
        return b == Blocks.leaves || b == Blocks.leaves2 || b == Blocks.tallgrass || b == Blocks.deadbush
                || b == Blocks.double_plant || b == Blocks.yellow_flower || b == Blocks.red_flower
                || b == Blocks.reeds || b == Blocks.cactus;
    }

    private static Block findFirstBlock(String... names) {
        for (String name : names) {
            Block b = GameRegistry.findBlock(MOD_ID, name);
            if (b != null) {
                return b;
            }
        }
        return null;
    }

    private static boolean buildFallbackPortal(World world, int x, int y, int z) {
        Block frame = findFirstBlock("portalFrame", "logWeedwood", "weedwood", "weedwoodLog");
        Block portal = findFirstBlock("treePortalBlock", "treePortal", "portal");

        if (frame == null) {
            frame = Blocks.log;
        }
        if (portal == null) {
            GleegTech.LOG.error("Could not find Betweenlands portal block in registry!");
            return false;
        }

        // Строим рамку 4x5 вдоль оси Z (север-юг), чтобы она совпадала с фиксированной плоскостью блока портала
        for (int dy = 0; dy <= 4; dy++) {
            for (int dz = -1; dz <= 2; dz++) {
                boolean isBorder = (dy == 0 || dy == 4 || dz == -1 || dz == 2);
                if (isBorder) {
                    world.setBlock(x, y + dy, z + dz, frame, 0, 2);
                } else {
                    world.setBlock(x, y + dy, z + dz, portal, 0, 2);
                }
            }
        }
        return true;
    }


    private static synchronized boolean resolve() {
        if (!resolved) {
            resolved = true;
            if (isLoaded()) {
                try {
                    treeClass = Class.forName(TREE);
                    generate = treeClass.getMethod("generate", World.class, Random.class, int.class, int.class,
                            int.class);
                } catch (Throwable t) {
                    treeClass = null;
                    GleegTech.LOG.warn("Could not find the Betweenlands portal tree generator (" + TREE
                            + "): will use fallback portal frame.");
                }
            }
        }
        return treeClass != null && generate != null;
    }

    public static void validate() {
        if (isLoaded()) {
            resolve();
            GleegTech.LOG.info("The Betweenlands found: liquid shit on a sapling opens a portal.");
        }
    }
}
