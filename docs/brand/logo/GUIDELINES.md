# Tazkir: Logo Guidelines

## 1. The logo
- **Idea**: a calendar with a domed mosque and crescent inside, and a bell over its corner: a daily
  reminder from the Quran.
- **Construction**: filled shapes only. The bell sits in a round gap cut out of the frame and the dome's
  shoulder, so the one-colour versions keep it apart from the calendar.
- **Source**: `tools/app-icons.py` draws the mark and writes every file below, plus the app's icons and
  in-app path data. Change the mark there, never in an exported file.

## 2. Files
| File | Use |
|---|---|
| `tazkir-symbol.svg` | Primary: deep green with a gold bell, on light backgrounds |
| `tazkir-symbol-reversed.svg` | White with a gold bell, on the green or other dark backgrounds |
| `tazkir-symbol-white.svg`, `tazkir-symbol-black.svg` | One colour |
| `tazkir-symbol-small.svg` | 24 px and smaller: no crescent or finial |
| `tazkir-app-icon.svg`, `tazkir-app-icon-1024.png` | The app icon tile |
| `tazkir-symbol-1024.png` | Raster of the primary symbol |

## 3. Clear space and minimum size
- Keep a clear zone of at least the height of one calendar ring on all sides.
- Use the full mark from 25 px up. From 16 to 24 px, use the small version.

## 4. Colour
| Name | HEX | Use |
|---|---|---|
| Deep Green | `#003A27` | The mark on light backgrounds |
| Tile Green | `#005536` | The app icon tile and dark backgrounds |
| Gold | `#E8A71A` | The bell only |
| White | `#FFFFFF` | The mark on green |

**Contrast**
- White on tile green is 8.9:1.
- Gold on tile green is 4.2:1.
- Deep green on white is 12.9:1.
- Gold on white is only 2.1:1, so the gold bell needs the green mark beside it and must never stand
  alone on a light background.

## 5. Wordmark
The name is set in the app's UI type beside the symbol. A constructed wordmark has not been drawn yet.

## 6. Don'ts
- Don't stretch, rotate or recolour the mark outside the palette.
- Don't close the gap around the bell or move the bell.
- Don't add shadows, outlines or gradients.
- Don't use the full mark below 25 px.

## 7. Open items
- Run a trademark search before registering the mark.
- PDF, EPS and AI print masters were not produced; convert the SVGs if a printer asks for them.
