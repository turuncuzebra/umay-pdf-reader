"""v48 (YENİ TV PORTU) — CANLI-TV-APP (com.cengiz.canlitv, 10.76) kaynaklarını
UMAY PDF Reader içindeki `com.umay.pdfreader.tv` paketine aktarır.

- Java dosyaları kopyalanır, paket adı `com.umay.pdfreader.tv` yapılır.
- Aynı adlı eski dosyaların üzerine yazılır.
- Yeni uygulamanın res dosyalarından UMAY'da OLMAYANLAR kopyalanır
  (aynı adlılar korunur; çakışma derlemede görülür).
"""
import os
import re
import shutil

APP = r"C:\Users\isitm\Desktop\Geliştirmeye çalıştığım mobile aplikasyonlar\CANLI-TV-APP"
SRC = os.path.join(APP, "src", "com", "cengiz", "canlitv")
RES = os.path.join(APP, "res")
ASSETS = os.path.join(APP, "assets")

DST = os.path.join(r"C:\Users\isitm\Desktop\Geliştirmeye çalıştığım mobile aplikasyonlar",
                   "UMAY PDF Reader Dosyaları", "UmayPdfReader", "umay", "src", "main")
TV = os.path.join(DST, "java", "com", "umay", "pdfreader", "tv")
UM_RES = os.path.join(DST, "res")

PKG_OLD = "com.cengiz.canlitv"
PKG_NEW = "com.umay.pdfreader.tv"


def copy_java():
    n = 0
    for f in os.listdir(SRC):
        if not f.endswith(".java"):
            continue
        s = open(os.path.join(SRC, f), encoding="utf-8").read()
        s = s.replace(PKG_OLD, PKG_NEW)
        open(os.path.join(TV, f), "w", encoding="utf-8", newline="\n").write(s)
        n += 1
    return n


def copy_missing_res():
    copied, skipped = [], []
    for base, _dirs, files in os.walk(RES):
        rel = os.path.relpath(base, RES)
        out = os.path.join(UM_RES, rel)
        os.makedirs(out, exist_ok=True)
        for f in files:
            dst = os.path.join(out, f)
            if os.path.exists(dst):
                skipped.append(os.path.join(rel, f))
                continue
            shutil.copy2(os.path.join(base, f), dst)
            copied.append(os.path.join(rel, f))
    return copied, skipped


def copy_assets():
    out = os.path.join(DST, "assets")
    copied = []
    for f in os.listdir(ASSETS):
        p = os.path.join(ASSETS, f)
        if not os.path.isfile(p):
            continue
        dst = os.path.join(out, f)
        if os.path.exists(dst):
            continue
        shutil.copy2(p, dst)
        copied.append(f)
    return copied


if __name__ == "__main__":
    print("JAVA:", copy_java())
    c, s = copy_missing_res()
    print("RES EKLENEN:", len(c), "ATLANAN:", len(s))
    print("ASSET EKLENEN:", copy_assets())
