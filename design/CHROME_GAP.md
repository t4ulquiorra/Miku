# Chrome & Desk Visual Gap Audit (Prototype vs App)

Source of truth: `design/views3.html` (final winning CSS rules, pseudo-elements, masks, background stacks, and responsive states `compact`, `nr`, `hasrail`, `in`, `td`, `nores`, `tight`, `measure`, `nosub` at `1280dp`, `846dp`, and `420dp`).
Scope: everything outside the crate card's own shape.

## 1. The Desk Behind Everything

| Item | Prototype Value (`views3.html`) | What the App Does Now | Size of Change |
| :--- | :--- | :--- | :--- |
| Base desk radial gradient | `#screen` (line 792): `radial-gradient(140% 90% at 50% 0%, #201910 0%, #18130D 55%, #100D09 100%)` | Solid flat `PrototypeBg` (`#0D0C0A`) (`Theme.kt:47`, `Color.kt:10`) | large |
| Warm center desk spotlight | `#screen` (line 792): `radial-gradient(75% 50% at 50% 56%, rgba(255,190,110,.10), transparent 72%)` | None | medium |
| Felt / paper grain noise layer | `#screen` (line 792): 160x160 tiled SVG `feTurbulence` (`baseFrequency=.9`, `numOctaves=2`, `seed=8`, warm RGB `0.6/0.5/0.35`, alpha `0.1`) | None | medium |
| Wood planks, grain & seams | `#screen` (line 792): 384x512 tiled SVG starting at `y=30`, 6x64px planks (`#FFD9A0` opacities `0.012/0.032/0.006/0.026/0.016/0.038`), `feTurbulence` (`baseFrequency=".55 .011"`, `numOctaves=3`, `seed=4`, opacity `.55`), 2px black `.55` seams + 1px `#FFE2B0` `.05` highlight | None | large |
| Top wooden strap & 6 brass rivets | `#screen` (line 792): top 30px band `rgba(0,0,0,.26)`, top `#FFE2B0` `.07` line, bottom 2px black `.55` line, 6 rivets every 64px (`cx=32+64k`, `cy=15..17`: shadow `#000` `.45`, brass `#8D7F58` `.6`, highlight `#FFE9B8` `.4`) | None | large |
| Content panel background | `#panel` (line 705): `background: none !important; box-shadow: none !important` (transparent over desk) | Transparent / inherits `PrototypeBg` (`MediaPickerScreen.kt:234-247`) | none |

## 2. The Top Bar (`#tb` & `#tso`)

