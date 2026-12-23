    package com.example.gleegtech.machinery;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import com.example.gleegtech.GleegTech;
import com.example.gleegtech.ModFluids;
import com.example.gleegtech.ModItems;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidStack;

public class MMBridge {

    public static final String MOD_ID = "modularmachinery";
    public static final String MACHINE_NAME = "shit_solidifier";

    private static final String TILES = "hellfirepvp.modularmachinery.common.tiles.";
    private static final String MULTIBLOCK = "hellfirepvp.modularmachinery.common.multiblock.";
    private static final String CRAFTING = "hellfirepvp.modularmachinery.common.crafting.";

    private static boolean resolved;
    private static boolean ok;

    private static Class controllerClass;
    private static Constructor controllerCtor;
    private static Constructor itemBusCtor;
    private static Constructor fluidBusCtor;
    private static Constructor energyBusCtor;
    private static Method isFormed;
    private static Method tryForm;
    private static Method breakMulti;
    private static Method comparator;
    private static Method getActiveRecipe;
    private static Field progressField;
    private static Field totalProgressField;

    private static Field itemBusesField;
    private static Field fluidBusesField;
    private static Field energyBusesField;
    private static Field facingField;
    private static Field machineNameField;
    private static Method formMachineMethod;
    private static Method getMachineMethod;
    private static Object registryInstance;

    private static int guiController = 0;
    private static int guiItemBus = 1;
    private static Object modInstance;

    public static boolean isLoaded() {
        return Loader.isModLoaded(MOD_ID);
    }

    private static synchronized boolean resolve() {
        if (resolved) {
            return ok;
        }
        resolved = true;
        if (!isLoaded()) {
            return false;
        }
        try {
            controllerClass = Class.forName(TILES + "TileController");
            controllerCtor = controllerClass.getConstructor();
            isFormed = controllerClass.getMethod("isFormed");
            tryForm = controllerClass.getMethod("tryFormMultiblock", EntityPlayer.class);
            breakMulti = controllerClass.getMethod("breakMultiblock");
            comparator = controllerClass.getMethod("getComparatorOutput");
            getActiveRecipe = controllerClass.getMethod("getActiveRecipe");

            progressField = controllerClass.getDeclaredField("progress");
            progressField.setAccessible(true);
            totalProgressField = controllerClass.getDeclaredField("totalProgress");
            totalProgressField.setAccessible(true);

            itemBusesField = controllerClass.getDeclaredField("itemBuses");
            itemBusesField.setAccessible(true);
            fluidBusesField = controllerClass.getDeclaredField("fluidBuses");
            fluidBusesField.setAccessible(true);
            energyBusesField = controllerClass.getDeclaredField("energyBuses");
            energyBusesField.setAccessible(true);
            facingField = controllerClass.getDeclaredField("facing");
            facingField.setAccessible(true);
            machineNameField = controllerClass.getDeclaredField("machineName");
            machineNameField.setAccessible(true);

            Class dynMachineClass = Class.forName(MULTIBLOCK + "DynamicMachine");
            formMachineMethod = controllerClass.getDeclaredMethod("formMachine", dynMachineClass, int.class);
            formMachineMethod.setAccessible(true);

            Class machineRegClass = Class.forName(MULTIBLOCK + "MachineRegistry");
            registryInstance = machineRegClass.getField("instance").get(null);
            getMachineMethod = machineRegClass.getMethod("getMachine", String.class);

            itemBusCtor = Class.forName(TILES + "TileItemBus").getConstructor(boolean.class);
            fluidBusCtor = Class.forName(TILES + "TileFluidBus").getConstructor(boolean.class);
            energyBusCtor = Class.forName(TILES + "TileEnergyBus").getConstructor(boolean.class);

            Class gui = Class.forName("hellfirepvp.modularmachinery.common.GuiHandler");
            guiController = gui.getField("GUI_CONTROLLER").getInt(null);
            guiItemBus = gui.getField("GUI_ITEM_BUS").getInt(null);

            ModContainer container = Loader.instance().getIndexedModList().get(MOD_ID);
            modInstance = container == null ? null : container.getMod();
            ok = modInstance != null;
            if (!ok) {
                GleegTech.LOG.error("Modular Machinery is loaded but its mod instance could not be found");
            }
        } catch (Throwable t) {
            ok = false;
            GleegTech.LOG.error("Modular Machinery 1.7.10 v1.1.4 was not found or is a different version: "
                    + "the Shit Solidifier blocks will not work", t);
        }
        return ok;
    }

    public static void validate() {
        if (!isLoaded()) {
            GleegTech.LOG.info("Modular Machinery not installed: the Shit Solidifier multiblock is disabled.");
            return;
        }
        if (resolve()) {
            GleegTech.LOG.info("Modular Machinery found: Shit Solidifier hatches and control panel are active.");
        }
    }

    private static TileEntity create(Constructor ctor, Object... args) {
        if (!resolve()) {
            return null;
        }
        try {
            return (TileEntity) ctor.newInstance(args);
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not create a Modular Machinery tile entity", t);
            return null;
        }
    }

    public static TileEntity newController() {
        return resolve() ? create(controllerCtor) : null;
    }

    public static TileEntity newItemBus(boolean output) {
        return resolve() ? create(itemBusCtor, Boolean.valueOf(output)) : null;
    }

