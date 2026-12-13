# Top Bar Scaled Dimensions (`CHROME_NUMBERS.md`)

Source of truth: `design/views3.html` (`#tb > * { zoom: var(--s, 1) }` at line 768, `#tso.inbar` at lines 844–846, `layout()` at lines 1114–1119, `placeTso()` at lines 1411–1414).

`SC = compact ? 1.0 : clamp(1 + (min(W, H) - 412) / 412 * 0.6, 1, 1.9)`
where `compact = H < 520dp`.

| Element | CSS Formula (`views3.html`) | SC = 1.0 | SC = 1.3 | SC = 1.565 |
| :--- | :--- | ---: | ---: | ---: |
| Bar height (base + SORT row) | `round(71 * s) + round(22 * s)` (`50 + 18` compact) | 93.0 | 121.0 | 145.0 |
| Scallop bottom padding | `9px * s` (`6px` compact) | 9.0 | 11.7 | 14.1 |
| Scallop cell width / center / radius | `20px * s` / `10px * s` / `5.5px * s` | 20 / 10 / 5.5 | 26 / 13 / 7.15 | 31.3 / 15.65 / 8.61 |
| Strip scalloped cast shadow | `6dp * s` blur, `25%` black, `2dp * s` down offset (**app differs from views3 on purpose**) | 6.0 / 2.0 | 7.8 / 2.6 | 9.4 / 3.1 |
| Bar padding start / end | `16px * s` / `6px * s` (`14` / `4` compact) | 16.0 / 6.0 | 20.8 / 7.8 | 25.0 / 9.4 |
| Title `"Miku"` font / tracking | `24px * s` / `-0.6px * s` (`19` compact) | 24.0 / -0.6 | 31.2 / -0.78 | 37.6 / -0.94 |
| Title accent dot size / top / gap | `7px * s` / `4px * s` / `3px * s` | 7 / 4 / 3 | 9.1 / 5.2 / 3.9 | 11.0 / 6.3 / 4.7 |
| Title block right padding | `12px * s` (`8px * s` if `<= 380dp`) | 12.0 (8.0) | 15.6 (10.4) | 18.8 |
| Subtitle font / top margin | `9.5px * s` / `5px * s` (`8` / `3` compact) | 9.5 / 5.0 | 12.35 / 6.5 | 14.9 / 7.8 |
| Dashed divider width / height | `1.5px * s` / `42px * s` (`30 * s` compact) | 1.5 / 42.0 | 1.95 / 54.6 | 2.35 / 65.7 |
| Ticket left padding / gap | `12px * s` (`8 * s` `<=380`) / `10px * s` | 12.0 / 10.0 | 15.6 / 13.0 | 18.8 / 15.65 |
| Stamped disc size / radius / stroke | `30px * s` (`24` compact) / `5px * s` / `2px * s` | 30 / 5 / 2 | 39 / 6.5 / 2.6 | 47.0 / 7.8 / 3.13 |
| Stamped disc inner inset / radius / stroke | `2px * s` / `2px * s` / `1px * s` | 2 / 2 / 1 | 2.6 / 2.6 / 1.3 | 3.13 / 3.13 / 1.57 |
| Stamped disc play triangle | `15px * s` (`12` compact), `1px * s` left | 15.0 / 1.0 | 19.5 / 1.3 | 23.5 / 1.57 |
| Ticket column left pad / row gap | `8px * s` / `2px * s` | 8.0 / 2.0 | 10.4 / 2.6 | 12.5 / 3.13 |
| Ticket `"RESUME · mm:ss"` font | `8.5px * s`, tracking `0.18em` | 8.5 | 11.05 | 13.3 |
| Ticket video title font | `12.5px * s` (`11` compact), Bold | 12.5 | 16.25 | 19.6 |
| Ruler progress height / tickH / step / tickW / headW | `8*s` / `4*s` / `4*s` / `1*s` / `2*s` | 8 / 4 / 4 / 1 / 2 | 10.4 / 5.2 / 5.2 / 1.3 / 2.6 | 12.5 / 6.3 / 6.3 / 1.57 / 3.13 |
| Disc-only (`td`) time font | `13px * s` mono Bold, tracking `0.04em` | 13.0 | 16.9 | 20.35 |
| Disc-only (`td`) padStart / padEnd / gap | `10px * s` (`8 * s` `<=380`) / `4px * s` / `10px * s` | 10 / 4 / 10 | 13 / 5.2 / 13 | 15.65 / 6.3 / 15.65 |
| Key `.kb` visual width / height | `46px * s` (`40 * s` `<=380`) / `44px * s` (`40x36` compact) | 46.0 / 44.0 | 59.8 / 57.2 | 72.0 / 68.9 |
| Key `.kb` icon size / stroke | `21px * s` (`17` compact) / `1.8px * s` | 21.0 / 1.8 | 27.3 / 2.34 | 32.9 / 2.82 |
| SORT row horizontal inset | `14px * s` | 14.0 | 18.2 | 21.9 |
| SORT `"SORT"` label font | `9.5px * s`, `600`, tracking `0.16em` | 9.5 | 12.35 | 14.9 |
| SORT value font | `10px * s`, `800`/`700`, tracking `0.14em` | 10.0 | 13.0 | 15.65 |

