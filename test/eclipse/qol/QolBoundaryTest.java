package eclipse.qol;

import arc.files.*;
import arc.struct.*;
import org.junit.jupiter.api.*;

import java.util.regex.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Each folder under src/eclipse/qol is also published as a mod of its own (qol/README.md), so its code may only use the
 * game and code in its own folder or qol/common. ECLIPSE adds its own touches through the folder's public hooks.
 * Plain file reading: no game needed.
 */
class QolBoundaryTest{

    @Test
    void qolCodeOnlyUsesTheGameItsOwnFolderAndCommon(){
        Pattern reference = Pattern.compile("\\beclipse\\.([a-z][\\w.]*)");
        Seq<String> bad = new Seq<>();
        Fi root = new Fi("src/eclipse/qol");
        assertTrue(root.exists(), "src/eclipse/qol not found (tests run from the project folder)");
        for(Fi folder : root.list()){
            if(!folder.isDirectory()) continue;
            String own = "qol." + folder.name();
            for(Fi file : folder.findAll(f -> f.extEquals("java"))){
                Matcher m = reference.matcher(file.readString());
                while(m.find()){
                    String target = m.group(1);
                    if(!target.startsWith(own) && !target.startsWith("qol.common")) bad.addUnique(file.name() + " uses eclipse." + target);
                }
            }
        }
        assertTrue(bad.isEmpty(), () -> "qol code reaching into the rest of ECLIPSE:\n" + bad.toString("\n"));
    }
}
