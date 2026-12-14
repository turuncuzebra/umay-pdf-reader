"""v47 (5.5) — Kök paketteki sınıfları alt paketlere taşır.

Kural: dosya taşınır, `package` satırı değişir, her Kotlin dosyasına alt paket
wildcard import'ları eklenir. Taşınan sınıf adları manifestte `.Ad` biçiminde
geçiyorsa `.paket.Ad` olarak güncellenir.
"""
import os
import re
import shutil
import sys

ROOT = os.path.join("umay", "src", "main", "java", "com", "umay", "pdfreader")
MANIFEST = os.path.join("umay", "src", "main", "AndroidManifest.xml")

GROUPS = {
    "weather": ["WeatherActivity", "WeatherAlertWorker", "WeatherAlerts", "WeatherStore"],
    "prayer": ["PrayerActivity", "PrayerTimes"],
    "vault": ["SecureVaultActivity", "SecureVaultUi", "VaultCrypto", "VaultLegacy"],
    "shelf": ["ShelfCurator", "ShelfDetailActivity", "ShelfManager", "ShelfRepair"],
    "ai": ["AiConsent", "AiKeyStore", "ChatActivity", "ChatHistoryStore", "TrTranslator"],
    "tts": ["EdgeTts", "EdgeToken", "TtsEnginePolicy", "TtsManager", "TranscriptActivity"],
}

moved = {}  # basename -> group


def move_files():
    for group, names in GROUPS.items():
        dest = os.path.join(ROOT, group)
        os.makedirs(dest, exist_ok=True)
        for name in names:
            src = os.path.join(ROOT, name + ".kt")
            if not os.path.exists(src):
                print("YOK:", name)
                continue
            shutil.move(src, os.path.join(dest, name + ".kt"))
            moved[name] = group


def fix_package_lines():
    for group in GROUPS:
        for f in os.listdir(os.path.join(ROOT, group)):
            if not f.endswith(".kt"):
                continue
            p = os.path.join(ROOT, group, f)
            src = open(p, encoding="utf-8").read()
            src = re.sub(r"^package com\.umay\.pdfreader\s*$",
                         "package com.umay.pdfreader." + group, src, count=1, flags=re.M)
            open(p, "w", encoding="utf-8", newline="\n").write(src)


def add_imports():
    """Her Kotlin dosyasına, kendi paketi dışındaki alt paketlerin import'larını ekler."""
    targets = []
    for base, dirs, files in os.walk(ROOT):
        for f in files:
            if f.endswith(".kt"):
                targets.append(os.path.join(base, f))
    for p in targets:
        rel = os.path.relpath(p, ROOT)
        own = None if os.sep not in rel else rel.split(os.sep)[0]
        src = open(p, encoding="utf-8").read()
        lines = src.split("\n")
        pkg_idx = next((i for i, l in enumerate(lines) if l.startswith("package ")), None)
        if pkg_idx is None:
            continue
        want = []
        for g in GROUPS:
            if g != own:
                want.append("import com.umay.pdfreader.%s.*" % g)
        if own:
            want.append("import com.umay.pdfreader.*")
        added = [w for w in want if w not in src]
        if not added:
            continue
        lines[pkg_idx + 1:pkg_idx + 1] = [""] + added
        open(p, "w", encoding="utf-8", newline="\n").write("\n".join(lines))


def fix_manifest():
    if not os.path.exists(MANIFEST):
        return
    src = open(MANIFEST, encoding="utf-8").read()
    # Taşınan dosya içinde tanımlı ek sınıflar (manifestte ayrı bileşen olarak geçer)
    extra = {"PrayerAlertReceiver": "prayer"}
    all_moved = dict(moved)
    all_moved.update(extra)
    for name, group in all_moved.items():
        src = src.replace('android:name=".' + name + '"',
                          'android:name=".' + group + '.' + name + '"')
    open(MANIFEST, "w", encoding="utf-8", newline="\n").write(src)


if __name__ == "__main__":
    move_files()
    fix_package_lines()
    add_imports()
    fix_manifest()
    print("TAŞINAN:", len(moved))
    for g in GROUPS:
        print(g, sorted(n for n, gg in moved.items() if gg == g))
