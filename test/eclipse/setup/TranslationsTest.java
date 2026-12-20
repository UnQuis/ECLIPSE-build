package eclipse.setup;

import arc.files.*;
import arc.struct.*;
import eclipse.*;
import eclipse.defs.*;
import eclipse.test.*;
import mindustry.ctype.*;
import org.junit.jupiter.api.*;

import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Translations: assets/Languages/translation_blueprint.properties lists every text a translation can replace, read
 * from the loaded game, so it must match the code; and every translation in the folder reads.
 */
class TranslationsTest{
    static final Fi languages = new Fi("assets/Languages"), blueprint = languages.child("translation_blueprint.properties");

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void theBlueprintMatchesTheCode(){
        String expected = blueprint();
        if(blueprint.exists() && blueprint.readString("UTF-8").equals(expected)) return;
        //rewritten in place, so fixing it is one look at the diff and a commit
        blueprint.writeString(expected, false, "UTF-8");
        fail(blueprint.path() + " was out of date and has been rewritten from the code: review the change and commit it");
    }

    @Test
    void everyTranslationReadsAndKnowsBlueprintLines(){
        ObjectMap<String, String> keys = TestGame.readProperties(blueprint);
        Seq<Fi> translations = Seq.with(languages.list()).select(f -> f.name().startsWith("bundle_") && f.extEquals("properties"));
        assertTrue(translations.any(), "no translations found in " + languages.path());
        for(Fi f : translations){
            ObjectMap<String, String> lines = TestGame.readProperties(f);
            assertTrue(keys.keys().toSeq().contains(lines::containsKey), () -> f.name() + " has no line the blueprint knows");
        }
    }

    static final String header = """
        # ECLIPSE translation blueprint
        #
        # Every text in ECLIPSE that a translation can replace, in English. To translate ECLIPSE:
        # 1. Copy this file to bundle_<language code>.properties in this folder: bundle_de.properties for German,
        #    bundle_pt_BR.properties for Brazilian Portuguese.
        # 2. Translate the text after each "=". Keep the keys before "=" and anything in {curly braces} as they are.
        #    \\n is a line break and \\n\\n a new paragraph. Colour tags like [accent]...[] stay around the words they colour.
        # 3. Lines you leave out show in English, so a partial translation works too.
        #
        # The guides are whole files: copy assets/wiki/guides to assets/Languages/guides_<language code>/ and translate
        # them there, keeping the file names.
        #
        # A font for your language: add a line "eclipse.font = <font>" naming one of the Font setting's fonts (the file
        # name in assets/fonts without its ending, "monospace", or "default" for the game's own font). Players on the
        # Default font get it, and so does anyone whose chosen font lacks your language's letters. Without the line,
        # those players get the game's own font, which has every script.
        #
        # The tests (gradlew test) check this file against the game and rewrite it when it is out of date, so it always
        # matches the current version of ECLIPSE.
        """;

    /**
     * The blueprint as the loaded game gives it: the interface texts as the bundle has them, then content names,
     * descriptions, Codex pages and enemy tips (which live in the definition files), by kind in menu order.
     */
    static String blueprint(){
        ContentType[] kinds = {ContentType.item, ContentType.liquid, ContentType.block, ContentType.unit, ContentType.status, ContentType.planet};
        String[] titles = {"Items", "Liquids and gases", "Blocks", "Units", "Status effects", "Planets"};
        StringBuilder s = new StringBuilder(header);
        s.append("\n# Interface\n\n").append(new Fi("assets/bundles/bundle.properties").readString("UTF-8").replace("\r\n", "\n").trim()).append('\n');
        for(int k = 0; k < kinds.length; k++){
            StringBuilder section = new StringBuilder();
            for(Content c : content.getBy(kinds[k])) if(c instanceof UnlockableContent u && Definitions.defines(u)) entry(section, u);
            if(section.length() > 0) s.append("\n# ").append(titles[k]).append("\n\n").append(section);
        }
        return s.toString();
    }

    static void entry(StringBuilder s, UnlockableContent c){
        String key = c.getContentType().name() + "." + c.name;
        if(EclipseMod.owns(c)){
            line(s, key + ".name", c.localizedName);
            if(c.description != null && !c.description.isEmpty()) line(s, key + ".description", c.description);
        }
        String wiki = Definitions.wiki(c);
        if(wiki != null && Definitions.wikiOwner(c) == c) line(s, "wiki." + c.name, wiki);
        String counter = Definitions.counter(c);
        if(counter != null) line(s, "wiki." + c.name + ".counter", counter);
    }

    /** A line as a .properties file needs it: backslashes doubled, line breaks as \n. */
    static void line(StringBuilder s, String key, String value){
        s.append(key).append(" = ").append(value.trim().replace("\\", "\\\\").replace("\r", "").replace("\n", "\\n")).append('\n');
    }
}
