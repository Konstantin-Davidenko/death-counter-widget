# Assets and licences

Every picture and font in the APK is an existing, commercially usable asset. Nothing was drawn
or generated for this project, apart from the plain shapes listed at the end.

These assets keep the licences listed here. The noncommercial licence of the project itself
([LICENSE.md](LICENSE.md)) does not narrow them.

The originals are kept unmodified in `assets-src/`. The vector drawables in
`app/src/main/res/drawable/` are built from them by `tools/compose_assets.py`
(run `python tools/compose_assets.py app/src/main/res/drawable` to rebuild).
Licences were checked on 2026-12-16.

## Font

| In the app | Asset | Author | Licence | Source |
|---|---|---|---|---|
| `res/font/lilita_one.ttf` (the number, the title of the app screen) | Lilita One, Regular, unmodified | Juan Montoreano | SIL Open Font License 1.1 | https://github.com/google/fonts/tree/main/ofl/lilitaone (file: https://raw.githubusercontent.com/google/fonts/main/ofl/lilitaone/LilitaOne-Regular.ttf) |

Licence text: `assets-src/lilita-one/OFL.txt`, also shipped in the APK as
`assets/licenses/lilita-one-OFL.txt`. "Lilita" is a Reserved Font Name: the file must stay
unmodified (no subsetting) as long as it keeps that name.

The label and the elapsed time use the system font of the phone; nothing is bundled for them.

A launcher does not load an app's own font into the text of a widget, so the number is not a text
view: `CountPainter.kt` draws it with this font into a picture once per second.

`res/drawable-nodpi/widget_preview.png` (the picture in the widget picker) is not a separate
asset: `tools/Preview.java --one` renders it from the font and the pictures listed here.

## Pictures

| In the app | Asset | Author | Licence | Source | Changes |
|---|---|---|---|---|---|
| `drawable/calavera.xml` (sugar skull; also the app icon) | "Floral Skull" | uploaded to Openclipart by GDJ, "from Pixabay" | CC0 1.0 | https://openclipart.org/detail/221795/floral-skull (file: https://openclipart.org/download/221795/Floral-Skull.svg) | Coordinates rounded to whole units, hairline strokes dropped |
| `drawable/papel_flag.xml` (one sheet of the papel picado garland) | "Papel Pikado Byoleta" | LeonardoelRojo | CC0 1.0 | https://openclipart.org/detail/27950/papel-pikado-byoleta (file: https://openclipart.org/download/27950/LeonardoelRojo-Papel-Pikado-Byoleta.svg) | The source draws the cut-outs as violet shapes on a white page; here the same shapes are holes in the sheet, and cut-outs too small to see at flag size are left out. The colours of the garland come from a tint, not from the asset |
| `drawable/marigold.xml` | Fluent Emoji "Rosette" (flat) | Microsoft | MIT | https://github.com/microsoft/fluentui-emoji/tree/main/assets/Rosette/Flat | none |
| `drawable/candle.xml` | Fluent Emoji "Candle" (flat) | Microsoft | MIT | https://github.com/microsoft/fluentui-emoji/tree/main/assets/Candle/Flat | none |
| `drawable/butterfly.xml` | Fluent Emoji "Butterfly" (flat) | Microsoft | MIT | https://github.com/microsoft/fluentui-emoji/tree/main/assets/Butterfly/Flat | none |
| `drawable/sparkles.xml` | Fluent Emoji "Sparkles" (flat) | Microsoft | MIT | https://github.com/microsoft/fluentui-emoji/tree/main/assets/Sparkles/Flat | none |
| `drawable/flowers_corner.xml` | Collage of Fluent Emoji "Rosette", "Cherry blossom" and "Herb" (flat) | Microsoft | MIT | as above, plus https://github.com/microsoft/fluentui-emoji/tree/main/assets/Cherry%20blossom/Flat and https://github.com/microsoft/fluentui-emoji/tree/main/assets/Herb/Flat | Placed side by side, scaled and rotated; the shapes themselves are unchanged |
| `drawable/ofrenda_corner.xml` | Collage of Fluent Emoji "Candle", "Rosette", "Cherry blossom" and "Herb" (flat) | Microsoft | MIT | as above | Placed side by side, scaled and rotated |

Licence texts:

- Fluent Emoji: `assets-src/fluent-emoji/LICENSE` (MIT, "Copyright (c) Microsoft Corporation").
  The MIT licence asks for this notice to travel with copies, so it is shipped in the APK as
  `assets/licenses/fluent-emoji-MIT.txt`.
- Openclipart: every item page declares CC0 1.0 in its metadata
  (`"license": "https://creativecommons.org/publicdomain/zero/1.0/"`), and the site states that all
  its clipart is released under CC0. CC0 needs no attribution and no notice.

### Things to know about these licences

- **"Floral Skull" is a re-upload.** The Openclipart uploader (GDJ) says the picture comes from
  Pixabay; the original Pixabay page was not checked. Openclipart declares it CC0, and Pixabay
  pictures of that time (uploaded 2015) were CC0 too, but the first author is not known. If this
  ever matters, `assets-src/candidates/skull/openclipart_308226_dia-de-los-muertos.svg` is a
  sugar skull with the strongest paper trail (its author states "PUBLIC DOMAIN" on the page).
- **Emoji are pictures, not trademarks.** The Fluent Emoji licence covers the artwork; it gives
  no right to use Microsoft's name or logos, and the app does not use them.

## Plain shapes made for this project (no third-party source)

| In the app | What it is |
|---|---|
| `drawable/widget_background.xml` | Purple gradient, pink glow and a thin frame (Android shape XML) |
| `drawable/pill.xml` | Turquoise rounded rectangle behind the elapsed time (Android shape XML) |
| `drawable/ic_stat_counter.xml` | White circle: small icon of the service notification, which is never shown |
| `layout/garland_*.xml` | The string of the garland is a 1.5 dp line; the sheets are `papel_flag.xml` tinted with the palette colours |

## Looked at and not used

`assets-src/candidates/` holds everything that was collected while choosing (other skulls,
garlands, marigolds, six more fonts) with a full list in `assets-src/candidates/MANIFEST.md`.
None of it is in the APK, and only the manifest is kept in the git repository, not the files. Two sugar-skull icons from SVG Repo (items 481962 and 481966,
"Icooon Mono") were rejected and deleted: SVG Repo labels them public domain, but their author's
own terms forbid redistribution.