| Item | Prototype Value (`views3.html`) | What the App Does Now | Size of Change |
| :--- | :--- | :--- | :--- |
| Paper strip fill, gradient & grain | `#tb` (lines 799, 774): `var(--pl)` (`rgba(255,247,220,.30)` -> `0` -> `rgba(90,66,24,.13)`), `var(--pg)` 160x160 grain, `linear-gradient(180deg, #D6C8A1 0%, #CBBD95 60%, #BFB18A 100%)`, inset top/bottom bevel shadows (line 774) | Solid dark `PrototypeBg` (`#0D0C0A`) (`CrateHomeTopBar.kt:163`) | large |
| Strip margins, top radius & scalloped bottom | `#tb` (lines 748, 762, 767): `margin: 0 8px`, `border-radius: 14px 14px 0 0`, bottom `mask: radial-gradient(circle 5.5px*s at 10px*s 100%, transparent 98%, #000) 0 0/20px*s 100% repeat-x` | Full-width bar with straight bottom edge (`CrateHomeTopBar.kt:160-173`) | large |
| Bar height & `--s` scaling across 1280/846/420dp | `layout()` (lines 1114, 1116, 1119): `compact` (`H<520`): `50px + xtra`; else `round(71*SC) + xtra` (`SC = clamp(1+(min(W,H)-412)/412*.6, 1, 1.9)` -> ~1.57 at 1280x800, ~1.42 at 846x700, ~1.01 at 420x800) | Fixed `71.dp` (`50.dp` if `screenHeightDp < 520`) without `--s` scaling (`CrateHomeTopBar.kt:155-156`) | medium |
| Bar padding & `tight` / narrow `@container` | `#tb` (lines 767, 736, 780, 622): `padding: 0 6px*s (9px*s + xb) 16px*s`; `@container (max-width:380px)`: `.kb` width `40px`, `.ttl` right-pad `8px`, `#tick` left-pad `8px` | Fixed `padding(start = 18.dp, end = 18.dp / 14.dp)` (`CrateHomeTopBar.kt:170-173`) | small |
| Title `"Miku"` & accent dot | `#tb h3` (lines 48, 156, 723, 724): `24px` (`19px` compact), `font-weight: 800`, `-0.6px` tracking, `#1A150C` dark ink on paper; `7px` dot `#C23A12` (`box-shadow: none`) | `#ECE4D2` light ink on dark bg, `FontWeight.Bold`, `-0.4.sp`, dot uses `accent.color` (`#FF5A2E`) (`CrateHomeTopBar.kt:196-213`) | medium |
| Subtitle `"LIBRARY · N FOLDERS"` | `#tb small` (lines 49, 751, 781, 832): `9.5px` (`8px` compact) `JetBrainsMono`, `0.2em` tracking, `#5A4E32` dark muted on paper; hidden at `@container (max-width:700px)` unless `#tb.in` | `#8F8774` muted ink on dark bg, `0.16em` tracking, hidden by measured fit (`CrateHomeTopBar.kt:219-227`) | medium |
| Inside-folder `#tb.in` state | `#tb.in` (lines 289-293, 734, 745, 832): stays on the same paper strip with `#bk` back key on left, folder name + path subtitle, `#tick` & `#seg` hidden | Switches to Material `NextTopAppBar` (`MediaPickerScreen.kt:248-350`) | large |
| Dashed vertical dividers | `#tb .kb:not(#bk)::before, #tb #tick::before` (lines 729, 738): `1.5px dashed rgba(26,21,12,.38)`, height `42px` (`30px` compact) | None (`CrateHomeTopBar.kt`) | medium |
| Resume ticket (default state) | `#tb #tick` (lines 730, 739-741, 754): flat directly on paper strip (`background: none; filter: none; transform: none; flex: 1 1 0; padding-left: 12px`) | Tilted (`-1.2f`) standalone `#D9CBA6` notched ticket with `3dp` shadow (`CrateHomeTopBar.kt:436-480`) | large |
| Resume ticket (`td` compact disc state) | `#tb.td #tick` (lines 732, 746, 753-759, 775-779, 782): `30x30px` stamped play icon + `13px` mono bold time (`em .t`, `em .r` hidden), centered, dashed divider kept | `ROUND_ICON`: `42dp` solid `#C23A12` circle with no time text (`CrateHomeTopBar.kt:355-405`) | medium |
| Resume ticket (`nores` state) | `#tb.nores #tick` (lines 735, 744): `display: none`, `.ttl` takes `flex: 1 0 auto` | `TopBarTicketMode.NONE`, hidden (`CrateHomeTopBar.kt:296-327`) | none |
| Stamped play icon (`#tick .disc`) | `#tick .disc` (lines 645-647, 733, 759): `30x30px` rounded square (`radius: 5px`), `2px solid #C23A12`, `rotate(-5deg)`, inner dashed `1px rgba(194,58,18,.6)` (`::before`), `#C23A12` triangle, transparent fill | `30dp` solid `#C23A12` circle with `#F3E7C8` triangle (`CrateHomeTopBar.kt:499-519`) | medium |
| Ruler-style progress line (`#tick i`) | `#tick i`, `i::after`, `i u` (lines 648-650): `8px` tall, `1px/4px` repeating vertical ticks `rgba(26,21,12,.45)` + `1px` bottom line; played part `#C23A12` ticks + `2px` right playhead | `2dp` flat bar (`CrateHomeTopBar.kt:552-566`) | medium |
| Search & Quick-Settings keys (`.kb`) | `#tb .kb` (lines 726-728, 737, 780, 867): flat on paper strip (`46x44px`, `40x36px` compact, `border: 0; border-radius: 0; background: none; box-shadow: none`), `#1A150C` stroke | `42dp` (`34dp` compact) dark `#1B1812` 3D keycaps with `#070605` shadow and `#D9CBA6` stroke (`CrateHomeTopBar.kt:574-607`) | large |
| Crate/List segmented switch (`.seg`) | `.seg` (lines 639-644): `background: none; border: 0; box-shadow: none; gap: 6px`; buttons `38x42px` (`32x34px` compact, `32x38px` tight), `radius 10px 10px 4px 4px`, `#221E15->#1B1812` + `#070605` shadow, active `#D9CBA6` + `#8d7f58` shadow | Wrapped in `#0F0D0A` `14dp` pill container, `36x34dp` buttons (`CrateHomeTopBar.kt:610-697`) | medium |
| SORT row (`#tso.inbar`) | `#tso.inbar` (lines 842-850, 860-866, `placeTso()` 1399-1417): second row inside bottom of `#tb` paper strip, `1.5px dashed rgba(26,21,12,.32)` top border, left `"SORT"`, right `"TITLE A–Z"` with `#8A2A0C` value | Not present on Home (`CrateHomeTopBar.kt`) | large |

## 3. Left Rail & Bottom Nav (`#rail`, `#bnav`)

