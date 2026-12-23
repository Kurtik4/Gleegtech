package com.example.gleegtech.machinery;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import com.example.gleegtech.GleegTech;
import com.example.gleegtech.ModBlocks;
import com.example.gleegtech.ModFluids;
import com.example.gleegtech.ModItems;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.api.API;
import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.GuiUsageRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

public class ShitSolidifierNEIHandler extends TemplateRecipeHandler {

    private static final String RECIPE_ID = "gleegtech.shit_solidifier";

    public static void register() {
        if (!Loader.isModLoaded("NotEnoughItems")) {
            return;
        }
        ShitSolidifierNEIHandler handler = new ShitSolidifierNEIHandler();
        GuiCraftingRecipe.registerRecipeHandler(handler);
        GuiUsageRecipe.registerUsageHandler(handler);

        registerCatalystSafe(ModBlocks.shitControlPanel);
        registerCatalystSafe(ModBlocks.shitInputHatch);
        registerCatalystSafe(ModBlocks.shitOutputHatch);
        registerCatalystSafe(ModBlocks.pfEnergyHatch);
        registerCatalystSafe(GameRegistry.findBlock(GleegTech.MODID, "shit_solidifier_bricks"));

        GleegTech.LOG.info("Registered ShitSolidifierNEIHandler in NEI.");
    }

    private static void registerCatalystSafe(Block block) {
        if (block != null) {
            API.addRecipeCatalyst(new ItemStack(block), RECIPE_ID);
        }
    }

    @Override
    public String getRecipeName() {
        return "Shit Solidifier";
    }

    @Override
    public String getGuiTexture() {
        return "textures/gui/container/furnace.png";
    }

    @Override
    public String getOverlayIdentifier() {
        return RECIPE_ID;
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new Rectangle(74, 6, 24, 17), RECIPE_ID));
    }

    private ItemStack getInputDisplayStack() {
        if (ModItems.bucketShit != null) {
            return new ItemStack(ModItems.bucketShit);
        }
        if (ModFluids.shit != null) {
            for (FluidContainerRegistry.FluidContainerData data : FluidContainerRegistry.getRegisteredFluidContainerData()) {
                if (data.fluid != null && data.fluid.getFluid() == ModFluids.shit && data.filledContainer != null) {
                    return data.filledContainer.copy();
                }
            }
        }
        return null;
    }

    private ItemStack getOutputDisplayStack() {
        return ModItems.solidShit != null ? new ItemStack(ModItems.solidShit, 1) : null;
    }

    private boolean isShitFluidContainer(ItemStack stack) {
        if (stack == null || ModFluids.shit == null) {
            return false;
        }
        FluidStack fs = FluidContainerRegistry.getFluidForFilledItem(stack);
        if (fs != null && fs.getFluid() == ModFluids.shit) {
            return true;
        }
        if (stack.getItem() instanceof IFluidContainerItem) {
            FluidStack containerFluid = ((IFluidContainerItem) stack.getItem()).getFluid(stack);
            return containerFluid != null && containerFluid.getFluid() == ModFluids.shit;
        }
        return false;
    }

    private boolean isMultiblockPart(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block == null) {
            return false;
        }
        Block bricks = GameRegistry.findBlock(GleegTech.MODID, "shit_solidifier_bricks");
        return block == ModBlocks.shitControlPanel
                || block == ModBlocks.shitInputHatch
                || block == ModBlocks.shitOutputHatch
                || block == ModBlocks.pfEnergyHatch
                || (bricks != null && block == bricks);
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals(RECIPE_ID) && getClass() == ShitSolidifierNEIHandler.class) {
            ItemStack in = getInputDisplayStack();
            ItemStack out = getOutputDisplayStack();
            if (in != null && out != null) {
                arecipes.add(new CachedSolidifyRecipe(in, out));
            }
        } else {
            super.loadCraftingRecipes(outputId, results);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        ItemStack out = getOutputDisplayStack();
        ItemStack in = getInputDisplayStack();
        if (out != null && in != null && NEIServerUtils.areStacksSameTypeCrafting(out, result)) {
            arecipes.add(new CachedSolidifyRecipe(in, out));
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        ItemStack in = getInputDisplayStack();
        ItemStack out = getOutputDisplayStack();
        if (in == null || out == null) {
            return;
        }
        if (NEIServerUtils.areStacksSameTypeCrafting(in, ingredient)
                || isShitFluidContainer(ingredient)
                || isMultiblockPart(ingredient)) {
            arecipes.add(new CachedSolidifyRecipe(in, out));
        }
    }

    @Override
    public void drawBackground(int recipe) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiDraw.changeTexture(getGuiTexture());
        GuiDraw.drawTexturedModalRect(50, 5, 55, 16, 18, 18);
        GuiDraw.drawTexturedModalRect(74, 6, 79, 34, 24, 17);
        GuiDraw.drawTexturedModalRect(106, 1, 111, 30, 26, 26);
    }

    @Override
    public void drawForeground(int recipe) {
        super.drawForeground(recipe);
        GuiDraw.changeTexture(getGuiTexture());
        int progress = (cycleticks % 40) * 24 / 40;
        GuiDraw.drawTexturedModalRect(74, 6, 176, 14, progress + 1, 17);

        Minecraft mc = Minecraft.getMinecraft();
        mc.fontRenderer.drawString("Fluid: 1000 mB Liquid Shit", 12, 32, 0x404040);
        mc.fontRenderer.drawString("Energy: 4,000 PF (20 PF/t)", 12, 43, 0x404040);
        mc.fontRenderer.drawString("Time: 10.0s (200 ticks)", 12, 54, 0x404040);
    }

    public class CachedSolidifyRecipe extends CachedRecipe {

        private final PositionedStack input;
        private final PositionedStack output;

        public CachedSolidifyRecipe(ItemStack in, ItemStack out) {
            this.input = new PositionedStack(in, 51, 6);
            this.output = new PositionedStack(out, 111, 6);
        }

        @Override
        public PositionedStack getIngredient() {
            return input;
        }

        @Override
        public PositionedStack getResult() {
            return output;
        }

        @Override
        public List<PositionedStack> getOtherStacks() {
            return new ArrayList<PositionedStack>();
        }
    }
}
