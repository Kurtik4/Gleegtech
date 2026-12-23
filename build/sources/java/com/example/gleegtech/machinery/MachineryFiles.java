package com.example.gleegtech.machinery;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;

import com.example.gleegtech.Config;
import com.example.gleegtech.GleegTech;

/**
 * Writes the Shit Solidifier machine + recipe into Modular Machinery's config folder.
 * Must run BEFORE Modular Machinery's preInit (GleegTech loads "before:modularmachinery"), because MM reads
 * those folders and resolves the block names in its own preInit.
 *
 * Layout (local coordinates, controller = origin, the cube extends 2 blocks "behind" it):
 *   front face z=0:  [liquid shit input hatch] [control panel] [solid shit output hatch]
 *                    [       bricks           ] [   bricks   ] [          bricks         ]  (bottom centre: PF hatch)
 *   everything else of the 3x3x3 shell = Shit Solidifier Bricks, centre = air.
 */
public class MachineryFiles {

    private static final String NS = "gleegtech:";

    public static void write(File configDir) {
        if (!MMBridge.isLoaded()) {
            return;
        }
        File root = new File(configDir, "modularmachinery");
        File machines = new File(root, "machines");
        File recipes = new File(root, "recipes");
        machines.mkdirs();
        recipes.mkdirs();
        writeFile(new File(machines, "gleegtech_shit_solidifier.json"), machineJson());
        writeFile(new File(recipes, "gleegtech_solidify_shit.json"), recipeJson());
    }

    private static void writeFile(File file, String content) {
        if (file.exists() && !Config.rewriteMachineryFiles) {
            return;
        }
        Writer w = null;
        try {
            w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
            w.write(content);
            GleegTech.LOG.info("Wrote " + file.getPath());
        } catch (IOException e) {
            GleegTech.LOG.error("Could not write " + file.getPath(), e);
        } finally {
            if (w != null) {
                try {
                    w.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    static String machineJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"registryname\": \"").append(MMBridge.MACHINE_NAME).append("\",\n");
        sb.append("  \"localizedname\": \"Shit Solidifier\",\n");
        sb.append("  \"parts\": [\n");
        boolean first = true;
        for (int z = 0; z <= 2; z++) {
            for (int y = -1; y <= 1; y++) {
                for (int x = -1; x <= 1; x++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue; // контроллер (панель управления)
                    }
                    String element;
                    if (x == 0 && y == 0 && z == 1) {
                        element = "\"minecraft:air\""; // полый центр 1x1x1
                    } else if (x == -1 && y == 0 && z == 0) {
                        element = "\"" + NS + "shit_input_hatch\""; // слева от контроллера
                    } else if (x == 1 && y == 0 && z == 0) {
                        element = "\"" + NS + "shit_output_hatch\""; // справа от контроллера
                    } else if (x == 0 && y == -1 && z == 0) {
                        element = "\"" + NS + "pf_energy_hatch\""; // снизу под контроллером
                    } else {
                        element = "\"" + NS + "shit_solidifier_bricks\""; // остальной корпус
                    }
                    if (!first) {
                        sb.append(",\n");
                    }
                    first = false;
                    sb.append("    {\n")
                            .append("      \"x\": ").append(x).append(",\n")
                            .append("      \"y\": ").append(y).append(",\n")
                            .append("      \"z\": ").append(z).append(",\n")
                            .append("      \"elements\": ").append(element).append("\n")
                            .append("    }");
                }
            }
        }
        sb.append("\n  ]\n}\n");
        return sb.toString();
    }

    static String recipeJson() {
        return "{\n"
                + "  \"machine\": \"" + MMBridge.MACHINE_NAME + "\",\n"
                + "  \"registryName\": \"solidify_shit\",\n"
                + "  \"recipeTime\": 200,\n"
                + "  \"requirements\": [\n"
                + "    { \"type\": \"modularmachinery:fluid\", \"io-type\": \"input\", \"fluid\": \"shit\", \"amount\": 1000 },\n"
                + "    { \"type\": \"modularmachinery:energy\", \"io-type\": \"input\", \"energyPerTick\": 20 },\n"
                + "    { \"type\": \"modularmachinery:item\", \"io-type\": \"output\", \"item\": \"" + NS
                + "solid_shit\", \"amount\": 1 }\n"
                + "  ]\n"
                + "}\n";
    }

}
