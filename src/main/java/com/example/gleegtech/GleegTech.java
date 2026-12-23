package com.example.gleegtech;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.example.gleegtech.handler.BrokenMachineHandler;
import com.example.gleegtech.handler.BucketHandler;
import com.example.gleegtech.handler.PortalHandler;
import com.example.gleegtech.machinery.MMBridge;
import com.example.gleegtech.machinery.MachineryFiles;
import com.example.gleegtech.tile.TileChalice;
import com.example.gleegtech.world.WorldGenPissLake;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;

// NOTE: do NOT put an empty acceptedMinecraftVersions here - FML treats "" as a version range
// that matches nothing and the mod will refuse to load. MC 1.7.10 is implied by the Forge build.
@Mod(modid = GleegTech.MODID, name = GleegTech.NAME, version = GleegTech.VERSION,
        dependencies = "before:modularmachinery;after:Forestry;after:Botania;after:Erebus;after:TConstruct;after:thebetweenlands")
public class GleegTech {

    public static final String MODID = "gleegtech";
    public static final String NAME = "GleegTech";
    public static final String VERSION = "1.3.0";

    public static final Logger LOG = LogManager.getLogger("GleegTech");

    @Mod.Instance(MODID)
    public static GleegTech instance;

    public static final CreativeTabs TAB = new CreativeTabs("gleegtech") {
        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return ModItems.bucketPiss;
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.load(event.getSuggestedConfigurationFile());

        // Order matters: fluids -> blocks -> items -> container registration
        ModFluids.register();
        ModBlocks.register();
        ModItems.register();
        ModFluids.registerContainers();

        GameRegistry.registerTileEntity(TileChalice.class, MODID + ":chalice");

        // Modular Machinery reads these files in ITS preInit, which runs after ours ("before:modularmachinery")
        MachineryFiles.write(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // RecipeSorter MUST be registered before any recipe of that type is added to the
        // crafting manager (ModRecipes does exactly that), otherwise Forge throws.
        RecipeSorter.register(MODID + ":broken_machine", BrokenMachineRecipe.class,
                RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        ModRecipes.register();
        GameRegistry.registerWorldGenerator(new WorldGenPissLake(), 3);
        MinecraftForge.EVENT_BUS.register(new BucketHandler());
        MinecraftForge.EVENT_BUS.register(new BrokenMachineHandler());
        MinecraftForge.EVENT_BUS.register(new PortalHandler());
        com.example.gleegtech.machinery.ShitSolidifierStructure.registerEvents();

        // MM has loaded its machines in its preInit; make the solidifier pause (not reset) when PF runs out
        MMBridge.configureMachine();

        if (event.getSide().isClient()) {
            com.example.gleegtech.machinery.ShitSolidifierNEIHandler.register();
            com.example.gleegtech.machinery.HologramRenderer.register();
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Forestry's fermenter manager exists by now (we load after Forestry)
        ForestryCompat.registerFermenterRecipes();
        ErebusCompat.registerSqueezerRecipe();
        BetweenlandsCompat.validate();
        MMBridge.validate();
    }

    /** Runs after EVERY mod finished postInit, so all Forestry recipes are in the crafting manager. */
    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        BrokenMachines.replaceForestryMachineRecipes();
        PFCheck.run();
    }
}
