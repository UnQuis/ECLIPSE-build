package eclipse.defs;

import arc.struct.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

/**
 * Several pieces of content defined together in one file: what they are, their texts and wiki pages, their research and
 * their place in the menus. A material family, a unit line, a module family, a set of walls or belt tiers. Lives in its
 * own folder with the contents' sprites. See docs/adding-content.md.
 */
public abstract class ContentFamily{
    /** The texts of each content, by name (without "eclipse-"), set with {@link #text}. */
    public final OrderedMap<String, Texts> texts = new OrderedMap<>();
    /** Wiki pages for vanilla content the family takes over, set with {@link #wiki}. */
    public final ObjectMap<UnlockableContent, String> vanillaWikis = new ObjectMap<>();

    /** A name, a description and a wiki page. */
    public static class Texts{
        public final String name, description, wiki;

        Texts(String name, String description, String wiki){
            this.name = name;
            this.description = description;
            this.wiki = wiki;
        }
    }

    /**
     * Gives the content called {@code content} ("superalloy": an item, liquid, block or unit) its texts. Call in the
     * constructor. An ore needs only a name: pass "" for its description.
     */
    protected void text(String content, String name, String description, String wiki){
        texts.put(content, new Texts(name, description, wiki));
    }

    /**
     * Gives vanilla content this family takes over (vanilla tungsten in the tungsten family) its wiki page. It keeps its
     * vanilla name and description. Call in the constructor.
     */
    protected void wiki(UnlockableContent vanilla, String wiki){
        vanillaWikis.put(vanilla, wiki);
    }

    /** Makes the contents. */
    public abstract void create();

    /** Places the contents in the tech tree; what it leaves out is unlocked by producing it (materials) or not at all. */
    public void research(Research r){
    }

    /** Places the contents in the menus (build menu, core inventory, item pickers, map editor). */
    public void menu(Menu m){
    }

    /** The wiki page of one of its contents. */
    public String wikiOf(String content){
        return texts.get(content).wiki;
    }

    /** Whether its contents share one wiki page (module tiers) rather than each having its own. */
    public boolean sharesWiki(){
        return false;
    }

    /** How a family goes into the tech tree. */
    public interface Research{
        /** The content is researched after this one (an item or liquid without a research cost is unlocked by producing it). */
        void after(UnlockableContent parent, UnlockableContent content);

        /**
         * Units through the vanilla reconstructors: the first after its factory, each next one after the one before and its
         * reconstructor (additive, multiplicative, exponential, tetrative), as vanilla units are researched.
         */
        void reconstructorLine(Block factory, UnitType... tiers);
    }

    /** How a family goes into the menus. */
    public interface Menu{
        /** The contents come right after this one, in this order. */
        void after(Content anchor, Content... contents);
    }
}
