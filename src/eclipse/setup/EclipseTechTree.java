package eclipse.setup;

import arc.struct.*;
import eclipse.*;
import eclipse.content.materials.nickel.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.content.TechTree.*;
import mindustry.ctype.*;
import mindustry.game.Objectives.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.EclipseItems.*;
import static mindustry.Vars.*;

/**
 * Attaches ECLIPSE research to the Serpulo tech tree. Everything defined in its own folder names its own parent
 * ({@link BlockDefinition#researchAfter()}, {@link ContentFamily#research}); this places them all.
 */
public class EclipseTechTree{

    public static void load(){
        //where each family puts its contents (ContentFamily.research): placed as they are first needed, the rest at the end
        for(ContentFamily family : Definitions.allFamilies()) family.research(familyResearch);

        child(find(Nickel.nickel), tungsten);
        child(find(tungsten), tungstenCarbide);

        //everything defined in its own folder, under the content it names (BlockDefinition.researchAfter, ContentFamily.research)
        for(BlockDefinition d : Definitions.blocks) if(d.researchAfter() != null) find(d.block);
        for(UnlockableContent c : familyParents.orderedKeys()) find(c);

        //the ECLIPSE planets share this tree. Serpulo content is marked as shown on Serpulo only (that is how Erekir hides
        //it), so it must be shown on them too; this walks the tree, so it comes after every ECLIPSE node
        for(Planet p : content.planets()) if(EclipseMod.owns(p)) Planets.serpulo.techTree.addPlanet(p);
    }

    /** Research parents of the contents of the families ({@link ContentFamily#research}), and the reconstructor a unit also needs. */
    static final OrderedMap<UnlockableContent, UnlockableContent> familyParents = new OrderedMap<>();
    static final ObjectMap<UnlockableContent, Block> neededReconstructor = new ObjectMap<>();

    static final ContentFamily.Research familyResearch = new ContentFamily.Research(){
        @Override
        public void after(UnlockableContent parent, UnlockableContent content){
            familyParents.put(content, parent);
        }

        @Override
        public void reconstructorLine(Block factory, UnitType... tiers){
            Block[] reconstructors = {Blocks.additiveReconstructor, Blocks.multiplicativeReconstructor, Blocks.exponentialReconstructor, Blocks.tetrativeReconstructor};
            familyParents.put(tiers[0], factory);
            for(int i = 1; i < tiers.length; i++){
                familyParents.put(tiers[i], tiers[i - 1]);
                neededReconstructor.put(tiers[i], reconstructors[i - 1]);
            }
        }
    };

    /**
     * The content's node. A block or material defined in its own folder and not in the tree yet goes in now, under its
     * parent ({@link BlockDefinition#researchAfter()}, {@link ContentFamily#research}).
     */
    static TechNode find(UnlockableContent content){
        //tungsten and carbide are in Erekir's tree too: what goes under that node is shown on Erekir only
        TechNode node = TechTree.all.find(n -> n.content == content && root(n) == Planets.serpulo.techTree);
        if(node == null) node = TechTree.all.find(n -> n.content == content);
        if(node != null) return node;
        BlockDefinition d = Definitions.of(content);
        UnlockableContent parent = d != null ? d.researchAfter() : familyParents.get(content);
        if(parent != null){
            node = child(find(parent), content);
            Block reconstructor = neededReconstructor.get(content);
            if(reconstructor != null) node.objectives.add(new Research(reconstructor));
            return node;
        }
        throw new IllegalStateException("ECLIPSE: tech node not found for " + content.name);
    }

    static TechNode root(TechNode node){
        while(node.parent != null) node = node.parent;
        return node;
    }

    static TechNode child(TechNode parent, UnlockableContent content){
        TechNode node = new TechNode(parent, content, content.researchRequirements());
        //resources are unlocked by producing them, unless they have a research cost (upgrade modules)
        if((content instanceof Liquid || content instanceof Item) && content.researchRequirements().length == 0) node.objectives.add(new Produce(content));
        return node;
    }
}
