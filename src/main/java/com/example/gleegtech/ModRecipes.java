package com.example.gleegtech;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ModRecipes {

    public static void register() {
        // Chalice: goblet shape. Delete/replace this if you want your own recipe.
        GameRegistry.addRecipe(new ItemStack(ModBlocks.chalice),
                "G G",
                " S ",
                "SSS",
                'G', Items.gold_ingot,
                'S', Blocks.stone);

        registerShitSolidifierBricks();

        // Kidney stone, stairs and slabs: crafting recipes intentionally NOT added (you said you'd add them).
        // Registry names for your own recipes:
        //   gleegtech:kidney_stone, gleegtech:kidney_stone_stairs, gleegtech:kidney_stone_slab
        // Example (6 stone -> 6 slabs):
        // GameRegistry.addRecipe(new ItemStack(ModBlocks.kidneySlab, 6), "SSS", 'S', ModBlocks.kidneyStone);
        // Example (6 stone -> 4 stairs):
        // GameRegistry.addRecipe(new ItemStack(ModBlocks.kidneyStairs, 4), "S  ", "SS ", "SSS", 'S', ModBlocks.kidneyStone);
    }

    /**
     * Bucket of Tarantula Yolk in the centre + 8 Tinkers' Construct seared bricks around it = 8 Shit Solidifier Bricks.
     * "Seared bricks" exists as an item (Seared Brick, TConstruct:materials@2) and as a block (Seared Bricks,
     * TConstruct:Smeltery@2); both versions are registered. The empty bucket comes back.
     */
    private static void registerShitSolidifierBricks() {
        ItemStack yolk = new ItemStack(ModItems.bucketYolk);
        boolean any = false;

        Item materials = GameRegistry.findItem("TConstruct", "materials");
        if (materials != null) {
            addBricksRecipe(new ItemStack(materials, 1, 2), yolk);
            any = true;
        }
        Block smeltery = GameRegistry.findBlock("TConstruct", "Smeltery");
        if (smeltery != null) {
            addBricksRecipe(new ItemStack(smeltery, 1, 2), yolk);
            any = true;
        }
        if (!any) {
            GleegTech.LOG.warn("Tinkers' Construct seared bricks not found: no Shit Solidifier Bricks recipe added");
        }
    }

    private static void addBricksRecipe(ItemStack seared, ItemStack yolk) {
        GameRegistry.addRecipe(new ItemStack(ModBlocks.shitBricks, 8),
                "SSS",
                "SYS",
                "SSS",
                'S', seared,
                'Y', yolk);
    }
}
