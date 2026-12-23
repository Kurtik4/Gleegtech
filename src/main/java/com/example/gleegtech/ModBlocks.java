package com.example.gleegtech;

import com.example.gleegtech.block.BlockChalice;
import com.example.gleegtech.block.BlockFluidPiss;
import com.example.gleegtech.block.BlockFluidShit;
import com.example.gleegtech.block.BlockFluidYolk;
import com.example.gleegtech.block.BlockShitSolidifierBricks;
import com.example.gleegtech.block.BlockKidneySlab;
import com.example.gleegtech.block.BlockKidneyStairs;
import com.example.gleegtech.block.BlockKidneyStone;
import com.example.gleegtech.item.ItemKidneySlab;
import com.example.gleegtech.machinery.BlockMMHatch;
import com.example.gleegtech.machinery.BlockShitControlPanel;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

public class ModBlocks {

    public static Block pissFluid;
    public static Block shitFluid;
    public static Block yolkFluid;
    public static Block kidneyStone;
    public static Block kidneyStairs;
    public static BlockKidneySlab kidneySlab;
    public static BlockKidneySlab kidneySlabDouble;
    public static Block chalice;

    // Shit Solidifier multiblock (Modular Machinery)
    public static Block shitBricks;
    public static Block shitInputHatch;
    public static Block shitOutputHatch;
    public static Block pfEnergyHatch;
    public static Block shitControlPanel;

    public static void register() {
        pissFluid = new BlockFluidPiss(ModFluids.piss);
        shitFluid = new BlockFluidShit(ModFluids.shit);
        yolkFluid = new BlockFluidYolk(ModFluids.yolk);
        kidneyStone = new BlockKidneyStone();
        kidneyStairs = new BlockKidneyStairs(kidneyStone);
        kidneySlab = new BlockKidneySlab(false);
        kidneySlabDouble = new BlockKidneySlab(true);
        chalice = new BlockChalice();
        shitBricks = new BlockShitSolidifierBricks();
        shitInputHatch = new BlockMMHatch(BlockMMHatch.Kind.SHIT_INPUT, "shitInputHatch", "shit_input_hatch");
        shitOutputHatch = new BlockMMHatch(BlockMMHatch.Kind.SHIT_OUTPUT, "shitOutputHatch", "shit_output_hatch");
        pfEnergyHatch = new BlockMMHatch(BlockMMHatch.Kind.PF_ENERGY, "pfEnergyHatch", "pf_energy_hatch");
        shitControlPanel = new BlockShitControlPanel();

        GameRegistry.registerBlock(pissFluid, "piss_fluid");
        GameRegistry.registerBlock(shitFluid, "shit_fluid");
        GameRegistry.registerBlock(yolkFluid, "yolk_fluid");
        GameRegistry.registerBlock(kidneyStone, "kidney_stone");
        GameRegistry.registerBlock(kidneyStairs, "kidney_stone_stairs");
        // both slab fields must be assigned BEFORE these two calls (ItemKidneySlab reads them)
        GameRegistry.registerBlock(kidneySlab, ItemKidneySlab.class, "kidney_stone_slab");
        GameRegistry.registerBlock(kidneySlabDouble, ItemKidneySlab.class, "kidney_stone_double_slab");
        GameRegistry.registerBlock(chalice, "chalice");
        // these registry names are referenced by the Modular Machinery machine JSON (see MachineryFiles)
        GameRegistry.registerBlock(shitBricks, "shit_solidifier_bricks");
        GameRegistry.registerBlock(shitInputHatch, "shit_input_hatch");
        GameRegistry.registerBlock(shitOutputHatch, "shit_output_hatch");
        GameRegistry.registerBlock(pfEnergyHatch, "pf_energy_hatch");
        GameRegistry.registerBlock(shitControlPanel, "shit_control_panel");
    }
}
