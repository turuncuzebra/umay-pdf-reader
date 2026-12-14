"""v47 (5.5) — Test ve flavor kaynaklarına alt paket import'larını ekler."""
import os

GROUPS = ["weather", "prayer", "vault", "shelf", "ai", "tts"]
BASES = [
    "umay/src/github/java",
    "umay/src/play/java",
    "umay/src/test/java",
    "umay/src/androidTest/java",
]


def run():
    changed = 0
    for base in BASES:
        if not os.path.isdir(base):
            continue
        for root, _dirs, files in os.walk(base):
            for f in files:
                if not f.endswith(".kt"):
                    continue
                p = os.path.join(root, f)
                src = open(p, encoding="utf-8").read()
                lines = src.split("\n")
                idx = next((i for i, l in enumerate(lines) if l.startswith("package ")), None)
                if idx is None:
                    continue
                own = lines[idx].split()[1]
                want = []
                for g in GROUPS:
                    pkg = "com.umay.pdfreader." + g
                    if own == pkg or own.startswith(pkg + "."):
                        continue
                    want.append("import " + pkg + ".*")
                added = [w for w in want if w not in src]
                if not added:
                    continue
                lines[idx + 1:idx + 1] = [""] + added
                open(p, "w", encoding="utf-8", newline="\n").write("\n".join(lines))
                changed += 1
    print("GÜNCELLENEN DOSYA:", changed)


run()
