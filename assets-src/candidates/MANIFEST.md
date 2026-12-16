# Candidate assets manifest ("Día de Muertos" widget)

> Note (2026-12-16, after the review): the two files of `skull/licence-conflict_svgrepo-icooon-mono/`
> were deleted from this folder because their licence is not cleared (caveat 1 below). Their entries
> are kept only as a record of what was rejected. The assets actually used by the app are listed in
> `ASSETS.md` in the project root; everything else here is unused staging material.

Collected 2026-12-16. Staging only: nothing here is wired into an app. All files are data (SVG/TTF/licence text); none was executed or rendered locally.
Sizes are bytes on disk. SVG complexity figures come from a plain text scan of the file (element counts); "colours" = distinct hex colour values found.
No SVG in this folder contains `<script>`, `<image>` (embedded raster), `<foreignObject>`, event-handler attributes, `data:` URIs or external `http(s)` hrefs.

## How licences were verified

- **Openclipart**: each item's own detail page was fetched. The page embeds JSON-LD metadata with `"license": "https://creativecommons.org/publicdomain/zero/1.0/"` (quoted below as "JSON-LD licence = CC0 1.0"). The page has no other visible per-item licence line; the site-wide statement (https://openclipart.org/share, FAQ) reads: "we use the Creative Commons Zero license in which Openclipart and our artists give away as much rights as we legally may" and "more than 180,000 vectorial graphics, entirely in the public domain".
- **Wikimedia Commons**: file description page fetched (HTML + wikitext) and the API `extmetadata` read.
- **SVG Repo**: item page opened in a browser; licence line read from the page.
- **GitHub (Fluent Emoji, Google Fonts)**: licence file downloaded from the same repo and saved next to the assets.

## READ FIRST: licence caveats

1. `skull/licence-conflict_svgrepo-icooon-mono/` (2 files): the SVG Repo item pages say "LICENSE: PD License", but the upstream author's own terms (https://icooon-mono.com/license/) say copyright is retained and redistribution of the material is prohibited. Treat as NOT cleared until a human decides. Details in the entries.
2. Openclipart items uploaded by **GDJ** with the description "from Pixabay" are third-party re-uploads/traces. Openclipart declares them CC0, and Pixabay content was CC0 until January 2019 (all these uploads are dated 2015-2018), but the original Pixabay page was not checked.
3. Openclipart items 351504 (explicitly "I asked an ai friend...") and 353222 (download file name `diademuertos-pdai.svg`) appear to be AI-generated art uploaded by j4p4n; the Openclipart page declares CC0.

---

## skull/

### skull/openclipart_308226_dia-de-los-muertos.svg
- Title: Día de los muertos
- Author/uploader: Arousaland (uploaded October 15, 2018)
- Source page: https://openclipart.org/detail/308226/dia-de-los-muertos
- Download URL: https://openclipart.org/download/308226/1539606272.svg
- Licence: CC0 1.0 (public domain dedication)
- Licence wording on page: JSON-LD licence = CC0 1.0; uploader's description: "Designs I upload in Openclipart and Pixabay are PUBLIC DOMAIN images. They haven´t any copyright. People have not obligation to make me any donation or credit me in their artworks."
- Size: 31066
- Complexity: 105 paths, 13 colours, 1 `<style>` block (CSS classes), no gradients/filters/raster/clipPaths/text. viewBox 0 0 576 720. Longest path data 3242 chars.
- Look: white, friendly cartoon sugar skull, front view, black outline, flower-rimmed eyes, heart nose, coloured ornaments.

### skull/commons_Dia_de_los_Muertos_icon.svg
- Title: File:Día de los Muertos icon.svg (same artwork as openclipart 308226, different export)
- Author: ArousalandPublicDomain (Pixabay); Commons uploader: Edu!
- Source page: https://commons.wikimedia.org/wiki/File:D%C3%ADa_de_los_Muertos_icon.svg
- Download URL: https://upload.wikimedia.org/wikipedia/commons/c/cf/D%C3%ADa_de_los_Muertos_icon.svg
- Licence: CC0 1.0
- Licence wording on page: "This file is from Pixabay, where the creator has released it explicitly under the license Creative Commons Zero" / "This file is made available under the Creative Commons CC0 1.0 Universal Public Domain Dedication." (Pixabay template, status=confirmed by reviewer Mdaniels5757, 2023-04-21)
- Size: 73314
- Complexity: 105 paths, 1 rect, 107 groups, no gradients/filters/raster/clipPaths/text. viewBox 0 0 940 788.

