package com.example.gleegtech;

import com.example.gleegtech.item.ItemBucketFluid;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

public class ModItems {

    public static Item bucketPiss;
    public static Item bucketShit;
    public static Item bucketYolk;
    public static Item solidShit;

    // Материалы 3 главы
    public static Item rawShitBriquette;
    public static Item sinteredShitIngot;
    public static Item denseShitPlate;
    public static Item crystallizedCoprolite;
    public static Item endInfusedShit;

    // Предметы и сингулярности для поздних глав
    public static Item energyStabilizer;
    public static Item deadlockSoul;
    public static Item mysticReverb;
    public static Item tropicalSingularity;
    public static Item luckSingularity;
    public static Item tntSingularity;
    public static Item utopiaCatalyst;
    public static Item pissSingularity;
    public static Item shitSingularity;
    public static Item chaosSingularity;
    public static Item infinitySingularity;

    public static void register() {
        bucketPiss = new ItemBucketFluid(ModBlocks.pissFluid, "bucketPiss", "bucket_piss");
        bucketShit = new ItemBucketFluid(ModBlocks.shitFluid, "bucketShit", "bucket_shit");
        bucketYolk = new ItemBucketFluid(ModBlocks.yolkFluid, "bucketYolk", "bucket_yolk");
        solidShit = new Item().setUnlocalizedName("solidShit").setTextureName(GleegTech.MODID + ":solid_shit")
                .setCreativeTab(GleegTech.TAB);

        rawShitBriquette = new Item().setUnlocalizedName("rawShitBriquette")
                .setTextureName(GleegTech.MODID + ":raw_shit_briquette").setCreativeTab(GleegTech.TAB);
        sinteredShitIngot = new Item().setUnlocalizedName("sinteredShitIngot")
                .setTextureName(GleegTech.MODID + ":sintered_shit_ingot").setCreativeTab(GleegTech.TAB);
        denseShitPlate = new Item().setUnlocalizedName("denseShitPlate")
                .setTextureName(GleegTech.MODID + ":dense_shit_plate").setCreativeTab(GleegTech.TAB);
        crystallizedCoprolite = new Item().setUnlocalizedName("crystallizedCoprolite")
                .setTextureName(GleegTech.MODID + ":crystallized_coprolite").setCreativeTab(GleegTech.TAB);
        endInfusedShit = new Item().setUnlocalizedName("endInfusedShit")
                .setTextureName(GleegTech.MODID + ":end_infused_shit").setCreativeTab(GleegTech.TAB);

        energyStabilizer = new Item().setUnlocalizedName("energyStabilizer")
                .setTextureName(GleegTech.MODID + ":energy_stabilizer").setCreativeTab(GleegTech.TAB);
        deadlockSoul = new Item().setUnlocalizedName("deadlockSoul")
                .setTextureName(GleegTech.MODID + ":deadlock_soul").setCreativeTab(GleegTech.TAB);
        mysticReverb = new Item().setUnlocalizedName("mysticReverb")
                .setTextureName(GleegTech.MODID + ":mystic_reverb").setCreativeTab(GleegTech.TAB);
        tropicalSingularity = new Item().setUnlocalizedName("tropicalSingularity")
                .setTextureName(GleegTech.MODID + ":tropical_singularity").setCreativeTab(GleegTech.TAB);
        luckSingularity = new Item().setUnlocalizedName("luckSingularity")
                .setTextureName(GleegTech.MODID + ":luck_singularity").setCreativeTab(GleegTech.TAB);
        tntSingularity = new Item().setUnlocalizedName("tntSingularity")
                .setTextureName(GleegTech.MODID + ":tnt_singularity").setCreativeTab(GleegTech.TAB);
        utopiaCatalyst = new Item().setUnlocalizedName("utopiaCatalyst")
                .setTextureName(GleegTech.MODID + ":utopia_catalyst").setCreativeTab(GleegTech.TAB);
        pissSingularity = new Item().setUnlocalizedName("pissSingularity")
                .setTextureName(GleegTech.MODID + ":piss_singularity").setCreativeTab(GleegTech.TAB);
        shitSingularity = new Item().setUnlocalizedName("shitSingularity")
                .setTextureName(GleegTech.MODID + ":shit_singularity").setCreativeTab(GleegTech.TAB);
        chaosSingularity = new Item().setUnlocalizedName("chaosSingularity")
                .setTextureName(GleegTech.MODID + ":chaos_singularity").setCreativeTab(GleegTech.TAB);
        infinitySingularity = new Item().setUnlocalizedName("infinitySingularity")
                .setTextureName(GleegTech.MODID + ":infinity_singularity").setCreativeTab(GleegTech.TAB);

        GameRegistry.registerItem(bucketPiss, "bucket_piss");
        GameRegistry.registerItem(bucketShit, "bucket_shit");
        GameRegistry.registerItem(bucketYolk, "bucket_yolk");
        GameRegistry.registerItem(solidShit, "solid_shit");

        GameRegistry.registerItem(rawShitBriquette, "raw_shit_briquette");
        GameRegistry.registerItem(sinteredShitIngot, "sintered_shit_ingot");
        GameRegistry.registerItem(denseShitPlate, "dense_shit_plate");
        GameRegistry.registerItem(crystallizedCoprolite, "crystallized_coprolite");
        GameRegistry.registerItem(endInfusedShit, "end_infused_shit");

        GameRegistry.registerItem(energyStabilizer, "energy_stabilizer");
        GameRegistry.registerItem(deadlockSoul, "deadlock_soul");
        GameRegistry.registerItem(mysticReverb, "mystic_reverb");
        GameRegistry.registerItem(tropicalSingularity, "tropical_singularity");
        GameRegistry.registerItem(luckSingularity, "luck_singularity");
        GameRegistry.registerItem(tntSingularity, "tnt_singularity");
        GameRegistry.registerItem(utopiaCatalyst, "utopia_catalyst");
        GameRegistry.registerItem(pissSingularity, "piss_singularity");
        GameRegistry.registerItem(shitSingularity, "shit_singularity");
        GameRegistry.registerItem(chaosSingularity, "chaos_singularity");
        GameRegistry.registerItem(infinitySingularity, "infinity_singularity");
    }
}