## Inside-Folder Top Bar (`#tb.in`)

| Element | CSS Formula (`views3.html`) | SC = 1.0 | SC = 1.3 | SC = 1.565 |
| :--- | :--- | ---: | ---: | ---: |
| Back key `#bk` left margin | `-12px * s` (no left dashed divider) | -12.0 | -15.6 | -18.8 |
| Back key `#bk` visual width / height | `46px * s` (`40 * s` `<=380`) / `44px * s` (`40x36` compact) | 46.0 / 44.0 | 59.8 / 57.2 | 72.0 / 68.9 |
| Back key `#bk` icon size / stroke | `21px * s` (`17` compact) / `1.8px * s` | 21.0 / 1.8 | 27.3 / 2.34 | 32.9 / 2.82 |
| Folder title (`#tb.in h3`) | `24px * s` (`19` compact), `800`, `-0.6px * s`, `padding-bottom: 2px * s`, 1-line ellipsis, no dot | 24.0 / 2.0 | 31.2 / 2.6 | 37.6 / 3.13 |
| Path subtitle (`#tb.in .ttl small`) | `9.5px * s` (`8` compact), `0.2em`, `#6B5E3E`, always shown, 1-line ellipsis | 9.5 | 12.35 | 14.9 |
| Resume ticket (`#tb.in #tick`) | `display: none` | hidden | hidden | hidden |
| Inside-folder SORT row left summary | `"N VIDEOS · HH:MM:SS"` (`"N FOLDERS · M VIDEOS"` in tree), `9.5px * s`, `0.16em`, `#4A3E26` | 9.5 | 12.35 | 14.9 |

## Left Rail (`#rail`, landscape `W >= 600dp`)

| Element | CSS / JS Formula (`views3.html`) | SC = 1.0 | SC = 1.3 | SC = 1.565 |
| :--- | :--- | ---: | ---: | ---: |
| Rail width (`RAILW`) | `round(106 * s)` (`58` if `compact && W<720`, `72` if `compact && W>=720`) | 106.0 | 138.0 | 166.0 |
| Rail vertical padding | `14px 0` (`8px 0` compact) | 14.0 | 14.0 | 14.0 |
| Tabs container margin Y / gap | `8px` (`4px` compact) / `clamp(4px, 1.6vh, 12px)` (`4px` compact) | 8 / 4..12 | 8 / 4..12 | 8 / 4..12 |
| Tab max height | `112px` | 112.0 | 112.0 | 112.0 |
| Tab corner radius | `0 14px 14px 0` (scaled by `s`) | 0 / 14 / 14 / 0 | 0 / 18.2 / 18.2 / 0 | 0 / 21.9 / 21.9 / 0 |
| Tab icon-to-label gap | `8px * s` | 8.0 | 10.4 | 12.5 |
| Tab icon size / stroke | `19px * s` (`hidden` compact) / `1.7px * s` | 19.0 / 1.7 | 24.7 / 2.21 | 29.7 / 2.66 |
| Tab label font / tracking | `11px * s` (`9.5px` compact) / `0.24em` (`0.08em` at `58dp` compact); horizontal unrotated text below icon (**app differs from views3 on purpose**) | 11.0 | 14.3 | 17.2 |
| Active tab stick-out (`margin-right`) | `16px * s` (`10px * s` compact) | 16.0 | 20.8 | 25.0 |
| Active tab right edge shadow | `3px 0 0 #8D7F58` + `6px 4px 14px rgba(0,0,0,.50)` | 3.0 | 3.0 | 3.0 |
| Inactive tab right edge shadow | `3px 0 0 #120F09` + `5px 6px 12px rgba(0,0,0,.45)` | 3.0 | 3.0 | 3.0 |
| Rail gear icon size / stroke | `19px * s` (`hidden` compact) / `1.8px * s` (`#D9CBA6`) | 19.0 / 1.8 | 24.7 / 2.34 | 29.7 / 2.82 |

