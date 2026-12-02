package eclipse.defs;

import arc.util.*;
import mindustry.ctype.*;
import mindustry.world.*;

/**
 * One block defined in one file: the block, its texts and where it goes in the tech tree and the build menu. Each lives
 * in its own folder (src/eclipse/content/machines/, turrets/ or support/) with its sprites; the build finds it there.
 * See docs/adding-content.md.
 */
public abstract class BlockDefinition{
    /** Its name in menus and on its wiki page. */
    public String name = "";
    /** One or two sentences for the build menu and the top of the wiki page. */
    public String description = "";
    /** Its wiki page. */
    public String wiki = "";

    /** The block, once {@link #create()} has made it. */
    public @Nullable Block block;

    /** Makes the block. Runs while the mod loads its content, after every item, liquid, module and unit exists. */
    public abstract Block create();

    /** The building or material researched before this one; null keeps it out of the tech tree. */
    public abstract @Nullable UnlockableContent researchAfter();

    /** What the block comes right after in the build menu. */
    public abstract Content menuAfter();

    /** Stops the game loading if the definition misses something it needs. */
    public void check(Block b){
        if(name.isEmpty() || description.isEmpty()) throw new IllegalStateException("ECLIPSE: " + b.name + " needs a name and a description");
    }
}
