package com.example.gleegtech.machinery;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import com.example.gleegtech.GleegTech;
import com.example.gleegtech.ModBlocks;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;

@SideOnly(Side.CLIENT)
public class HologramRenderer {

    private static class GhostBlock {
        final int x, y, z;
        final Block block;

        GhostBlock(int x, int y, int z, Block block) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
        }
    }

    private static final List<GhostBlock> GHOSTS = new ArrayList<GhostBlock>();
    private static long expireTime = 0L;
    private static final RenderBlocks RENDER_BLOCKS = new RenderBlocks();

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new HologramRenderer());
    }

    public static void show(int cx, int cy, int cz, int facing) {
        GHOSTS.clear();
        Block bricks = GameRegistry.findBlock(GleegTech.MODID, "shit_solidifier_bricks");
        if (bricks == null) {
            return;
        }

        for (int z = 0; z != 3; z++) {
            for (int y = -1; y != 2; y++) {
                for (int x = -1; x != 2; x++) {
                    if ((x == 0 && y == 0 && z == 0) || (x == 0 && y == 0 && z == 1)) {
                        continue;
                    }
                    Block target = bricks;
                    if (x == -1 && y == 0 && z == 0) {
                        target = ModBlocks.shitInputHatch;
                    } else if (x == 1 && y == 0 && z == 0) {
                        target = ModBlocks.shitOutputHatch;
                    } else if (x == 0 && y == -1 && z == 0) {
                        target = ModBlocks.pfEnergyHatch;
                    }

                    if (target != null) {
                        int wx = cx + ShitSolidifierStructure.transformX(x, z, facing);
                        int wy = cy + y;
                        int wz = cz + ShitSolidifierStructure.transformZ(x, z, facing);
                        GHOSTS.add(new GhostBlock(wx, wy, wz, target));
                    }
                }
            }
        }
        expireTime = System.currentTimeMillis() + 20000L;
    }

    public static void clear() {
        GHOSTS.clear();
        expireTime = 0L;
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (GHOSTS.isEmpty()) {
            return;
        }
        if (System.currentTimeMillis() > expireTime) {
            GHOSTS.clear();
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        EntityPlayer player = mc.thePlayer;
        if (world == null || player == null) {
            return;
        }

        double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * event.partialTicks;
        double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * event.partialTicks;
        double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * event.partialTicks;

        GL11.glPushMatrix();
        GL11.glTranslated(-px, -py, -pz);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_LIGHTING);

        mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);

        boolean hasAny = false;
        for (GhostBlock gb : GHOSTS) {
            if (world.getBlock(gb.x, gb.y, gb.z) == gb.block) {
                continue;
            }
            hasAny = true;
            GL11.glPushMatrix();
            GL11.glTranslated(gb.x + 0.5, gb.y + 0.5, gb.z + 0.5);
            GL11.glScalef(0.75F, 0.75F, 0.75F);
            GL11.glColor4f(0.75F, 0.9F, 1.0F, 0.55F);
            RENDER_BLOCKS.renderBlockAsItem(gb.block, 0, 1.0F);
            GL11.glPopMatrix();
        }

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();

        if (!hasAny) {
            GHOSTS.clear();
        }
    }
}
