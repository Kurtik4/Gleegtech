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

/**
 * Liquid shit: flows like overworld lava (viscosity 6000 on the fluid = lava tick rate,
 * 4 quanta per block = lava's short spread) and gives Nausea to anything standing in it.
 */
public class BlockFluidShit extends BlockFluidClassic {

    @SideOnly(Side.CLIENT)
    private IIcon iconStill;
    @SideOnly(Side.CLIENT)
    private IIcon iconFlow;

    public BlockFluidShit(Fluid fluid) {
        super(fluid, Material.water);
        setBlockName("shitFluid");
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
        iconStill = reg.registerIcon(GleegTech.MODID + ":shit_still");
        iconFlow = reg.registerIcon(GleegTech.MODID + ":shit_flow");
        ModFluids.shit.setIcons(iconStill, iconFlow);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        super.onEntityCollidedWithBlock(world, x, y, z, entity);
        if (world.isRemote || !(entity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        PotionEffect current = living.getActivePotionEffect(Potion.confusion);
        // only (re)apply when running low, so we don't spam effect packets every tick
        if (current == null || current.getDuration() < 100) {
            living.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
        }
    }
}