## Bottom Nav (`#bnav`, `!(W >= 600dp && landscape)`)

| Element | CSS / JS Formula (`views3.html`) | SC = 1.0 | SC = 1.3 | SC = 1.565 |
| :--- | :--- | ---: | ---: | ---: |
| Container height (`NAVH`) | `round(76 * s)` | 76.0 | 99.0 | 119.0 |
| Bottom inset (`INSET`) | `17px` (`12px` compact `H < 520`); app uses `0dp` + real system `navigationBars` inset inside each tab | 17.0 (0) | 17.0 (0) | 17.0 (0) |
| Container horizontal padding | `0 calc(10px * s)` | 10.0 | 13.0 | 15.7 |
| Tab gap | `calc(6px * s)` | 6.0 | 7.8 | 9.4 |
| Inactive tab height | `calc(50px * s)` | 50.0 | 65.0 | 78.3 |
| Active tab height | `calc(64px * s)` (rises `14px * s`) | 64.0 | 83.2 | 100.2 |
| Tab corner radius | `calc(12px * s)` top-left & top-right, `0` bottom | 12 / 12 / 0 / 0 | 15.6 / 15.6 / 0 / 0 | 18.8 / 18.8 / 0 / 0 |
| Tab icon-to-label gap | `calc(5px * s)` | 5.0 | 6.5 | 7.8 |
| Tab icon size / stroke | `19px * s` / `1.7px * s` | 19.0 / 1.7 | 24.7 / 2.21 | 29.7 / 2.66 |
| Tab label font / tracking | `10.5px * s` (`JetBrainsMono`, weight 400, `0.20em`) | 10.5 | 13.7 | 16.4 |
| Active tab shadows | `0 -3px 0 #8D7F58`, `0 -6px 14px rgba(0,0,0,.45)` | -3.0 | -3.0 | -3.0 |
| Inactive tab highlight & shadows | `inset 0 1px 0 rgba(217,203,166,.14)`, `0 -2px 0 #120F09`, `0 -5px 10px rgba(0,0,0,.4)` | -2.0 | -2.0 | -2.0 |
| Press transform | `translateY(3px) scale(.96)` | 3.0 / 0.96 | 3.0 / 0.96 | 3.0 / 0.96 |

## Nav Motion & Small Transitions

| Element | CSS Formula (`views3.html`) | Value |
| :--- | :--- | :--- |
| Bottom nav tab height transition (`#bnav u`) | `height .55s cubic-bezier(.3,1.9,.5,1)` | 550ms, `CubicBezierEasing(0.3f, 1.9f, 0.5f, 1f)` |
| Rail tab stick-out transition (`#rail u`) | `margin-right .55s cubic-bezier(.3,1.9,.5,1)` | 550ms, `CubicBezierEasing(0.3f, 1.9f, 0.5f, 1f)` |
| Tab background / color / transform transition | `background-color .18s, color .18s, transform .18s` | 180ms |
| Tab box-shadow transition | `box-shadow .35s` | 350ms |
| Tab icon bounce (`@keyframes tabpop`) | `.55s cubic-bezier(.3,1.6,.5,1)`: `0%` `translateY(8px) scale(.7)`, `60%` `translateY(-3px) scale(1.18)`, `100%` `none` | 550ms, `CubicBezierEasing(0.3f, 1.6f, 0.5f, 1f)` |
| Bottom nav press transform (`#bnav u.prs`) | `translateY(3px) scale(.96)` | 3dp / 0.96 (180ms) |
| Rail press transform (`#rail u.prs`) | `translateX(-3px) scale(.97)` | -3dp / 0.97 (180ms) |
| Ruler tick transition (`#ruler i`) | `width .15s, background .15s` | 150ms |
| Reduced motion (`prefers-reduced-motion: reduce`) | `transition: none; animation: none` | Instant when `ANIMATOR_DURATION_SCALE == 0` |