### skull/commons_WP20Symbols_DayOfTheDead.svg
- Title: File:WP20Symbols DayOfTheDead.svg ("Day of the dead symbol for Wikipedia 20")
- Author: Illustrated by Jasmina El Bouamraoui and Karabo Poppy Moletsane (source: Wikimedia Foundation); uploader BFlores (WMF)
- Source page: https://commons.wikimedia.org/wiki/File:WP20Symbols_DayOfTheDead.svg
- Download URL: https://upload.wikimedia.org/wikipedia/commons/3/31/WP20Symbols_DayOfTheDead.svg
- Licence: CC0 1.0
- Licence wording on page: "This file is made available under the Creative Commons CC0 1.0 Universal Public Domain Dedication." (wikitext: `{{cc-zero}}`)
- Size: 140539
- Complexity: 291 paths, 147 rects, 148 circles, 35 polygons/polylines, 1 clipPath, 1 `<use>`, 1 `<style>`, 81 colours, no gradients/filters/raster/text. viewBox 0 0 681.61 533.78.
- Look: full scene on a red rounded tile: blue sugar skull with sombrero, guitar, candle. Very festive; a scene rather than a single skull.

### skull/openclipart_233895_decorative-sugar-skull.svg
- Title: Decorative Sugar Skull
- Uploader: GDJ (uploaded December 10, 2015); description: "From Pixabay." (caveat 2)
- Source page: https://openclipart.org/detail/233895/decorative-sugar-skull
- Download URL: https://openclipart.org/download/233895/Decorative-Sugar-Skull.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 246261
- Complexity: 633 paths, 73 polygons, 9 lines, 2 rects, 19 colours, no gradients/filters/raster/clipPaths/text. Flat fills but many shapes. viewBox 0 0 1238.38 1666.92.
- Look: grey skull, teal diamonds, pink roses, yellow lightning bolts, heart nose.

### skull/openclipart_221795_floral-skull.svg
- Title: Floral Skull
- Uploader: GDJ (uploaded July 3, 2015); description: "Floral Skull from pixabay." (caveat 2)
- Source page: https://openclipart.org/detail/221795/floral-skull
- Download URL: https://openclipart.org/download/221795/Floral-Skull.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 338459
- Complexity: 679 paths, 477 colours (auto-traced raster: many near-duplicate shades), no gradients/filters/raster/clipPaths/text. Longest path 33671 chars.
- Look: white skull, red roses, blue flower eyes, heart on forehead. Attractive but trace-heavy.

### skull/openclipart_308296_day-of-the-dead-sugar-skull-2.svg
- Title: Day Of The Dead Sugar Skull 2
- Uploader: GDJ (uploaded October 15, 2018); description: "Day Of The Dead Sugar Skull 2 from Pixabay." (caveat 2)
- Source page: https://openclipart.org/detail/308296/day-of-the-dead-sugar-skull-2
- Download URL: https://openclipart.org/download/308296/1539641554.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 1811052
- Complexity: 1613 paths, 1526 colours (auto-trace), longest path 158828 chars; no gradients/filters/raster/clipPaths/text. Far too heavy for a VectorDrawable as-is; reference art only.

### skull/openclipart_308298_day-of-the-dead-sugar-skull-4.svg
- Title: Day Of The Dead Sugar Skull 4
- Uploader: GDJ (uploaded October 15, 2018); description: "Day Of The Dead Sugar Skull 4 from Pixabay." (caveat 2)
- Source page: https://openclipart.org/detail/308298/day-of-the-dead-sugar-skull-4
- Download URL: https://openclipart.org/download/308298/1539641595.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 1176873
- Complexity: 859 paths, 708 colours (auto-trace), longest path 369903 chars; no gradients/filters/raster/clipPaths/text. Too heavy as-is; reference art only.
- Look: white skull with pink rose crown and magenta flower eyes.

### skull/openclipart_259889_sugar-skull-silhouette.svg
- Title: Sugar Skull Silhouette
- Uploader: GDJ (uploaded August 25, 2016); description: "Sugar Skull Silhouette from Pixabay." (caveat 2)
- Source page: https://openclipart.org/detail/259889/sugar-skull-silhouette
- Download URL: https://openclipart.org/download/259889/Sugar-Skull-Silhouette.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 74198
- Complexity: 153 paths, single colour (black), no gradients/filters/raster/clipPaths/text. Tintable cut-out style; fine detail will blur below ~60 dp.

