package eclipse.defs;

import arc.struct.*;
import arc.util.*;
import mindustry.ctype.*;
import mindustry.world.*;

import static mindustry.Vars.*;

/**
 * Everything defined in its own folder (one {@link BlockDefinition} or {@link ContentFamily} per folder under
 * src/eclipse/content/materials/, machines/, turrets/ and the others), made and looked up from here. DefinitionList, which lists
 * them, is written by build.ps1 from the folders.
 */
public class Definitions{
    /** Every block definition, material family and other family, in the order the build listed their folders. */
    public static final Seq<BlockDefinition> blocks = new Seq<>();
    public static final Seq<MaterialFamily> materialFamilies = new Seq<>();
    public static final Seq<ContentFamily> families = new Seq<>();
    static final ObjectMap<Block, BlockDefinition> byBlock = new ObjectMap<>();
    /** The wiki page of everything these files define. */
    static final ObjectMap<UnlockableContent, String> wikis = new ObjectMap<>();
    /** Content whose wiki page is its own, not shared with the rest of its family (module tiers share theirs). */
    static final ObjectSet<UnlockableContent> ownWiki = new ObjectSet<>();
    /** Module tiers sharing a page: each tier's first tier, which names the page (translations key it by that name). */
    static final ObjectMap<UnlockableContent, UnlockableContent> wikiOwners = new ObjectMap<>();
    /** How to beat each enemy unit a unit line defines. */
    static final ObjectMap<UnlockableContent, String> counters = new ObjectMap<>();

    /** Makes every item, liquid and ore (the material families); runs before any other ECLIPSE content. */
    public static void loadMaterials(){
        for(MaterialFamily family : DefinitionList.materialFamilies()){
            load(family);
            materialFamilies.add(family);
        }
    }

    /** Makes the other families (unit lines, module families, sets of blocks), then the blocks: some blocks build those units. */
    public static void load(){
        for(ContentFamily family : DefinitionList.families()){
            load(family);
            families.add(family);
        }
        for(BlockDefinition d : DefinitionList.blocks()){
            Block b = d.create();
            d.check(b);
            b.localizedName = d.name;
            b.description = d.description;
            d.block = b;
            blocks.add(d);
            byBlock.put(b, d);
            wikis.put(b, d.wiki);
            ownWiki.add(b);
        }
    }

    static void load(ContentFamily family){
        family.create();
        UnlockableContent first = null;
        for(ObjectMap.Entry<String, ContentFamily.Texts> e : family.texts){
            UnlockableContent c = named("eclipse-" + e.key);
            if(c == null) throw new IllegalStateException("ECLIPSE: " + family.getClass().getSimpleName() + " has texts for content it doesn't make: " + e.key);
            c.localizedName = e.value.name;
            if(!e.value.description.isEmpty()) c.description = e.value.description;
            wikis.put(c, family.wikiOf(e.key));
            if(!family.sharesWiki()){
                ownWiki.add(c);
            }else{
                if(first == null) first = c;
                wikiOwners.put(c, first);
            }
        }
        for(ObjectMap.Entry<UnlockableContent, String> e : family.vanillaWikis){
            wikis.put(e.key, e.value);
            ownWiki.add(e.key);
        }
        if(family instanceof UnitLine line){
            for(ObjectMap.Entry<String, String> e : line.counters){
                UnlockableContent c = named("eclipse-" + e.key);
                if(c == null) throw new IllegalStateException("ECLIPSE: " + family.getClass().getSimpleName() + " has a counter for a unit it doesn't make: " + e.key);
                counters.put(c, e.value);
            }
        }
    }

    static @Nullable UnlockableContent named(String name){
        if(content.item(name) != null) return content.item(name);
        if(content.liquid(name) != null) return content.liquid(name);
        if(content.unit(name) != null) return content.unit(name);
        if(content.statusEffect(name) != null) return content.statusEffect(name);
        if(content.planet(name) != null) return content.planet(name);
        return content.block(name);
    }

    /** Every family: the material families first. */
    public static Seq<ContentFamily> allFamilies(){
        return new Seq<ContentFamily>().addAll(materialFamilies).addAll(families);
    }

    /** The definition of this block, or null for any other content. */
    public static @Nullable BlockDefinition of(@Nullable UnlockableContent c){
        return c instanceof Block b ? byBlock.get(b) : null;
    }

    /** Whether a definition file gives this content its texts (so they are not in the bundle). */
    public static boolean defines(UnlockableContent c){
        return wikis.containsKey(c);
    }

    /** Whether its wiki page is its own rather than its module family's. */
    public static boolean hasOwnWiki(UnlockableContent c){
        return ownWiki.contains(c);
    }

    /** The content whose page this one shows: itself, or the first tier of its module family. */
    public static UnlockableContent wikiOwner(UnlockableContent c){
        return wikiOwners.get(c, c);
    }

    /** How to beat this enemy unit, as its unit line says, or null. */
    public static @Nullable String counter(UnlockableContent c){
        return counters.get(c);
    }

    /** The wiki page a definition file gives this content, or null. */
    public static @Nullable String wiki(UnlockableContent c){
        String w = wikis.get(c);
        return w == null || w.isBlank() ? null : w.trim();
    }
}