    public static TileEntity newFluidBus(boolean output) {
        return resolve() ? create(fluidBusCtor, Boolean.valueOf(output)) : null;
    }

    public static TileEntity newEnergyBus(boolean output) {
        return resolve() ? create(energyBusCtor, Boolean.valueOf(output)) : null;
    }

    public static boolean isController(TileEntity te) {
        return te != null && resolve() && controllerClass.isInstance(te);
    }

    public static boolean isFormed(TileEntity te) {
        try {
            return ((Boolean) isFormed.invoke(te)).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void tryForm(TileEntity te, EntityPlayer player) {
        try {
            tryForm.invoke(te, player);
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not form the multiblock", t);
        }
    }

    public static void breakMultiblock(TileEntity te) {
        try {
            breakMulti.invoke(te);
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not break the multiblock", t);
        }
    }

    public static int comparator(TileEntity te) {
        try {
            return ((Integer) comparator.invoke(te)).intValue();
        } catch (Throwable t) {
            return 0;
        }
    }

    @SuppressWarnings("rawtypes")
    public static void rebindBusesIfEmpty(TileEntity te) {
        if (!isController(te) || te.getWorldObj() == null || te.getWorldObj().isRemote || !isFormed(te)) {
            return;
        }
        try {
            List items = (List) itemBusesField.get(te);
            List fluids = (List) fluidBusesField.get(te);
            List energies = (List) energyBusesField.get(te);

            if ((items == null || items.isEmpty())
                    && (fluids == null || fluids.isEmpty())
                    && (energies == null || energies.isEmpty())) {
                String mName = (String) machineNameField.get(te);
                int savedFacing = facingField.getInt(te);
                if (mName != null && !mName.isEmpty()) {
                    Object machine = getMachineMethod.invoke(registryInstance, mName);
                    if (machine != null) {
                        formMachineMethod.invoke(te, machine, Integer.valueOf(savedFacing));
                        te.getWorldObj().markBlockForUpdate(te.xCoord, te.yCoord, te.zCoord);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void sanitizeController(TileEntity te) {
        if (!isController(te) || te.getWorldObj() == null || te.getWorldObj().isRemote) {
            return;
        }
        try {
            Object recipe = getActiveRecipe.invoke(te);
            if (recipe == null) {
                int p = progressField.getInt(te);
                int tp = totalProgressField.getInt(te);
                if (p != 0 || tp != 0) {
                    progressField.setInt(te, 0);
                    totalProgressField.setInt(te, 0);
                    te.getWorldObj().markBlockForUpdate(te.xCoord, te.yCoord, te.zCoord);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static Object modInstance() {
        return resolve() ? modInstance : null;
    }

    public static int guiController() {
        return guiController;
    }

    public static int guiItemBus() {
        return guiItemBus;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void configureMachine() {
        if (!resolve()) {
            return;
        }
        try {
            Object machine = getMachineMethod.invoke(registryInstance, MACHINE_NAME);
            if (machine == null) {
                GleegTech.LOG.error("The machine '" + MACHINE_NAME + "' was not loaded by Modular Machinery. Check "
                        + "config/modularmachinery/machines/gleegtech_shit_solidifier.json and the log above.");
                return;
            }
            Class action = Class.forName(MULTIBLOCK + "DynamicMachine$FailureAction");
            Object still = Enum.valueOf(action, "STILL");
            machine.getClass().getMethod("setFailureAction", action).invoke(machine, still);

            Class regClass = Class.forName(CRAFTING + "RecipeRegistry");
            Object regInst = regClass.getField("instance").get(null);
            regClass.getMethod("removeRecipe", String.class).invoke(regInst, "solidify_shit");

            if (ModFluids.shit != null && ModItems.solidShit != null) {
                Class ioTypeClass = Class.forName(CRAFTING + "ComponentRequirement$IOType");
                Object ioInput = Enum.valueOf(ioTypeClass, "INPUT");
                Object ioOutput = Enum.valueOf(ioTypeClass, "OUTPUT");

                List reqs = new ArrayList();

                Class reqFluidClass = Class.forName(CRAFTING + "RequirementFluid");
                reqs.add(reqFluidClass.getConstructor(ioTypeClass, FluidStack.class)
                        .newInstance(ioInput, new FluidStack(ModFluids.shit, 1000)));

                Class reqEnergyClass = Class.forName(CRAFTING + "RequirementEnergy");
                reqs.add(reqEnergyClass.getConstructor(ioTypeClass, int.class)
                        .newInstance(ioInput, Integer.valueOf(20)));

                Class reqItemClass = Class.forName(CRAFTING + "RequirementItem");
                reqs.add(reqItemClass.getConstructor(ioTypeClass, ItemStack.class)
                        .newInstance(ioOutput, new ItemStack(ModItems.solidShit, 1)));

                Class recipeClass = Class.forName(CRAFTING + "MachineRecipe");
                Object recipe = recipeClass.getConstructor(String.class, String.class, int.class, List.class)
                        .newInstance(MACHINE_NAME, "solidify_shit", Integer.valueOf(200), reqs);
                regClass.getMethod("registerRecipe", recipeClass).invoke(regInst, recipe);
                GleegTech.LOG.info("Shit Solidifier recipe registered directly in RecipeRegistry.");
            }
        } catch (Throwable t) {
            GleegTech.LOG.error("Could not configure the Shit Solidifier machine", t);
        }
    }
}