### skull/openclipart_333309_sugar-skull-by-vera-kratochvil.svg
- Title: Sugar Skull By Vera Kratochvil
- Uploader: GDJ (uploaded September 23, 2021); description: "Sugar Skull By Vera Kratochvil from https://www.publicdomainpictures.net/en/view-image.php?image=413171&picture=day-of-the-dead-skull" (third-party source page not checked)
- Source page: https://openclipart.org/detail/333309/sugar-skull-by-vera-kratochvil
- Download URL: https://openclipart.org/download/333309/sugar-skull-by-vera-kratochvil.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 85519
- Complexity: 80 paths, black line art only (no fills to colour without editing), longest path 39672 chars; no gradients/filters/raster/clipPaths/text.

### skull/openclipart_352340_minimal-skull.svg
- Title: Minimal Skull
- Uploader: qubodup (uploaded July 28, 2025); "Based on https://openclipart.org/detail/240840/skull" (by lacompanyiaelectrica)
- Source page: https://openclipart.org/detail/352340/minimal-skull
- Download URL: https://openclipart.org/download/352340/minimal-skull.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 670
- Complexity: 1 path (590 chars), no colour attributes (default black), nothing else. Plain round skull, NOT a sugar skull: a base shape to decorate in code.

### skull/openclipart_353222_dia-de-muertos-text.svg
- Title: Día de Muertos - Text
- Uploader: j4p4n (uploaded October 19, 2025); description: "Typography text for Día de Muertos (Day of the Dead)" (caveat 3)
- Source page: https://openclipart.org/detail/353222
- Download URL: https://openclipart.org/download/353222/diademuertos-pdai.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 284919
- Complexity: 870 paths, single colour (black), lettering is outlined paths (0 `<text>`), no gradients/filters/raster/clipPaths. viewBox 0,0,1800,1800.
- Look: "DÍA DE MUERTOS" lettering with a sugar skull, flowers and two small papel picado flags. Also relevant to papel-picado and marigold as a motif source.

### skull/fluent-emoji/skull_flat.svg
- Title: Fluent Emoji "Skull" (Flat)
- Author: Microsoft Corporation
- Source page: https://github.com/microsoft/fluentui-emoji/blob/main/assets/Skull/Flat/skull_flat.svg
- Download URL: https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Skull/Flat/skull_flat.svg
- Licence: MIT (licence text saved as skull/fluent-emoji/LICENSE, 1141 bytes, from https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/LICENSE)
- Licence wording: "MIT License / Copyright (c) Microsoft Corporation. / Permission is hereby granted, free of charge, to any person obtaining a copy..." (requires the copyright + permission notice to be included in copies)
- Size: 1889
- Complexity: 5 paths, 2 colours, no gradients/filters/raster/clipPaths/text. viewBox 0 0 32 32. Plain skull, not a sugar skull.