| Item | Prototype Value (`views3.html`) | What the App Does Now | Size of Change |
| :--- | :--- | :--- | :--- |
| Left rail container & width (1280 / 846dp) | `#rail` (lines 713, 1114, 1115, 1127): shown when `W>=600 && W>H`; `background: none; border-right: 0` (transparent on desk); width `round(106*SC)` (`58/72px` compact) | Solid `PrototypeBg` + `1dp` `PrototypeBorder` right border; fixed `96.dp` (`MainActivity.kt:300`, `TopLevelNavigation.kt:670-683`) | large |
| Rail tab shape, colors & stick-out | `#rail u` (lines 177-181, 186, 715, 797-798): folder tabs `radius 0 14px 14px 0`; inactive `#2B2518` with top highlight + `#120F09` shadow; active `#D3C59E` + `var(--pl), var(--pg)`, sticks out `margin-right: -16px` (`-10px` compact) with `3px #8d7f58` + drop shadow | Flat transparent columns with a sliding `4dp` left accent bar (`TopLevelNavigation.kt:713-770`) | large |
| Rail tab icons & label orientation | `#rail u` (lines 178-179, 769-770, 1008): `19px*SC` SVG line icon (`HOME`, `LISTS`, `NET`, `MORE`) + `-180deg` vertical label (`11px*SC`, `9.5px` compact) | `"01"-"04"` mono index + `-90f` rotated label, no SVG icons (`TopLevelNavigation.kt:745-768`) | large |
| Rail settings gear key | `#rail .gear` (lines 717, 188, 769, 1008): transparent (`background: none; border: 0; box-shadow: none`), `19px*SC` gear SVG, hidden in `compact` | `44dp` `#17150F` circle with `1dp` `#2E2819` border (`TopLevelNavigation.kt:791-818`) | medium |
| Bottom nav container (420dp) | `#bnav` (lines 714, 1114, 1128, 872): shown when `!(W>=600 && W>H)`; `background: none; border-top: 0`, `bottom: INSET` (`17px` / `12px` compact), `NAVH = round(76*SC)` | Full-width solid `PrototypeBg` + `1dp` `PrototypeBorder` top border, `64dp + navBarInsets` (`TopLevelNavigation.kt:842-860`) | large |
| Bottom nav tab shape, icons & stick-out | `#bnav u` (lines 183-185, 716, 771-772, 797-798, 872-875): folder tabs `radius 12px 12px 0 0` scaled by `--s`; inactive `50px*SC` `#2B2518`; active `64px*SC` `#D3C59E` + `var(--pl), var(--pg)` sticking up `14px*SC` with `0 -3px 0 #8d7f58`; `19px*SC` SVG icon above `10.5px*SC` label | Flat columns with `3dp` top accent bar and `"01"-"04"` mono numbers, no icons (`TopLevelNavigation.kt:874-928`) | large |

## 4. Crate Card Details

| Item | Prototype Value (`views3.html`) | What the App Does Now | Size of Change |
| :--- | :--- | :--- | :--- |
| NEW stamp | `.stamp` (lines 95, 116, 127, 146, 150): `2px solid #C23A12`, `rotate(-6deg)`, `JetBrainsMono`, `0.12em` tracking | Matches (`CrateFolderCard.kt:652-691`) | none |
| Waveform bars | `.bars` (lines 103-104, 119-120, 130-132, 150): `#352C1A`, `.nw` `#FF5A2E`, max 26 wide / 14 medium | Matches (`CrateFolderCard.kt:1001-1036`, colors `k < newCount`) | none |
| Peek thumbnails | `.thumbs` (lines 105-110, 121-122, 133-134): 3 tilted 16:9 tiles (`-5deg / 0deg / 4.5deg`), `#2c2519->#1b1710`, right on top, `.pl` play-circle watermark | Matches geometry, z-order, gradient & scrim; lacks `.pl` play-circle watermark on empty tiles (`CrateFolderCard.kt:1039-1220`) | small |
| Open folder key | `.key` (lines 111, 123, 135, 142, 148): `#FF5A2E` fill, `#0D0C0A` bold text, `5px #7A2A12` bottom shadow | Matches (`CrateFolderCard.kt:1224-1318`) | none |
| Right-edge ruler | `#ruler` (lines 71-73): `right: 6px`, `width: 22px`, `2px` ticks `7px` wide `#4a4231`, active `15px` `#FF5A2E` | Matches (`CrateStack.kt:590-658`) | none |

## 5. Motion

| Item | Prototype Value (`views3.html`) | What the App Does Now | Size of Change |
| :--- | :--- | :--- | :--- |
| Rail & bottom nav tab spring | `#rail u`, `#bnav u` (lines 969-974): `height` / `margin-right` `.55s cubic-bezier(.3,1.9,.5,1)`, `.prs` press `translateY(3px) scale(.96)` / `translateX(-3px) scale(.97)`, `@keyframes tabpop` icon bounce | `RailMarkerSpring` animates only the flat accent strip; tabs don't rise, press, or bounce icons (`TopLevelNavigation.kt:706, 867`) | medium |
| Nav page swing transition | `#pg`, `.pgs` (lines 975-982): desk scales `0.95` & `brightness(.5)` while paper sheet swings in with 3D perspective | Standard Compose `fadeIn`/`slideIn` (`MainActivity.kt`) | medium |
| Top bar `.kb` press effect | `#tb .kb:active` (line 727): `background: rgba(26,21,12,.08)` on flat key | `2dp` vertical keycap press offset (`CrateHomeTopBar.kt:593`) | small |
| Ruler tick transition | `#ruler i` (line 72): `transition: width .15s, background .15s` | Instant width/color update (`CrateStack.kt:648-655`) | small |
| Open folder key press | Static `.key` in crate CSS | `5dp` press offset (`CrateFolderCard.kt:1256-1285`) | none |
