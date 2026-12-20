package eclipse.ui;

import arc.*;
import arc.files.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.orecrusher.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.production.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.regex.*;
import java.util.stream.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** The Codex tells the truth: its build examples work, and every page, guide and text it shows exists. */
class CodexTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** Every build example of every visible ECLIPSE crafter, as the Codex shows them. */
    static Stream<Arguments> buildExamples(){
        TestGame.boot();
        Seq<Arguments> all = new Seq<>();
        for(Block b : content.blocks()){
            if(!b.name.startsWith("eclipse-") || !b.isVisible() || !(b instanceof GenericCrafter || b instanceof Separator)) continue;
            for(BuildLayout layout : LayoutGen.examples(b)){
                String recipe = layout.recipe instanceof Recipe r ? " / " + r.output().name.replace("eclipse-", "") : "";
                all.add(Arguments.of(b.name.replace("eclipse-", "") + recipe + ": " + layout.title, layout));
            }
        }
        return StreamSupport.stream(all.spliterator(), false);
    }

    /**
     * The example's schematic (what "Build this" puts on the cursor) placed in a world and fed through its ports: the ore
     * line in the recipe's ratio, liquids from sources, power from a source. It must reach 80% of the rate it states.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("buildExamples")
    void buildExampleReachesItsRate(String name, BuildLayout layout){
        world(layout.w + 16, layout.h + 16);
        //a learned recipe's example assumes the team has already made it on its separate line
        if(layout.recipe instanceof Recipe r && r.learned) Milestones.reach(Team.sharded, r.route());

        Schematic s = layout.schematic();
        Point2 o = layout.origin();
        int cx = 8 + s.width / 2, cy = 8 + s.height / 2;
        Schematics.place(s, cx, cy, Team.sharded);
        //layout tile -> world tile
        int ox = cx - s.width / 2 - o.x, oy = cy - s.height / 2 - o.y;
        for(BuildLayout.Part p : layout.parts){
            Tile t = world.tile(p.x + ox, p.y + oy);
            assertTrue(t != null && t.block() == p.block, () -> "could not place " + p.block.name + " at " + p.x + "," + p.y);
        }

        Building feed = null, feedSource = null;
        Item[] cycle = null;
        Seq<Building> outputs = new Seq<>();
        for(BuildLayout.Port port : layout.ports){
            int x = port.x + ox, y = port.y + oy;
            Tile t = world.tile(x, y);
            assertNotNull(t, "port outside the world");
            switch(port.kind){
                case items -> {
                    t.setBlock(Blocks.itemSource, Team.sharded, 0);
                    feedSource = t.build;
                    cycle = port.items;
                    for(Point2 d : Geometry.d4){
                        Building n = world.build(x + d.x, y + d.y);
                        if(n != null && n.block != Blocks.itemSource && layout.at(port.x + d.x, port.y + d.y) != null) feed = n;
                    }
                }
                case liquid -> {
                    t.setBlock(Blocks.liquidSource, Team.sharded, 0);
                    t.build.configureAny(port.liquid);
                }
                case output -> outputs.add(outputContainer(layout, port, ox, oy));
                case liquidOutput -> t.setBlock(Blocks.liquidVoid, Team.sharded, 0);
                case excess -> t.setBlock(Blocks.itemVoid, Team.sharded, 0);
                case power -> t.setBlock(Blocks.powerSource, Team.sharded, 0);
            }
        }
        assertFalse(cycle != null && feed == null, "the item port feeds nothing");

        //the example's own machines (not its heaters)
        Seq<Building> machines = new Seq<>();
        for(BuildLayout.Part p : layout.parts){
            Building b = world.build(p.x + ox, p.y + oy);
            if(b instanceof GenericCrafter.GenericCrafterBuild && !(p.block instanceof HeatProducer)) machines.add(b);
        }

        float rate = layout.productRate;
        float craftSeconds = rate > 0f ? 1f / rate : 1f;
        int warm = (int)(60f * Math.max(12f, craftSeconds * 3f)), measure = (int)(60f * Math.max(20f, craftSeconds * 8f));
        //a separator makes one random result per craft: every result counts, against crafts per second
        BuildLayout.Part separator = layout.parts.find(p -> p.block instanceof Separator);
        if(separator != null){
            Separator sep = (Separator)separator.block;
            int sum = 0;
            for(ItemStack st : sep.results) sum += st.amount;
            rate *= sum / (float)sep.results[0].amount;
        }
        int fed = 0, before = 0;
        for(int i = 0; i < warm + measure; i++){
            if(feed != null){
                //the ore line in the recipe's ratio: offer the next item until the belt takes no more this tick
                for(int k = 0; k < 2; k++){
                    Item item = cycle[fed % cycle.length];
                    if(!feed.acceptItem(feedSource, item)) break;
                    feed.handleItem(feedSource, item);
                    fed++;
                }
            }
            step(1);
            if(i == warm - 1) before = collected(outputs, layout, separator != null);
        }

        if(layout.product instanceof Item){
            float got = (collected(outputs, layout, separator != null) - before) / (measure / 60f), stated = rate;
            assertTrue(got >= stated * 0.8f, () -> "makes " + Strings.autoFixed(got, 2) + "/s of the " + Strings.autoFixed(stated, 2) + "/s it states" + statuses(machines));
        }else{
            //a liquid product: every machine must be running
            assertFalse(machines.contains(b -> MachineStatus.of(b).problem()), () -> "a machine stopped" + statuses(machines));
        }
    }

    /** A 2x2 container covering an output port, clear of the layout and every other port. */
    static Building outputContainer(BuildLayout layout, BuildLayout.Port port, int ox, int oy){
        for(int dx = 0; dx >= -1; dx--){
            for(int dy = 0; dy >= -1; dy--){
                boolean clear = true;
                for(int i = 0; i < 2; i++) for(int k = 0; k < 2; k++){
                    int lx = port.x + dx + i, ly = port.y + dy + k;
                    if(layout.at(lx, ly) != null || layout.ports.contains(other -> other != port && other.x == lx && other.y == ly) || world.build(lx + ox, ly + oy) != null) clear = false;
                }
                if(!clear) continue;
                world.tile(port.x + ox + dx, port.y + oy + dy).setBlock(Blocks.container, Team.sharded, 0);
                return world.build(port.x + ox + dx, port.y + oy + dy);
            }
        }
        return fail("no room for an output container at the port " + port.x + "," + port.y);
    }

    static int collected(Seq<Building> outputs, BuildLayout layout, boolean anyItem){
        int n = 0;
        for(Building b : outputs) n += anyItem ? b.items.total() : b.items.get((Item)layout.product);
        return n;
    }

    static String statuses(Seq<Building> machines){
        StringBuilder s = new StringBuilder();
        for(Building b : machines) s.append("\n  ").append(b.block.name).append(": ").append(MachineStatus.of(b).text());
        return s.toString();
    }

    @Test
    void buildThisCarriesEachMachinesRecipeAndThePowerLinks(){
        RecipeCrafter furnace = (RecipeCrafter)BlastFurnace.blastFurnace;
        BuildLayout line = LayoutGen.hotLine(furnace, furnace.recipes.first());
        assertNotNull(line, "no full line for the Blast Furnace's first recipe");
        Schematic s = line.schematic();
        assertEquals(line.parts.size, s.tiles.size, "one schematic tile per layout part");
        assertEquals(3, s.tiles.count(t -> t.block == BlastFurnace.blastFurnace && t.config instanceof String), "furnaces carrying a recipe");
        assertTrue(s.tiles.contains(t -> t.block == Blocks.powerNode && t.config instanceof Point2[] p && p.length > 0), "no power node carries links");
        //nodes link to what is already built, so they must come last
        assertSame(Blocks.powerNode, s.tiles.peek().block, "the last tile placed");
    }

    @Test
    void everyCodexTextTheCodeAsksForExists(){
        Pattern key = Pattern.compile("\"@?(eclipse-(?:wiki|build|production|menu)\\.[a-z0-9.\\-]*[a-z0-9])\"");
        Seq<String> missing = new Seq<>();
        int used = 0;
        for(Fi f : new Fi("src/eclipse/ui").list(".java")){
            Matcher m = key.matcher(f.readString());
            while(m.find()){
                used++;
                if(!Core.bundle.has(m.group(1))) missing.addUnique(m.group(1) + " (" + f.name() + ")");
            }
        }
        //every reason a machine can stop has a fix to suggest
        for(MachineStatus.Kind k : MachineStatus.Kind.values()) if(!Core.bundle.has("eclipse-wiki.fix." + k.name())) missing.add("eclipse-wiki.fix." + k.name());
        for(Category cat : Category.all) if(!Core.bundle.has("eclipse-wiki.cat." + cat.name())) missing.add("eclipse-wiki.cat." + cat.name());
        assertTrue(used > 0, "found no Codex keys in src/eclipse/ui (tests must run from the project folder)");
        assertTrue(missing.isEmpty(), () -> "not in the bundle: " + missing);
    }

    @Test
    void everyEntryHasAPageAndEveryGuideIsComplete(){
        Seq<String> bad = new Seq<>();
        Seq<UnlockableContent> entries = EclipseWiki.entries();
        for(UnlockableContent u : entries) if(WikiTexts.text(u) == null) bad.add(u.name + " has no page text");
        for(WikiTexts.Guide g : WikiTexts.guides()){
            if(!g.header.containsKey("title") || g.text.isEmpty()) bad.add("guide " + g.id + " has no title or text");
            for(String name : g.related) if(!entries.contains(c -> c.name.equals(name))) bad.add("guide " + g.id + " links to unknown " + name);
            boolean icon = g.icon != null && (entries.contains(c -> c.name.equals(g.icon)) || content.block(g.icon) != null
                || Structs.contains(Icon.class.getFields(), f -> f.getName().equals(g.icon)));
            if(!icon) bad.add("guide " + g.id + " has no valid icon (" + g.icon + ")");
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    @Test
    void guidesSplitIntoChaptersWithWorkingCalloutsAndChecklists(){
        Seq<String> bad = new Seq<>();
        for(WikiTexts.Guide g : WikiTexts.guides()){
            for(GuideChapters.Chapter c : GuideChapters.parse(g.title, g.text)){
                if(c.body.isEmpty()) bad.add(g.id + ": chapter '" + c.title + "' is empty");
                for(String para : c.body.split("\n\n")){
                    if(GuideChapters.calloutKind(para.trim()) > 0 && GuideChapters.callout(para.trim()).text.isEmpty()) bad.add(g.id + ": a callout without text");
                }
                for(String check : c.checks) if(GuideChapters.checkBlock(check) == null) bad.add(g.id + ": checklist block " + check.split(" ")[0] + " doesn't exist");
            }
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
        assertTrue(GuideChapters.parse("start", WikiTexts.guide("start").text).contains(c -> c.checks.any()), "Getting Started has no checklist");
    }

    @Test
    void searchingAMaterialFindsItsOreWhatMakesItAndWhatUsesIt(){
        Seq<WikiSearch.Group> groups = WikiSearch.search("nickel", false);
        WikiSearch.Group names = group(groups, "names"), ore = group(groups, "ore"), makes = group(groups, "makes"), uses = group(groups, "uses");
        assertSame(content.item("eclipse-nickel"), names.hits.first().content, "the first name match");
        assertTrue(ore.hits.contains(h -> h.content == content.item("eclipse-pentlandite")), "pentlandite missing from the ore results");
        assertTrue(makes.hits.contains(h -> h.content == OreCrusher.oreCrusher), "the Ore Crusher missing from what makes it");
        assertTrue(uses.hits.contains(h -> h.content == BlastFurnace.blastFurnace), "the Blast Furnace missing from what uses it");
    }

    static WikiSearch.Group group(Seq<WikiSearch.Group> groups, String suffix){
        WikiSearch.Group g = groups.find(x -> x.key.endsWith(suffix));
        assertNotNull(g, () -> "no '" + suffix + "' group in the results");
        return g;
    }

    @Test
    void everyFactionUnitPageSaysWhenItComesAndHowToBeatIt(){
        Seq<String> bad = new Seq<>();
        for(String name : WikiTexts.guide("factions").related){
            UnitType u = content.unit(name);
            if(u == null || GuideChapters.schedule(u).isEmpty()) continue;
            //the two bosses only come in the eclipse event and have their own guide section
            if(WikiTexts.counter(u) == null && !u.name.contains("colossus") && !u.name.contains("leviathan")) bad.add(u.name + " has no counter tip");
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
        assertTrue(GuideChapters.schedule(eclipse.content.units.tide.Tide.lamprey).any(), "the Lamprey's page has no schedule");
        assertTrue(GuideChapters.schedule(UnitTypes.dagger).isEmpty(), "a vanilla unit got a faction schedule");
    }
}