### skull/licence-conflict_svgrepo-icooon-mono/svgrepo_481966_day-of-the-dead-1.svg  (NOT CLEARED, see caveat 1)
- Title: Day Of The Dead 1
- Author: Icooon Mono (collection "Special Days Icooon Mono Vectors")
- Source page: https://www.svgrepo.com/svg/481966/day-of-the-dead-1
- Download URL: https://www.svgrepo.com/download/481966/day-of-the-dead-1.svg
- Licence as shown on the item page: "PD License"
- Licence wording on page: "COLLECTION: Special Days Icooon Mono Vectors LICENSE: PD License AUTHOR: Icooon Mono". SVG Repo licensing page (https://www.svgrepo.com/page/licensing/): "Public Domain ... This license may also be referred to as No copyright or CC0 1.0 Universal PD Dedication on our website."
- CONFLICT: upstream terms at https://icooon-mono.com/license/ (read via a page-summarising fetch, quotes as returned): "※データの著作権はTopeconHeroesが保持します。" (copyright in the data is held by TopeconHeroes) and "WEBサイトやCDなどで『ICOON MONO』に掲載している素材を再配布することは無料、有料を問わず禁止です。" (redistribution of the material is prohibited, free or paid). Commercial use without credit is allowed there, but this is a custom licence, not a public-domain dedication.
- Size: 6519
- Complexity: 4 paths, 1 colour (black, via `<style>`), no gradients/filters/raster/clipPaths/text. viewBox 0 0 512 512. Longest path 5430 chars.
- Look: solid black friendly sugar skull, three flowers on the forehead, dotted cheeks, heart nose, grid teeth.

### skull/licence-conflict_svgrepo-icooon-mono/svgrepo_481962_day-of-the-dead-illustration-2.svg  (NOT CLEARED, see caveat 1)
- Title: Day Of The Dead Illustration 2
- Author: Icooon Mono (collection "Special Days Icooon Mono Vectors")
- Source page: https://www.svgrepo.com/svg/481962/day-of-the-dead-illustration-2
- Download URL: https://www.svgrepo.com/download/481962/day-of-the-dead-illustration-2.svg
- Licence as shown on the item page: "PD License"
- Licence wording on page: "COLLECTION: Special Days Icooon Mono Vectors LICENSE: PD License AUTHOR: Icooon Mono"
- CONFLICT: same as 481966 above.
- Size: 7960
- Complexity: 19 paths, 4 rects, 1 colour (black, via `<style>`), no gradients/filters/raster/clipPaths/text. viewBox 0 0 512 512.
- Look: outline version of the same skull (white face, thick black outline, black flowers).

---

## papel-picado/

### papel-picado/openclipart_27950_papel-pikado-byoleta.svg
- Title: Papel Pikado Byoleta
- Author/uploader: LeonardoelRojo (uploaded October 27, 2009); description: "Papel pikado para los festejos de dia de mwertos en Mexiko"
- Source page: https://openclipart.org/detail/27950/papel-pikado-byoleta
- Download URL: https://openclipart.org/download/27950/LeonardoelRojo-Papel-Pikado-Byoleta.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 150270
- Complexity: 473 paths, 2 rects, 3 colours (violet cut-outs), no gradients/filters/raster/clipPaths/text. viewBox 0 0 540 385. All paths short (max 403 chars).
- Look: one rectangular sheet with a round mandala cut pattern and four corner rosettes. A real papel picado design, but the cut-outs are drawn as coloured shapes on white, not as holes.

### papel-picado/openclipart_27940_papel-pikado-linea-1.svg
- Title: Papel Pikado linea 1
- Author/uploader: LeonardoelRojo (uploaded October 26, 2009); same description as above
- Source page: https://openclipart.org/detail/27940/papel-pikado-linea-1
- Download URL: https://openclipart.org/download/27940/LeonardoelRojo-Papel-Pikado-linea-1.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 136396
- Complexity: 472 paths, 2 rects, 2 colours (outline only), no gradients/filters/raster/clipPaths/text. viewBox 0 0 540 385. Outline version of 27950.

### papel-picado/openclipart_192468_bunting-banner-flags.svg
- Title: Bunting banner flags
- Author/uploader: spacefem (uploaded April 1, 2014); description: "Flags for use in celebrations."
- Source page: https://openclipart.org/detail/192468/bunting-banner-flags
- Download URL: https://openclipart.org/download/192468/bunting.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 4385
- Complexity: 8 paths, 6 colours, no gradients/filters/raster/clipPaths/text. viewBox 0 0 720.31 325.68. Longest path 79 chars.
- Look: a string with seven coloured TRIANGLE pennants (not rectangular papel picado, no cut-outs).

### papel-picado/openclipart_254022_colorful-party-banners.svg
- Title: Colorful Party Banners
- Uploader: GDJ (uploaded July 2, 2016); description: "Colorful Party Banners from Pixabay." (caveat 2)
- Source page: https://openclipart.org/detail/254022/colorful-party-banners
- Download URL: https://openclipart.org/download/254022/Colorful-Party-Banners.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 161629
- Complexity: 289 paths, 69 colours, no gradients/filters/raster/clipPaths/text (the "HAPPY BIRTHDAY!" lettering is paths). viewBox 0 0 1920 1357.
- Look: four crossing strings of patterned triangle pennants plus birthday text; would need cropping to one string.

### papel-picado/openclipart_303767_prayer-flags.svg
- Title: Prayer Flags
- Author/uploader: j4p4n (uploaded June 29, 2018); description: "These are prayer flags, often found in the Himalayas..."
- Source page: https://openclipart.org/detail/303767/prayer-flags
- Download URL: https://openclipart.org/download/303767/1530274839.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 1078261
- Complexity: 8 paths, 7 rects, 7 colours, no gradients/filters/raster/clipPaths/text. Structure: 1 short string path, 7 dark backing rects (#280b0b), and 7 enormous coloured paths (147k-161k chars each) that carry both the flag colour and the printed pattern. Unusable as-is; the geometry (7 rectangles on a sloped string, colours #c32a2a #6cb65e #c3aa2a #6665b9 #e7e7e7) is trivial to redraw.
- Look: seven RECTANGULAR coloured flags on a string (closest silhouette to a papel picado garland); the printed motifs are Tibetan, not Mexican.

### papel-picado/openclipart_326974_glitch-flags-on-a-string.svg
- Title: Glitch Flags on a String
- Uploader: j4p4n (uploaded January 12, 2021); description: "glitch was a computer game whose visual assets were released into the public domain domain after the game failed commercially... ((I remixed this a bit while preparing it for here))"
- Source page: https://openclipart.org/detail/326974/glitch-flags-on-a-string
- Download URL: https://openclipart.org/download/326974/furnitureceilingdecogiantflag03.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 158149
- Complexity: 64 paths, 1 `<use>`, 63 colours, no gradients/filters/raster/clipPaths/text. viewBox 0 0 1468.792 770.239.
- Look: sagging string of rectangular cloth flags in orange/brown/teal/blue/green with cut-style motifs; painterly shading.

### papel-picado/openclipart_351504_cinco-de-mayo.svg
- Title: Cinco de Mayo
- Uploader: j4p4n (uploaded May 6, 2025); description: "I asked an ai friend to help make some clipart to celebrate Cinco de Mayo..." (caveat 3)
- Source page: https://openclipart.org/detail/351504/cinco-de-mayo
- Download URL: https://openclipart.org/download/351504/cincodemayo-aiart.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 1280211
- Complexity: 3607 paths, 1574 colours (auto-trace), 13 groups, no gradients/filters/raster/clipPaths/text. Reference art only.
- Look: composite sheet (sombreros, maracas, serape flags, "CINCO DE MAYO" text) with a real multi-colour papel picado garland along the top edge. The garland would have to be cut out and redrawn.

---

## marigold/

### marigold/openclipart_193280_marigold.svg
- Title: Marigold
- Uploader: xavidotron (uploaded May 5, 2014); description: "From http://openclipart.org/detail/23319/calendula-by-warszawianka-23319" (colourised remix of an Openclipart item)
- Source page: https://openclipart.org/detail/193280/marigold
- Download URL: https://openclipart.org/download/193280/marigold.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 15710
- Complexity: 26 paths, 7 colours, no gradients/filters/raster/clipPaths/text. 24 of the paths are thin yellow stroked lines (petal veins) that can be dropped; the head, centre and stem are single filled paths. viewBox 0 0 98.095 195.44 (tall: flower on a stem).
- Look: orange many-petalled marigold/calendula head with yellow centre and green stem + leaf.

### marigold/openclipart_251782_orange-flower.svg
- Title: Orange flower
- Author/uploader: sincrosergio (uploaded June 11, 2016)
- Source page: https://openclipart.org/detail/251782/orange-flower
- Download URL: https://openclipart.org/download/251782/Flor-naranja.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 11257
- Complexity: 22 paths, 1 circle, 6 colours, 1 `<filter>` (blur on the yellow centre; must be dropped for VectorDrawable), no gradients/raster/clipPaths/text. A4-sized viewBox.
- Look: round scalloped orange pom-pom head, yellow centre, dark green stem and one leaf.

### marigold/openclipart_192976_orange-flower.svg
- Title: Orange Flower (download name "Orange-Puff-Flower")
- Author/uploader: Scout (uploaded April 22, 2014)
- Source page: https://openclipart.org/detail/192976/orange-flower
- Download URL: https://openclipart.org/download/192976/Orange-Puff-Flower.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 15295
- Complexity: 12 paths, 8 colours, 1 clipPath (page-bounds clip, removable), no gradients/filters/raster/text. viewBox 0 0 244 236.
- Look: top view of a layered, ruffled pom-pom bloom in pale orange shades fading to white in the centre. Most cempasúchil-like silhouette; colours are pastel and would want re-tinting to saturated orange/yellow.

### marigold/openclipart_129127_orange-flower.svg
- Title: Orange Flower
- Author/uploader: jgm104 (uploaded March 24, 2011); description: "Added center color."
- Source page: https://openclipart.org/detail/129127/orange-flower
- Download URL: https://openclipart.org/download/129127/1300992408.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 9365
- Complexity: 32 paths in 17 groups, 3 colours, no gradients/filters/raster/clipPaths/text. viewBox 0 0 720 720. All paths tiny (max 175 chars).
- Look: geometric star-burst flower, two rings of pointed petals (light orange outer, red-orange inner).

### marigold/openclipart_191417_orange-burst-flower.svg
- Title: Orange Burst Flower
- Author/uploader: Scout (uploaded February 28, 2014)
- Source page: https://openclipart.org/detail/191417/orange-burst-flower
- Download URL: https://openclipart.org/download/191417/Orange-Burst-Flower.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 14541
- Complexity: 27 paths, 5 colours, 1 clipPath (page-bounds clip), no gradients/filters/raster/text. viewBox 0 0 561 523.
- Look: simple orange 9-petal burst with white inner flower. Generic flower, not specifically a marigold.

### marigold/openclipart_321622_marigold-lineart.svg
- Title: marigold
- Author/uploader: buggywindows (uploaded July 20, 2020); description: "Common flowers"
- Source page: https://openclipart.org/detail/321622/marigold
- Download URL: https://openclipart.org/download/321622/marigold.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 25406
- Complexity: 3 paths, 1 colour (black), longest path 24089 chars, no gradients/filters/raster/clipPaths/text. Potrace-style outline.
- Look: black line drawing of a marigold head with stem and leaves; no fill regions, so colouring needs manual work.

### marigold/openclipart_260258_flower-icon.svg
- Title: Flower Icon
- Author/uploader: AdamStanislav (uploaded August 30, 2016)
- Source page: https://openclipart.org/detail/260258/flower-icon
- Download URL: https://openclipart.org/download/260258/Flower-Icon.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 4073
- Complexity: 3 paths, 1 circle, 4 `<use>` (rotated copies; must be expanded for VectorDrawable), 3 colours, no gradients/filters/raster/clipPaths/text. viewBox -112 -112 224 224.
- Look: three concentric scalloped rings (green / white / red). Simple pom-pom shape; recolour to orange/yellow for a marigold.

### marigold/openclipart_293651_simple-sunflower.svg
- Title: Simple sunflower
- Author/uploader: spacefem (uploaded January 7, 2018); description: "Simple two color sunflower"
- Source page: https://openclipart.org/detail/293651/simple-sunflower
- Download URL: https://openclipart.org/download/293651/1515363400.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 4468
- Complexity: 1 path + 1 circle, 3 colours, no gradients/filters/raster/clipPaths/text. viewBox 0 0 137.5 139.6 (mm units on width/height).
- Look: yellow pointed-petal ring with brown disc.

### marigold/openclipart_355008_abstract-yellow-flower.svg
- Title: Abstract Yellow Flower
- Uploader: j4p4n (uploaded March 11, 2026)
- Source page: https://openclipart.org/detail/355008/abstract-yellow-flower
- Download URL: https://openclipart.org/download/355008/abstractyellowflower.svg
- Licence: CC0 1.0
- Licence wording on page: JSON-LD licence = CC0 1.0
- Size: 611318
- Complexity: 1219 paths, 956 colours, 1 `<filter>`, traced photo on a green background rectangle; no raster/clipPaths/text. Reference art only.

### marigold/fluent-emoji/ (Microsoft Fluent Emoji, Flat style)
- Author: Microsoft Corporation. Repo: https://github.com/microsoft/fluentui-emoji (GitHub reports licence "MIT License", SPDX MIT)
- Licence: MIT. Licence text saved as marigold/fluent-emoji/LICENSE (1141 bytes) from https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/LICENSE
- Licence wording: "MIT License / Copyright (c) Microsoft Corporation. / Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files..." (the copyright + permission notice must be included in copies)
- All files: viewBox 0 0 32 32, flat fills only, no gradients/filters/raster/clipPaths/text.

| Local path | Title | Source page | Download URL | Size | Complexity |
|---|---|---|---|---|---|
| marigold/fluent-emoji/blossom_flat.svg | Blossom | https://github.com/microsoft/fluentui-emoji/blob/main/assets/Blossom/Flat/blossom_flat.svg | https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Blossom/Flat/blossom_flat.svg | 1415 | 3 paths, 3 colours |
| marigold/fluent-emoji/sunflower_flat.svg | Sunflower | https://github.com/microsoft/fluentui-emoji/blob/main/assets/Sunflower/Flat/sunflower_flat.svg | https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Sunflower/Flat/sunflower_flat.svg | 3955 | 4 paths, 4 colours |
| marigold/fluent-emoji/hibiscus_flat.svg | Hibiscus | https://github.com/microsoft/fluentui-emoji/blob/main/assets/Hibiscus/Flat/hibiscus_flat.svg | https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Hibiscus/Flat/hibiscus_flat.svg | 3705 | 10 paths, 5 colours |
| marigold/fluent-emoji/tulip_flat.svg | Tulip | https://github.com/microsoft/fluentui-emoji/blob/main/assets/Tulip/Flat/tulip_flat.svg | https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Tulip/Flat/tulip_flat.svg | 1149 | 3 paths, 3 colours |
| marigold/fluent-emoji/candle_flat.svg | Candle | https://github.com/microsoft/fluentui-emoji/blob/main/assets/Candle/Flat/candle_flat.svg | https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Candle/Flat/candle_flat.svg | 1761 | 5 paths, 5 colours |
| marigold/fluent-emoji/rosette_flat.svg | Rosette (extra, not in the requested list; orange/yellow marigold-like bloom) | https://github.com/microsoft/fluentui-emoji/blob/main/assets/Rosette/Flat/rosette_flat.svg | https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/Rosette/Flat/rosette_flat.svg | 3315 | 4 paths, 4 colours |

(Fluent "Skull" flat is filed under skull/fluent-emoji/.)

---

## fonts/

All from https://github.com/google/fonts (branch main), raw files. Each family folder also holds the repo's METADATA.pb (records the `license:` field).

| Local path | Family | Designer (METADATA.pb) | Source page | Download URL | Licence | Licence file saved | Size |
|---|---|---|---|---|---|---|---|
| fonts/lilitaone/LilitaOne-Regular.ttf | Lilita One | Juan Montoreano | https://github.com/google/fonts/tree/main/ofl/lilitaone | https://raw.githubusercontent.com/google/fonts/main/ofl/lilitaone/LilitaOne-Regular.ttf | SIL OFL 1.1 (`license: "OFL"`) | fonts/lilitaone/OFL.txt (4392) | 28092 |
| fonts/bungee/Bungee-Regular.ttf | Bungee | David Jonathan Ross | https://github.com/google/fonts/tree/main/ofl/bungee | https://raw.githubusercontent.com/google/fonts/main/ofl/bungee/Bungee-Regular.ttf | SIL OFL 1.1 (`license: "OFL"`) | fonts/bungee/OFL.txt (4473) | 118996 |
| fonts/chelaone/ChelaOne-Regular.ttf | Chela One | Miguel Hernandez | https://github.com/google/fonts/tree/main/ofl/chelaone | https://raw.githubusercontent.com/google/fonts/main/ofl/chelaone/ChelaOne-Regular.ttf | SIL OFL 1.1 (`license: "OFL"`) | fonts/chelaone/OFL.txt (4393) | 35744 |
| fonts/sancreek/Sancreek-Regular.ttf | Sancreek | Vernon Adams | https://github.com/google/fonts/tree/main/ofl/sancreek | https://raw.githubusercontent.com/google/fonts/main/ofl/sancreek/Sancreek-Regular.ttf | SIL OFL 1.1 (`license: "OFL"`) | fonts/sancreek/OFL.txt (4390) | 93252 |
| fonts/titanone/TitanOne-Regular.ttf | Titan One | Rodrigo Fuenzalida | https://github.com/google/fonts/tree/main/ofl/titanone | https://raw.githubusercontent.com/google/fonts/main/ofl/titanone/TitanOne-Regular.ttf | SIL OFL 1.1 (`license: "OFL"`) | fonts/titanone/OFL.txt (4418) | 55712 |
| fonts/chango/Chango-Regular.ttf | Chango | Fontstage | https://github.com/google/fonts/tree/main/ofl/chango | https://raw.githubusercontent.com/google/fonts/main/ofl/chango/Chango-Regular.ttf | SIL OFL 1.1 (`license: "OFL"`) | fonts/chango/OFL.txt (4389) | 40732 |
| fonts/luckiestguy/LuckiestGuy-Regular.ttf | Luckiest Guy | Astigmatic | https://github.com/google/fonts/tree/main/apache/luckiestguy | https://raw.githubusercontent.com/google/fonts/main/apache/luckiestguy/LuckiestGuy-Regular.ttf | Apache License 2.0 (`license: "APACHE2"`); there is no ofl/luckiestguy directory (404) | fonts/luckiestguy/LICENSE.txt (11358) | 73320 |

Licence wording quoted from the saved files:
- Lilita One OFL.txt: "Copyright (c) 2011 Juan Montoreano (juan@remolacha.biz), with Reserved Font Name Lilita" (METADATA.pb copyright field says Reserved Font Names "Lilita One")
- Bungee OFL.txt: "Copyright 2023 The Bungee Project Authors (https://github.com/djrrb/Bungee) / This Font Software is licensed under the SIL Open Font License, Version 1.1."
- Chela One OFL.txt: "Copyright (c) 2012, LatinoType (luciano@latinotype.com), with Reserved Font Names 'Chela' / This Font Software is licensed under the SIL Open Font License, Version 1.1."
- Sancreek OFL.txt: "Copyright 2011 The Sancreek Project Authors (https://github.com/googlefonts/sancreek) / This Font Software is licensed under the SIL Open Font License, Version 1.1."
- Titan One OFL.txt: "Copyright (c) 2011, Rodrigo Fuenzalida (www.rfuenzalida.com|hello@rfuenzalida.com), with Reserved Font Name Titan."
- Chango OFL.txt: "Copyright (c) 2011 Fontstage (info@fontstage.com), with Reserved Font Names, 'Chango' / This Font Software is licensed under the SIL Open Font License, Version 1.1."
- Luckiest Guy LICENSE.txt: "Apache License / Version 2.0, January 2004"; METADATA.pb: "Copyright (c) 2010 by Brian J. Bonislawsky DBA Astigmatic (AOETI). All rights reserved. Available under the Apache 2.0 licence."

Note: OFL fonts with a Reserved Font Name (Lilita, Chela, Titan, Chango) may be bundled unmodified; a modified/subsetted build must not keep the reserved name.

---

## Looked at and NOT kept (licence not allowed)

| Item | Page | Licence found on the page |
|---|---|---|
| Plantilla de papel picado.svg | https://commons.wikimedia.org/wiki/File:Plantilla_de_papel_picado.svg | CC BY-SA 4.0 |
| Wikipedia Papel Picado.svg | https://commons.wikimedia.org/wiki/File:Wikipedia_Papel_Picado.svg | CC BY-SA 4.0 |
| Calavera - Delapouite - game-icons.svg | https://commons.wikimedia.org/wiki/File:Calavera_-_Delapouite_-_game-icons.svg | CC BY 3.0 |
| Marigold icon.svg | https://commons.wikimedia.org/wiki/File:Marigold_icon.svg | CC BY 4.0 |
| Single marigold as heraldic charge.svg | https://commons.wikimedia.org/wiki/File:Single_marigold_as_heraldic_charge.svg | CC BY-SA 3.0 |
| Nuvola apps important marigold.svg | https://commons.wikimedia.org/wiki/File:Nuvola_apps_important_marigold.svg | CC BY-SA 4.0 |
| Wikipedia20 sticker sheet 2.svg | https://commons.wikimedia.org/wiki/File:Wikipedia20_sticker_sheet_2.svg | CC BY-SA 4.0 |
| SVG Repo "Calavera" | https://www.svgrepo.com/svg/321945/calavera | CC Attribution License (game-icons.net) |
| SVG Repo "Marigold" | https://www.svgrepo.com/svg/536935/marigold | SVG Repo License |
| SVG Repo "Mexican Skull" x10 | https://www.svgrepo.com/svg/113715/mexican-skull , /119510/ , /119615/ , /175946/ , /22951/ , /58777/ , /85183/ , /svg/285921/mexican-skull-skull , /svg/285974/mexican-skull-skull , /svg/286021/mexican-skull-mexico | SVG Repo License (each page checked) |
| SVG Repo "Catrina" | https://www.svgrepo.com/svg/285936/catrina | SVG Repo License |
| SVG Repo flag garlands | https://www.svgrepo.com/svg/300228/celebration-flag-garland , https://www.svgrepo.com/svg/300351/flag-garland , https://www.svgrepo.com/svg/296476/decoration-garland , https://www.svgrepo.com/svg/268735/garlands-celebration , https://www.svgrepo.com/svg/542133/flower-garland | SVG Repo License |
| SVG Repo garlands/bunting | https://www.svgrepo.com/svg/429467/balloon-bunting-circus , https://www.svgrepo.com/svg/425757/garland-party , https://www.svgrepo.com/svg/382965/garland-ribbon , https://www.svgrepo.com/svg/322932/party-flags | CC Attribution License |

SVG Repo searches for "papel-picado", "cempasuchil" and "tagetes" returned 0 results; "sugar-skull" returned 2 unrelated candy icons.
