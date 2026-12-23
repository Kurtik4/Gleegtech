# GleegTech (Minecraft 1.7.10, Forge 10.13.4.1614)

Mod id `gleegtech`. Optional integrations: **Forestry**, **Botania**, **Erebus**, **Tinkers' Construct**, **The Betweenlands**, **Modular Machinery 1.7.10 v1.1.4**.
GleegTech loads `before:modularmachinery` (needed so MM can see our blocks and machine files).
The jar is a mod **and** a core mod (see "Piss-Flux").

## Building
1. Download the official Forge 1.7.10 MDK (1.7.10-10.13.4.1614), run `gradlew setupDecompWorkspace` (JDK 8).
2. Replace the MDK's `src/` with this project's `src/` and merge `build.gradle` (the `jar { manifest }` block is required).
3. `gradlew build` -> `build/libs/gleegtech-1.3.0.jar`. Put it in `mods/` together with Forestry (and Botania).
4. Dev environment: put Forestry/Botania jars in `eclipse/mods`. `runClient`/`debugClient` already pass
   `-Dfml.coreMods.load=com.example.gleegtech.asm.GleegCorePlugin`. In an IDE run config add that JVM argument yourself (and for a dev server).

## Piss-Flux (PF)
PF is a new energy type with its own API (`com.example.gleegtech.api.pf`: `IPFConnection`, `IPFReceiver`,
`IPFProvider`, `IPFHandler`, `IPFStorage`, `PFStorage` - same shape as RF, different types).

The core mod (`asm/GleegCorePlugin`, `asm/PFClassPatcher`) rewrites every Forestry class as it loads
(constant-pool names `cofh/api/energy/*` -> `gleegtech/api/pf/*`, GUI labels " RF" -> " PF"). Result:
- **All Forestry engines produce PF**: Peat, Biogas, Clockwork, Electrical (EU -> PF).
- **Forestry machines run on PF only**: Analyzer, Bottler, Carpenter, Centrifuge, Fabricator, Fermenter, Squeezer, Still,
  and the Alveary Fan and Heater. Machines and engines no longer connect to RF cables/engines of other mods.
- Modular Machinery ships its own RF classes, so its **Energy Bus** is converted too: it is now the PF hatch (RF no longer charges MM energy buses).
- Engines keep feeding adjacent machines/engines exactly like before (no cables exist for PF yet).
- Stored energy in existing machines is kept (same "Energy" NBT key).
- The Forestry **Generator** block is not an RF engine (it only makes IC2 EU), so it is unchanged.
- Forestry's lang texts that said RF now say PF (`assets/forestry/lang/en_US.lang`).
- The log tells you at startup whether it worked: `Piss-Flux active: ...` or `Piss-Flux is NOT active ...`.
- Debug: start with `-Dgleegtech.pf=false` to leave Forestry on RF.

## Everything else
| Thing | Registry name | Notes |
|---|---|---|
| Piss fluid / bucket | `piss_fluid` / `bucket_piss` | water-like, swimmable |
| Liquid Shit / bucket | `shit_fluid` / `bucket_shit` | lava viscosity + lava spread (4 quanta), Nausea while standing in it |
| Kidney stone, stairs, slabs | `kidney_stone`, `kidney_stone_stairs`, `kidney_stone_slab` | needs diamond pickaxe; **no recipes** (yours to add, examples in `ModRecipes`) |
| Piss Infusing Chalice | `chalice` | 1000 mB piss + 4 white petals thrown on it -> Botania Pure Daisy |

- Piss + water: source -> kidney stone, flowing -> cobblestone.
- Worldgen: 1 in `lakeChance` (30) chunks, 10x10x10 underground lake + shaft + fountain 3 blocks above ground.
- Forestry fermenter: **dirt + piss -> liquid shit** (500 units per dirt, config `shitFermentValue` / `shitFermentModifier`).
  The fermenter still needs its usual fuel item (fertilizer/compost...) in its fuel slot.
- Forestry machine crafting recipes (every Forestry block with a tile entity, engines and alveary parts included) now
  produce **broken** machines: the same item (same look) with a `gleegBroken` tag. They cannot be placed. Throw one into
  a Botania Alfheim Portal to get the working machine. Config: `breakForestryMachines`, `forestryIncludeBlocks`,
  `forestryExcludeBlocks`. The log lists every converted machine. NEI will not show the replaced recipes.

## Textures (`assets/gleegtech/textures/`) - placeholders included, overwrite with yours
`blocks/`: `piss_still`, `piss_flow`, `shit_still`, `shit_flow`, `kidney_stone`, `chalice_top_empty`, `chalice_top_full`, `chalice_side`, `chalice_bottom`
`items/`: `bucket_piss`, `bucket_shit`

## Betweenlands portal
Right-click **any sapling** (vanilla `BlockSapling` or anything in the `treeSapling` ore dictionary) with a **bucket of Liquid Shit**:
the same portal tree the Swamp Talisman creates grows there, and the bucket becomes an empty bucket (creative: kept).
No room -> BL's "no place" message and nothing is used. Without The Betweenlands the bucket behaves normally.

## Tarantula Yolk
- Fluid `tarantula_yolk`, bucket `bucket_yolk`. Flows like overworld lava; **Strength II** while standing in it.
- Forestry **Squeezer**: 1 Erebus Tarantula Egg -> 10 000 mB (= 10 buckets, the squeezer tank's maximum).
  The egg item is found automatically in the Erebus registry; if that fails set `tarantulaEgg=modid:item@meta` in `config/gleegtech.cfg`
  (the log says what it found).

## Shit Solidifier (Modular Machinery)
- **Shit Solidifier Bricks**: bucket of Tarantula Yolk in the middle of the crafting grid, 8 Tinkers' Construct seared bricks around it
  -> 8 bricks (the empty bucket comes back). Works with the *Seared Brick* item (`TConstruct:materials@2`) and the *Seared Bricks* block (`TConstruct:Smeltery@2`).
- Blocks (no crafting recipes, yours to add): `shit_solidifier_bricks`, `shit_input_hatch` (liquid shit in), `shit_output_hatch` (solid shit out),
  `pf_energy_hatch`, `shit_control_panel`.
- Structure (3x3x3, hollow): the control panel is the front-centre block (the MM controller). Front face: input hatch on one side,
  output hatch on the other, PF hatch below the panel; every other shell block is a Shit Solidifier Brick; the centre must be air.
  Build it in any of the 4 horizontal rotations, then right-click the control panel to form it. Right-click it again for MM's screen with status and progress.
- Hatches host Modular Machinery's own tile entities (fluid bus / item bus / energy bus), so MM treats them as its own buses.
  Right-click the input hatch with a Liquid Shit bucket to pour it in; right-click the PF hatch to read the stored PF. Pipes can still push any fluid into the input hatch (MM buses are not fluid-filtered).
- Files written on first start (only when missing, or always with `rewriteMachineryFiles=true`):
  `config/modularmachinery/machines/gleegtech_shit_solidifier.json`, `config/modularmachinery/recipes/gleegtech_solidify_shit.json`.
  Default recipe: 1000 mB liquid shit + 20 PF/t for 200 ticks -> 1 Solid Shit. Edit the JSON to change it.
- The machine is set to "pause" (not reset) when PF runs out, so no shit is lost.
