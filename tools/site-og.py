#!/usr/bin/env python3
"""Renders the website's share cards: one 1200 x 630 image per language, shown when a page of
taqwa.world is shared in WhatsApp, Telegram, X, Facebook or iMessage.

    python3 tools/site-og.py            # writes site/assets/og/<lang>.jpg for every language
    python3 tools/site-og.py ar ur      # only these

Each card is that language's own hero, read from site/pages/<lang>/home.html, so a card never
says something the page does not: the headline, the lede and the light Prayer screenshot, laid
out right to left for Arabic and Urdu. Re-run it whenever a hero changes.

Needs Google Chrome (headless) on macOS or Windows, and Pillow (or macOS's sips) for the JPEG
step; the fonts come from Google Fonts, as on the site, so it needs the network.
"""
import html
import pathlib
import json
import os
import re
import subprocess
import sys
import tempfile
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SITE = os.path.join(ROOT, "site")
OUT = os.path.join(SITE, "assets", "og")
CHROME = next((p for p in (
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
    r"C:\Program Files\Google\Chrome\Application\chrome.exe",
    r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
) if os.path.exists(p)), "google-chrome")
LANGUAGES = ["en", "ar", "fr", "tr", "id", "ur", "bn"]
WIDTH, HEIGHT = 1200, 630

# The app's mark (calendar, mosque and bell), as on the site's hero tile.
MARK = (
    '<svg viewBox="-3.49 -11.49 260.98 260.98" aria-hidden="true"><path fill="#FFFFFF" d="M214,144.4 L214,65 A34,34 0 0 0 180,31 L173.5,31 L173.5,38.5 A13.5,13.5 0 0 1 146.5,38.5 L146.5,31 L93.5,31 L93.5,38.5 A13.5,13.5 0 0 1 66.5,38.5 L66.5,31 L60,31 A34,34 0 0 0 26,65 L26,181 A34,34 0 0 0 60,215 L143.4,215 A52,52 0 0 1 137.15,194 L61,194 A14,14 0 0 1 47,180 L47,81 A14,14 0 0 1 61,67 L179,67 A14,14 0 0 1 193,81 L193,138.15 A52,52 0 0 1 214,144.4 Z"/><path fill="#FFFFFF" d="M72.5,19.5 L72.5,38.5 A7.5,7.5 0 0 0 87.5,38.5 L87.5,19.5 A7.5,7.5 0 0 0 72.5,19.5 Z M152.5,19.5 L152.5,38.5 A7.5,7.5 0 0 0 167.5,38.5 L167.5,19.5 A7.5,7.5 0 0 0 152.5,19.5 Z"/><path fill="#FFFFFF" d="M57,196 L57,184 C57,148 81,128 107,121 C124.89,125.82 141.83,136.79 150.66,154.89 A52,52 0 0 0 137.35,196 Z"/><path fill="#FFFFFF" d="M109.5,125 L109.5,108 A2.5,2.5 0 0 0 104.5,108 L104.5,125 A2.5,2.5 0 0 0 109.5,125 Z M102.5,117 A4.5,4.5 0 1 0 111.5,117 A4.5,4.5 0 1 0 102.5,117 Z"/><path fill="#FFFFFF" d="M103.72,77.39 A14,14 0 1 0 120.61,94.28 A12,12 0 1 1 103.72,77.39 Z"/><path fill="#E8A71A" d="M189,157.6 C173.7,157.6 165.6,169.3 165.6,184.6 L165.6,195.4 C165.6,201.7 162,205.3 156.6,207.1 L221.4,207.1 C216,205.3 212.4,201.7 212.4,195.4 L212.4,184.6 C212.4,169.3 204.3,157.6 189,157.6 Z M154.8,215.65 L223.2,215.65 A4.95,4.95 0 0 0 223.2,205.75 L154.8,205.75 A4.95,4.95 0 0 0 154.8,215.65 Z M183.6,154 A5.4,5.4 0 1 0 194.4,154 A5.4,5.4 0 1 0 183.6,154 Z M182.7,219.7 A6.3,6.3 0 1 0 195.3,219.7 A6.3,6.3 0 1 0 182.7,219.7 Z"/></svg>'
)

