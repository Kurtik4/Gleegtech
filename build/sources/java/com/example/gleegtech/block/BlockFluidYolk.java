package com.example.gleegtech.block;

import com.example.gleegtech.GleegTech;
import com.example.gleegtech.ModFluids;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

/** Tarantula Yolk: flows like overworld lava and gives Strength II to anything standing in it. */
public class BlockFluidYolk extends BlockFluidClassic {

    @SideOnly(Side.CLIENT)
    private IIcon iconStill;
    @SideOnly(Side.CLIENT)
    private IIcon iconFlow;

    public BlockFluidYolk(Fluid fluid) {
        super(fluid, Material.water);
        setBlockName("yolkFluid");
        setQuantaPerBlock(4); // spreads about 3 blocks like overworld lava
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side <= 1 ? iconStill : iconFlow;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        iconStill = reg.registerIcon(GleegTech.MODID + ":yolk_still");
        iconFlow = reg.registerIcon(GleegTech.MODID + ":yolk_flow");
        ModFluids.yolk.setIcons(iconStill, iconFlow);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        super.onEntityCollidedWithBlock(world, x, y, z, entity);
        if (world.isRemote || !(entity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        PotionEffect current = living.getActivePotionEffect(Potion.damageBoost);
        // amplifier 1 = Strength II; only (re)apply when running low to avoid effect packet spam
        if (current == null || current.getAmplifier() < 1 || current.getDuration() < 100) {
            living.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 200, 1));
        }
    }
}
