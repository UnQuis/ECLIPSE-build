"""Does for the CI build what build.ps1 does before compiling:

- writes eclipse/defs/DefinitionList.java, the list of every definition in src/eclipse/content/<kind>/<folder>/,
- copies the sprites out of the content folders into sprites/ (an environment/ folder's into
  sprites/blocks/environment/, where the game looks for floors and ores),
- writes build-date.txt, shown next to the version in the main menu footer.

Run from the repository root: python3 .github/scripts/prepare_build.py
Output goes to build-gen/src (sources) and build-gen/stage (files for the jar).
"""
import datetime
import os
import re
import shutil

KINDS = ["materials", "machines", "drills", "turrets", "walls", "transport", "logistics", "power", "augments",
         "support", "cores", "units", "planets"]
CONTENT = os.path.join("src", "eclipse", "content")
GEN_SRC = os.path.join("build-gen", "src", "eclipse", "defs")
STAGE = os.path.join("build-gen", "stage")

blocks, families, material_families = [], [], []
sprites = os.path.join(STAGE, "sprites")
environment = os.path.join(sprites, "blocks", "environment")
os.makedirs(environment, exist_ok=True)

for kind in KINDS:
    kind_dir = os.path.join(CONTENT, kind)
    if not os.path.isdir(kind_dir):
        continue
    for here, _, files in os.walk(kind_dir):
        for name in files:
            if name.endswith(".png"):
                into = environment if os.path.basename(here) == "environment" else sprites
                shutil.copy(os.path.join(here, name), into)
    for folder in sorted(f for f in os.listdir(kind_dir) if os.path.isdir(os.path.join(kind_dir, f))):
        for name in sorted(f for f in os.listdir(os.path.join(kind_dir, folder)) if f.endswith(".java")):
            text = open(os.path.join(kind_dir, folder, name), encoding="utf-8").read()
            entry = "new eclipse.content.%s.%s.%s()" % (kind, folder, name[:-5])
            if re.search(r"class \w+ extends MaterialFamily\b", text):
                material_families.append(entry)
            elif re.search(r"class \w+ extends (ContentFamily|UnitLine|ModuleFamily)\b", text):
                families.append(entry)
            elif re.search(r"class \w+ extends (Machine|BlockDefinition)\b", text):
                blocks.append(entry)

sep = ",\n            "
os.makedirs(GEN_SRC, exist_ok=True)
with open(os.path.join(GEN_SRC, "DefinitionList.java"), "w", encoding="ascii") as f:
    f.write("""package eclipse.defs;

/** Written by .github/scripts/prepare_build.py from the definition folders. */
class DefinitionList{
    static BlockDefinition[] blocks(){
        return new BlockDefinition[]{
            %s
        };
    }

    static ContentFamily[] families(){
        return new ContentFamily[]{
            %s
        };
    }

    static MaterialFamily[] materialFamilies(){
        return new MaterialFamily[]{
            %s
        };
    }
}
""" % (sep.join(blocks), sep.join(families), sep.join(material_families)))

with open(os.path.join(STAGE, "build-date.txt"), "w", encoding="ascii") as f:
    f.write(datetime.date.today().strftime("%Y.%m.%d"))

print("%d blocks, %d families, %d material families" % (len(blocks), len(families), len(material_families)))
