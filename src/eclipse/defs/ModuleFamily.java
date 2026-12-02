package eclipse.defs;

/**
 * A family of upgrade modules defined in one file (see {@link ContentFamily}): every tier's definition, name and
 * description, the family's wiki page (all tiers share it) and their research. Lives in its own folder under
 * src/eclipse/content/augments/ with the modules' sprites. See docs/upgrade-modules.md.
 */
public abstract class ModuleFamily extends ContentFamily{
    /** The family's wiki page, shown for every tier. */
    public String wiki = "";

    /** Gives the module called {@code module} ("production-accelerator-1") its name and description. Call in the constructor. */
    protected void text(String module, String name, String description){
        text(module, name, description, "");
    }

    @Override
    public String wikiOf(String content){
        return wiki;
    }

    @Override
    public boolean sharesWiki(){
        return texts.size > 1;
    }
}
