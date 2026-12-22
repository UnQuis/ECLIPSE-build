package eclipse.content;

import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.drills.carbidedrill.*;
import eclipse.content.machines.*;
import eclipse.content.machines.stampmill.*;
import eclipse.content.machines.vacuumfreezer.*;
import eclipse.content.materials.*;
import eclipse.content.materials.copper.*;
import eclipse.content.materials.electronics.*;
import eclipse.content.materials.machineparts.*;
import eclipse.content.materials.polymers.*;
import eclipse.content.materials.superalloy.*;
import eclipse.content.materials.titanium.*;
import eclipse.content.turrets.orbitalweaponsplatform.*;
import eclipse.qol.production.*;
import eclipse.setup.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.production.*;
import mindustry.world.meta.*;
import org.junit.jupiter.api.*;

import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Design rules every piece of ECLIPSE content follows. Read from the loaded content; no world needed. */
class ContentRulesTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** ECLIPSE content a player builds: not terrain, ores or sandbox-only blocks. */
    static Seq<Block> buildings(){
        return content.blocks().select(b -> b.name.startsWith("eclipse-") && b.buildVisibility == BuildVisibility.shown);
    }

    @Test
    void everyBuildingHasABuildCost(){
        //the Stamp Mill is free on purpose: a game that starts with an empty core must be able to build it
        Seq<String> free = buildings().select(b -> b.requirements.length == 0 && b != StampMill.stampMill).map(b -> b.name);
        assertTrue(free.isEmpty(), () -> "no build cost: " + free);
    }

    @Test
    void buildingCostsUseAtMostSixDifferentItems(){
        Seq<String> tooMany = buildings().select(b -> b.requirements.length > 6).map(b -> b.name + " (" + b.requirements.length + ")");
        assertTrue(tooMany.isEmpty(), () -> "more than 6 items in the cost: " + tooMany);
    }

    @Test
    void everyBuildingCanBeResearched(){
        //a block left out of the tech tree can never be built in the campaign, and nothing else notices
        Seq<String> missing = buildings().select(b -> !TechTree.all.contains(n -> n.content == b)).map(b -> b.name);
        assertTrue(missing.isEmpty(), () -> "not in the tech tree: " + missing);
    }

    @Test
    void contentSitsNextToItsVanillaCounterpartInTheMenus(){
        Seq<String> bad = new Seq<>();
        for(ContentType type : new ContentType[]{ContentType.block, ContentType.item, ContentType.liquid}){
            Seq<Content> all = content.getBy(type);
            for(int i = 0; i < all.size; i++){
                Content c = all.get(i);
                if(c.id != i) bad.add(c + " has id " + c.id + " at position " + i);
                if(c instanceof MappableContent m && m.name.startsWith("eclipse-") && !(c instanceof AugmentModule) && !MenuOrder.isPlaced(c)){
                    bad.add(m.name + " has no place in MenuOrder");
                }
            }
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    @Test
    void everyMaterialIsShownOnSerpulo(){
        //content under an Erekir tech node shows on Erekir only, and vanilla item pickers (sorters) leave it out elsewhere
        Seq<String> hidden = new Seq<UnlockableContent>().addAll(content.items()).addAll(content.liquids())
            .select(c -> c.name.startsWith("eclipse-") && !c.isHidden() && !c.isOnPlanet(Planets.serpulo)).map(c -> c.name);
        assertTrue(hidden.isEmpty(), () -> "shown on Erekir only: " + hidden);
    }

    @Test
    void nothingIsMadeOnlyByErekirRecipes(){
        //no planet locks: an Erekir recipe is a second route, never the only one
        Seq<Recipe> erekir = new Seq<>();
        for(Block b : content.blocks()) if(b instanceof RecipeCrafter rc) erekir.addAll(rc.recipes.select(r -> r.erekir));
        assertFalse(erekir.isEmpty(), "no recipe is tagged erekir; this test has nothing to check");
        Seq<String> locked = new Seq<>();
        for(Recipe r : erekir){
            boolean elsewhere = content.blocks().contains(b -> MachineIO.jobs(b).contains(job -> (Recipe.of(job) == null || !Recipe.of(job).erekir) && job.makes(r.output())));
            if(!elsewhere) locked.addUnique(r.output().name);
        }
        assertTrue(locked.isEmpty(), () -> "made only by Erekir recipes: " + locked);
    }

    @Test
    void bridgesWithoutAPowerCostDoNotLinkToPower(){
        Seq<String> powered = buildings().select(b -> b instanceof ItemBridge && b.hasPower && b.consPower == null).map(b -> b.name);
        assertTrue(powered.isEmpty(), () -> "link to power nodes but use no power: " + powered);
    }

    @Test
    void componentMakersOnlyCostEarlierComponents(){
        //the component ladder: a machine that makes a component can't cost that component or a later one
        Item[] tiers = {Copper.copperGear, Copper.copperWire, Titanium.titaniumRod, Titanium.titaniumGear, MachineParts.pressureCasing,
            MachineParts.industrialBearing, Electronics.circuitBoard, Superalloy.superalloyFrame, MachineParts.precisionComponent,
            Electronics.controlUnit, MachineParts.experimentalCore};
        Seq<String> bad = new Seq<>();
        for(int i = 0; i < tiers.length; i++){
            Item component = tiers[i];
            Seq<Block> makers = content.blocks().select(b -> MachineIO.jobs(b).contains(job -> job.out.contains(s -> s.item == component)));
            if(makers.isEmpty()) bad.add("nothing makes " + component.name);
            for(Block maker : makers){
                for(ItemStack cost : maker.requirements){
                    for(int j = i; j < tiers.length; j++) if(cost.item == tiers[j]) bad.add(maker.name + " makes " + component.name + " but costs " + tiers[j].name);
                }
            }
        }
        //late vanilla buildings need components too
        for(Block b : new Block[]{Blocks.blastDrill, Blocks.thoriumReactor, Blocks.impactReactor, Blocks.largeSolarPanel}){
            if(!Structs.contains(b.requirements, r -> Structs.contains(tiers, r.item))) bad.add(b.name + " has no ECLIPSE component in its cost");
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    @Test
    void longChainMaterialsComeTwoPerCraft(){
        //these end long chains; at one per craft they cost several times more than any other material of their stage
        Seq<String> bad = new Seq<>();
        for(Item item : new Item[]{Polymers.epoxyResin, Polymers.carbonComposite, Electronics.circuitBoard}){
            Seq<MachineIO> jobs = content.blocks().flatMap(MachineIO::jobs).select(job -> job.makes(item));
            if(jobs.isEmpty()) bad.add("nothing makes " + item.name);
            for(MachineIO job : jobs) if(!job.out.contains(s -> s.item == item && s.amount >= 2)) bad.add("only one " + item.name + " per craft");
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    @Test
    void upgradeModulesHaveARecipeWithTheirTiersComponent(){
        Seq<String> bad = new Seq<>();
        for(Item item : content.items()){
            if(!(item instanceof AugmentModule m)) continue;
            if(m.tier < 1 || m.tier > 5) bad.add(m.name + " has tier " + m.tier);
            Item part = m.tier <= 1 ? Copper.copperGear : m.tier == 2 ? Titanium.titaniumGear : m.tier == 3 ? MachineParts.precisionComponent : MachineParts.experimentalCore;
            if(!Structs.contains(m.recipe, s -> s.item == part)) bad.add(m.name + " (tier " + m.tier + ") has no " + part.name + " in its recipe");
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    /** Process steps whose only job is the next step, so they need just one use. */
    static final ObjectSet<String> intermediates = ObjectSet.with(
        "eclipse-alumina", "eclipse-thorium-fuel-rod", "eclipse-spent-fuel-rod", "eclipse-enzyme-extract", "eclipse-crushed-ore",
        "eclipse-hot-superalloy", "eclipse-hot-tungsten-carbide", "eclipse-hot-aluminium", "eclipse-hot-surge-superalloy", "eclipse-hot-titanium",
        "eclipse-hot-silicon", "eclipse-hot-metaglass", "eclipse-hot-reinforced-glass", "eclipse-red-mud", "eclipse-bauxite",
        "eclipse-ammonium-hexachloroplatinate", "eclipse-ammonium-chloride", "eclipse-ferric-chloride", "eclipse-spent-alumina",
        "eclipse-anode-slime", "eclipse-insoluble-residue", "eclipse-lead-chloride", "eclipse-titanium-dioxide", "eclipse-thorium-nitrate",
        "eclipse-beryllium-hydroxide", "eclipse-tungsten-trioxide", "eclipse-molybdenum-trioxide", "eclipse-neodymium-oxide",
        "eclipse-neodymium", "eclipse-gypsum", "eclipse-cryolite", "eclipse-chitosan"
    );

    /** Every way a material is used: building costs, each recipe that takes it, ammo and boosters, module recipes, fuel, coolant. */
    static ObjectSet<String> usesOf(UnlockableContent mat){
        ObjectSet<String> uses = new ObjectSet<>();
        for(Block b : content.blocks()){
            if(mat instanceof Item item && Structs.contains(b.requirements, s -> s.item == item)) uses.add("cost of " + b.name);
            boolean byRecipe = false;
            for(MachineIO job : MachineIO.jobs(b)){
                if(job.needs(mat)){
                    uses.add(b.name + " making " + job.product());
                    byRecipe = true;
                }
            }
            if(!byRecipe && MaterialUse.uses(b, mat)) uses.add(b.name);
            if(b instanceof RecipeCrafter rc && rc.crucible == mat) uses.add("crucible of " + b.name);
            //the platform takes propellants through burns(), which MaterialUse doesn't read
            if(b instanceof OrbitalPlatform op && mat instanceof Liquid l && op.burns(l)) uses.add("propellant of " + b.name);
        }
        if(content.items().contains(i -> i instanceof AugmentModule m && Structs.contains(m.recipe, s -> s.item == mat))) uses.add("modules");
        if(mat instanceof Item item && item.flammability >= 0.5f) uses.add("fuel");
        if(mat instanceof Liquid liquid && liquid.coolant) uses.add("coolant");
        return uses;
    }

    @Test
    void everyItemHasTwoUsesAndEveryLiquidOne(){
        Seq<String> bad = new Seq<>();
        for(Item i : content.items()){
            if(!i.name.startsWith("eclipse-") || i instanceof AugmentModule || intermediates.contains(i.name)) continue;
            ObjectSet<String> uses = usesOf(i);
            if(uses.size < 2) bad.add(i.name + " " + uses.toSeq());
        }
        for(Liquid l : content.liquids()){
            if(l.name.startsWith("eclipse-") && usesOf(l).isEmpty()) bad.add(l.name + " []");
        }
        assertTrue(bad.isEmpty(), () -> "too few uses:\n" + bad.toString("\n"));
    }

    @Test
    void theVacuumFreezerCanBeBuiltWithoutAnyHotMetal(){
        //free play: the freezer and the cryofluid it needs can't depend on hot metals only the freezer makes
        ObjectSet<Item> have = obtainableWithout(VacuumFreezer.vacuumFreezer);
        Seq<String> missing = new Seq<>();
        for(ItemStack s : VacuumFreezer.vacuumFreezer.requirements) if(!have.contains(s.item)) missing.add(s.item.name);
        for(ItemStack s : Blocks.cryofluidMixer.requirements) if(!have.contains(s.item)) missing.add("cryofluid mixer: " + s.item.name);
        assertTrue(missing.isEmpty(), () -> "can't be had without the freezer: " + missing);
    }

    /**
     * Items a player can get on a Serpulo map without the given blocks: vanilla items, ore drops, and, until nothing
     * changes, whatever a buildable machine makes from items already obtainable. Liquids count as obtainable.
     */
    static ObjectSet<Item> obtainableWithout(Block... banned){
        ObjectSet<Item> have = new ObjectSet<>();
        for(Item i : content.items()) if(!i.name.startsWith("eclipse-")) have.add(i);
        for(Block b : content.blocks()) if(b instanceof OreBlock o && o.itemDrop != null) have.add(o.itemDrop);
        boolean changed = true;
        while(changed){
            changed = false;
            for(Block b : content.blocks()){
                if(Structs.contains(banned, b) || Structs.contains(b.requirements, s -> !have.contains(s.item))) continue;
                for(MachineIO job : MachineIO.jobs(b)){
                    if(job.in.contains(s -> !have.contains(s.item)) || (job.catalyst != null && !have.contains(job.catalyst))) continue;
                    for(ItemStack s : job.out) if(have.add(s.item)) changed = true;
                }
            }
        }
        return have;
    }

    @Test
    void tideWeaponsKeepTheStatsTheirHelpersGaveThem(){
        //regression: a field shadowed inside {{ }} once reset reload, lifetime and damage to the defaults
        int seen = 0;
        Seq<String> bad = new Seq<>();
        for(UnitType u : content.units()){
            if(!u.name.startsWith("eclipse-")) continue;
            for(Weapon w : u.weapons){
                BulletType b = w.bullet;
                boolean liquid = b instanceof LiquidBulletType, arc = b instanceof LightningBulletType;
                if(!liquid && !arc && !(b instanceof eclipse.content.units.tide.TorpedoBulletType) && !(b instanceof eclipse.content.turrets.MineBulletType)) continue;
                seen++;
                if(w.reload <= 1f) bad.add(u.name + " fires every frame");
                else if(!arc && b.lifetime <= 0f) bad.add(u.name + " bullet has no lifetime");
                else if((liquid || arc) && b.damage <= 1f) bad.add(u.name + " bullet kept the default damage");
            }
        }
        assertTrue(seen > 0, "no Tide liquid, lightning, torpedo or mine weapons found");
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    @Test
    void everyMachineHasAWorkingSound(){
        Seq<String> silent = buildings().select(b -> (b instanceof GenericCrafter || b instanceof Separator || b instanceof ModuleAssembler || b instanceof ModuleRecycler
            || (b instanceof mindustry.world.blocks.power.PowerGenerator && !(b instanceof eclipse.content.support.worldengine.WorldEngine)))
            && (Polish.kindOf(b) == null || b.ambientSound == mindustry.gen.Sounds.none)).map(b -> b.name);
        assertTrue(silent.isEmpty(), () -> "no working sound: " + silent);
        //the sound pass must not take Thermal Recovery away from a smelter
        assertFalse(Polish.smelters.isEmpty(), "no smelters recorded");
        Seq<String> lost = Polish.smelters.toSeq().select(b -> !AugmentContent.hotMachines.get(b)).map(b -> b.name);
        assertTrue(lost.isEmpty(), () -> "smelters without Thermal Recovery: " + lost);
    }

    @Test
    void theCarbideDrillSitsBetweenTheLaserAndAirblastDrills(){
        //balance (2026-11-25): level with the 4x4 airblast drill on the same ore, clearly above the laser drill of its size
        Drill carbide = (Drill)CarbideDrill.carbideDrill, airblast = (Drill)Blocks.blastDrill, laser = (Drill)Blocks.laserDrill;
        for(Item ore : new Item[]{Items.copper, Items.titanium, Items.thorium, EclipseItems.tungsten}){
            float c = rate(carbide, ore), a = rate(airblast, ore), l = rate(laser, ore);
            assertTrue(c >= l * 1.5f, () -> "on " + ore.name + " the carbide drill (" + Strings.fixed(c, 2) + "/s) is not clearly faster than the laser drill (" + Strings.fixed(l, 2) + "/s)");
            assertTrue(c <= a * 1.05f, () -> "on " + ore.name + " the carbide drill (" + Strings.fixed(c, 2) + "/s) out-mines the airblast drill (" + Strings.fixed(a, 2) + "/s)");
        }
    }

    /** Items per second of a drill fully on one ore, without water, as the game computes it. */
    static float rate(Drill d, Item item){
        return 60f / d.getDrillTime(item) * d.size * d.size;
    }
}
