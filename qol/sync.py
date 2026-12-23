"""Writes each QOL mod's repository from ECLIPSE's source (see qol/README.md).

    python qol/sync.py [folder]    the repositories go in folder/<mod>, by default ../qol-mods next to this repository

Every folder in qol/ with a mod.hjson is one mod. Its code is the package its main class names (eclipseqol.<package>),
copied from src/eclipse/qol/<package>, plus the classes it uses from src/eclipse/qol/common as eclipseqol.<package>.common.
Each mod gets its own copy of those: the game loads every mod's classes through one shared loader, so two mods holding
the same class would both run whichever copy loaded first.
Its texts are the bundle entries its code names, in English and in each translation that has them, plus the mod
folder's own bundle.properties. A repository's src/ and assets/ are written fresh each time; .git and anything else
this script doesn't write are left alone.
"""
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
QOL = ROOT / "qol"
SRC = ROOT / "src" / "eclipse" / "qol"


def read(path):
    return path.read_text(encoding="utf-8").replace("\r\n", "\n")


def write(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8", newline="\n")


def entries(path):
    """A bundle file's entries in file order, key -> the entry's lines (continuation lines included)."""
    lines = read(path).split("\n")
    found = {}
    i = 0
    while i < len(lines):
        start = i
        while lines[i].endswith("\\") and i + 1 < len(lines):
            i += 1
        i += 1
        first = lines[start]
        if first.strip() and not first.lstrip().startswith(("#", "!")) and "=" in first:
            found[first.split("=", 1)[0].strip()] = "\n".join(lines[start:i])
    return found


def sources(package):
    """The mod's classes and the common classes they use (and those use), by file name."""
    own = {f.name: read(f) for f in sorted((SRC / package).glob("*.java"))}
    common = {f.name: read(f) for f in sorted((SRC / "common").glob("*.java"))}
    used = {}
    todo = list(own.values())
    while todo:
        code = todo.pop()
        for name, text in common.items():
            if name not in used and re.search(r"\b" + re.escape(name[:-5]) + r"\b", code):
                used[name] = text
                todo.append(text)
    rename = lambda text: (text.replace("eclipse.qol.common", f"eclipseqol.{package}.common")
                               .replace(f"eclipse.qol.{package}", f"eclipseqol.{package}"))
    files = {f"src/eclipseqol/{package}/{name}": rename(text) for name, text in own.items()}
    files.update({f"src/eclipseqol/{package}/common/{name}": rename(text) for name, text in sorted(used.items())})
    return files


def texts(code, mod_dir):
    """
    assets/bundles files: every entry whose key the code names as a string ("@key" for a label, a key binding's by its
    name), and every entry under a key prefix the code completes at run time ("eclipse-production.tab." + tab).
    """
    literals = {s[1:] if s.startswith("@") else s for s in re.findall(r'"((?:[^"\\\n]|\\.)*)"', code)}
    names = literals | {f"keybind.{s}.name" for s in literals}
    prefixes = tuple(set(re.findall(r'"([a-z][\w.-]*\.)"\s*\+', code)))
    pick = lambda path: [entry for key, entry in entries(path).items() if key in names or key.startswith(prefixes)]

    english = pick(ROOT / "assets" / "bundles" / "bundle.properties")
    extra = mod_dir / "bundle.properties"
    if extra.exists():
        english += list(entries(extra).values())
    have = {e.split("=", 1)[0].strip() for e in english}
    named = set(re.findall(r'bundle\.(?:get|format)\("([^"]+)"', code)) | set(re.findall(r'"@([a-z][\w.-]+)"', code))
    missing = sorted(n for n in named - have if not n.endswith("."))
    missing += sorted(p + "*" for p in prefixes if not any(k.startswith(p) for k in have))
    if missing:
        sys.exit(f"{mod_dir.name}: no English text for {', '.join(missing)}")

    files = {"assets/bundles/bundle.properties": "\n".join(english) + "\n"} if english else {}
    for path in sorted((ROOT / "assets" / "Languages").glob("bundle_*.properties")):
        translated = pick(path)
        if translated:
            files[f"assets/bundles/{path.name}"] = "\n".join(translated) + "\n"
    return files


def sync(mod_dir, out):
    meta = read(mod_dir / "mod.hjson")
    main = re.search(r'(?m)^main:\s*"eclipseqol\.(\w+)\.\w+"', meta)
    if main is None:
        sys.exit(f"{mod_dir.name}: mod.hjson's main must be eclipseqol.<package>.<Class>")
    package = main.group(1)
    if not (SRC / package).is_dir():
        sys.exit(f"{mod_dir.name}: no src/eclipse/qol/{package}")
    if not (mod_dir / "README.md").exists():
        sys.exit(f"{mod_dir.name}: no README.md")

    code = sources(package)
    generated = dict(code)
    generated.update(texts("\n".join(code.values()), mod_dir))
    generated["mod.hjson"] = meta
    generated["README.md"] = read(mod_dir / "README.md")
    for f in (QOL / "template").rglob("*"):
        if f.is_file():
            rel = f.relative_to(QOL / "template").as_posix()
            generated[".gitignore" if rel == "gitignore" else rel] = read(f)
    # ECLIPSE's own Gradle wrapper and license; gradlew gets LF endings so it runs on the Linux build machines
    for rel in ("LICENSE", "gradlew", "gradle/wrapper/gradle-wrapper.properties"):
        generated[rel] = read(ROOT / rel)

    repo = out / mod_dir.name
    for folder in ("src", "assets"):
        shutil.rmtree(repo / folder, ignore_errors=True)
    for rel, text in generated.items():
        write(repo / rel, text)
    for rel in ("gradlew.bat", "gradle/wrapper/gradle-wrapper.jar"):
        shutil.copyfile(ROOT / rel, repo / rel)

    classes = sorted(Path(p).stem for p in code)
    languages = sorted(Path(p).stem[7:] or "en" for p in generated if p.startswith("assets/bundles/"))
    print(f"{mod_dir.name}: {', '.join(classes)}; texts in {', '.join(languages) or 'none'} -> {repo}")


def main():
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT.parent / "qol-mods"
    mods = sorted(d for d in QOL.iterdir() if (d / "mod.hjson").exists())
    for mod_dir in mods:
        sync(mod_dir, out.resolve())


if __name__ == "__main__":
    main()