CARD = """<!doctype html>
<html lang="{lang}" dir="{dir}">
<head>
<meta charset="utf-8">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Manrope:wght@600;700;800&display=block">
<style>
  html, body {{ margin: 0; width: {w}px; height: {h}px; overflow: hidden; background: #FBFAF7; }}
  .card {{
    box-sizing: border-box; width: {w}px; height: {h}px; padding: 0 76px;
    display: flex; align-items: center; gap: 64px; color: #16160F;
    font-family: "Manrope", system-ui, -apple-system, sans-serif;
  }}
  .copy {{ flex: 1; display: flex; flex-direction: column; gap: 22px; }}
  .brand {{ display: flex; align-items: center; gap: 18px; }}
  .tile {{
    width: 84px; height: 84px; border-radius: 22px; background: #005536;
    border: 2px solid #E7E5DD; display: grid; place-items: center;
  }}
  .tile svg {{ width: 66px; height: 66px; }}
  .name {{ font-family: "Manrope", sans-serif; font-size: 44px; font-weight: 800; letter-spacing: -0.02em; }}
  h1 {{ margin: 0; font-size: 58px; line-height: 1.1; font-weight: 800; letter-spacing: -0.025em; text-wrap: balance; }}
  .lede {{ margin: 0; font-size: 27px; line-height: 1.42; color: #6F6E62; max-width: 30ch; }}
  .lede strong {{ color: #16160F; font-weight: 700; }}
  /* Shrunk to its own width and placed at the start of the column, so in Arabic and Urdu it
     lines up with the text on the right even though the address itself runs left to right. */
  .url {{ align-self: flex-start; font-family: "Manrope", sans-serif; font-size: 25px; font-weight: 700; color: #B5820B; margin-top: 6px; }}
  .phone {{ flex: none; width: 292px; height: {h}px; position: relative; }}
  .phone img {{
    position: absolute; top: 62px; inset-inline-start: 0; width: 292px;
    border-radius: 34px; border: 2px solid #E7E5DD; box-shadow: 0 26px 60px rgba(22, 22, 15, 0.12);
  }}
  /* Arabic, Urdu and Bengali take the site's own face for those scripts, without Latin tracking. */
  html[lang="ar"] .copy, html[lang="ur"] .copy, html[lang="bn"] .copy {{
    font-family: system-ui, -apple-system, "Segoe UI", "Noto Naskh Arabic", sans-serif;
  }}
  html[lang="ar"] h1, html[lang="ur"] h1, html[lang="bn"] h1 {{ letter-spacing: 0; line-height: 1.3; }}
  html[lang="ur"] h1 {{ font-size: 54px; line-height: 1.5; }}
  html[lang="ur"] .lede {{ line-height: 1.8; }}
</style>
</head>
<body>
  <div class="card">
    <div class="copy">
      <div class="brand"><div class="tile">{mark}</div><span class="name" lang="en" dir="ltr">Tazkir</span></div>
      <h1>{h1}</h1>
      <p class="lede">{lede}</p>
      <div class="url" lang="en" dir="ltr">taqwa.world</div>
    </div>
    <div class="phone"><img src="{shot}" alt=""></div>
  </div>
</body>
</html>
"""


def hero(lang: str) -> dict:
    """The headline, the lede (keeping only its <strong>) and the light hero screenshot."""
    with open(os.path.join(SITE, "pages", lang, "home.html"), encoding="utf-8") as f:
        page = f.read()
    section = re.search(r'<section class="wrap hero">(.*?)</section>', page, re.S).group(1)
    h1 = html.unescape(re.sub(r"<[^>]+>", "", re.search(r"<h1[^>]*>(.*?)</h1>", section, re.S).group(1))).strip()
    lede = re.search(r'<p class="lede">(.*?)</p>', section, re.S).group(1)
    lede = re.sub(r"<(?!/?strong>)[^>]+>", "", lede).strip()
    shot = re.search(r'<img src="\{root\}(assets/img/[\w.-]+)"', section).group(1)
    return {"h1": html.escape(h1), "lede": lede, "shot": os.path.join(SITE, shot)}


def render(lang: str) -> str:
    with open(os.path.join(SITE, "pages", lang, "meta.json"), encoding="utf-8") as f:
        meta = json.load(f)
    parts = hero(lang)
    card = CARD.format(
        lang=lang, dir=meta["dir"], w=WIDTH, h=HEIGHT, mark=MARK,
        h1=parts["h1"], lede=parts["lede"], shot=pathlib.Path(parts["shot"]).as_uri(),
    )
    work = tempfile.mkdtemp(prefix=f"og-{lang}-")
    page = os.path.join(work, "card.html")
    png = os.path.join(work, "card.png")
    with open(page, "w", encoding="utf-8") as f:
        f.write(card)
    # Headless Chrome writes the screenshot and then, on macOS, often fails to exit: wait for the
    # file, give it a moment to finish writing, then stop it.
    chrome = subprocess.Popen(
        [CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
         "--allow-file-access-from-files", "--virtual-time-budget=6000",
         f"--window-size={WIDTH},{HEIGHT}", f"--screenshot={png}", pathlib.Path(page).as_uri()],
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
    )
    for _ in range(120):
        if os.path.exists(png) and os.path.getsize(png) > 0:
            time.sleep(1)
            break
        time.sleep(0.25)
    chrome.kill()
    if not os.path.exists(png):
        sys.exit(f"{lang}: Chrome wrote no screenshot")
    os.makedirs(OUT, exist_ok=True)
    jpg = os.path.join(OUT, f"{lang}.jpg")
    try:
        from PIL import Image
        Image.open(png).convert("RGB").save(jpg, quality=86, optimize=True)
    except ImportError:
        subprocess.run(["sips", "-s", "format", "jpeg", "-s", "formatOptions", "86", png, "--out", jpg],
                       check=True, stdout=subprocess.DEVNULL)
    return jpg


if __name__ == "__main__":
    wanted = sys.argv[1:] or LANGUAGES
    for lang in wanted:
        path = render(lang)
        print(f"{lang}: {os.path.relpath(path, ROOT)} ({os.path.getsize(path) // 1024} KB)")
