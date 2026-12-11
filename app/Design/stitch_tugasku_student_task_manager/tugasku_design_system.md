---
name: "TugasKu — Academic Task Portal"
description: "Calm, authoritative university-portal mobile design system in deep forest green, warm gold, and off-white for student task management."
---

## Overview

TugasKu is a student task reminder Android app inspired by Indonesian university academic portals (SIKADU). The visual language balances calm academic authority with approachable clarity: deep forest green anchors the header and urgent hero card, warm gold highlights deadlines and primary actions, and warm off-white surfaces give generous breathing room to daily coursework.

The design style blends **Material Design 3** surface hierarchy and pill-shaped controls with subtle, low-opacity batik-inspired geometric motifs on dark green surfaces.

## Colors

The palette pairs deep SIKADU forest green (`#0B3D2E`) and a slightly lighter hero green (`#0F4A38`) with warm gold (`#D9B75B`) accents on a calm off-white canvas (`#F7F6F2`). Content cards sit on pure white (`#FFFFFF`) with dark charcoal (`#1A1A1A`) headings and soft neutral gray (`#5E5F5C`) secondary text.

- **Primary (`#0B3D2E`):** Deep forest green for the app bar, floating action button container, active navigation indicator, and primary brand surfaces.
- **Hero Green (`#0F4A38`):** Slightly lighter forest green used in gradient hero cards (`#0B3D2E` to `#0F4A38`) with subtle low-opacity geometric batik linework.
- **Warm Gold (`#D9B75B`):** High-visibility accent for deadline countdown pills, hero CTA buttons, and the FAB icon. Paired with deep brown-black (`#241A00`) text for crisp contrast.
- **Surfaces:** Warm off-white (`#F7F6F2`) page background with pure white (`#FFFFFF`) elevated cards and subtle neutral outlines (`#E3E2DF`).
- **Dark Mode Surfaces:** Deep forest-charcoal (`#111715`) background with elevated slate-green cards (`#18211E`), muted sage-gray secondary text (`#B4BCB7`), and crisp off-white headings (`#ECECE7`)—avoiding pure `#000000` to prevent text halation.
- **Priority & Status:** Semantic hues—crimson (`#BA1A1A`) for overdue/high priority, amber-gold (`#90741D`) for medium priority, and emerald (`#214F3F`) for completed/low priority—always paired with text labels or icons.

```yaml
colors:
  primary: "#0B3D2E"
  on-primary: "#FFFFFF"
  primary-container: "#BCEDD7"
  on-primary-container: "#002116"
  hero-green: "#0F4A38"
  on-hero-green: "#FFFFFF"
  warm-gold: "#D9B75B"
  on-warm-gold: "#241A00"
  secondary-container: "#FFEFCF"
  on-secondary-container: "#3D2E00"
  tertiary-container: "#DCE4DF"
  on-tertiary-container: "#161D1A"
  surface: "#F7F6F2"
  on-surface: "#1A1A1A"
  on-surface-variant: "#5E5F5C"
  surface-container-lowest: "#FFFFFF"
  surface-container-low: "#F2F1ED"
  surface-container: "#E3E2DF"
  outline: "#777774"
  outline-variant: "#E3E2DF"
  error: "#BA1A1A"
  on-error: "#FFFFFF"
  error-container: "#FFDAD6"
  on-error-container: "#410002"
  warning: "#90741D"
  on-warning: "#070707"
  warning-container: "#FFEFCF"
  on-warning-container: "#241A00"
  success: "#214F3F"
  on-success: "#FFFFFF"
  success-container: "#CAFCE5"
  on-success-container: "#002116"
  dark:
    surface: "#111715"
    on-surface: "#ECECE7"
    on-surface-variant: "#B4BCB7"
    surface-container-lowest: "#18211E"
    surface-container-low: "#1E2925"
    surface-container: "#26332E"
    outline: "#7D8782"
    outline-variant: "#2C3A34"
    primary-accent: "#A0D1BC"
    primary-container: "#174234"
    on-primary-container: "#BCEDD7"
    secondary-container: "#3D2E00"
    on-secondary-container: "#FFEFCF"
    tertiary-container: "#24302B"
    on-tertiary-container: "#DCE4DF"
    error-text: "#FFB4AB"
    error-container: "#5C1414"
    on-error-container: "#FFDAD6"
    success-text: "#A0D1BC"
```

## Typography

Headings use **Plus Jakarta Sans** in bold and semibold weights for geometric academic authority, while body text, course labels, and timestamps use **Open Sans** for clean legibility on mobile screens. **Source Code Pro** is reserved for course codes or tabular time figures when needed. Thin outline icons use Material Symbols Outlined (`wght: 300`).

```yaml
typography:
  display-sm:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.4px
  headline-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.15px
  title-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  title-sm:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  body-lg:
    fontFamily: "Open Sans"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Open Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0.1px
  body-sm:
    fontFamily: "Open Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.2px
  label-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Open Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Open Sans"
    fontSize: 11px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
```

## Layout & Spacing

The layout follows a **single-column mobile fluid grid** (`390px` portrait reference) with `16px` (`gutter-md`) horizontal page margins and generous vertical rhythm (`24px` between major sections, `12px` between sibling task cards). Bottom navigation sits in a fixed `80px` Material 3 navigation bar with generous bottom clearance (`pb-28`) on the scrollable main content so the floating action button never obscures the last task card.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 20px
  gutter-xl: 24px
  section: 32px
  page-margin: 16px
```

## Elevation & Depth

Hierarchy relies on **tonal surface contrast** (pure white cards over warm off-white `#F7F6F2`) paired with ultra-soft ambient shadows (`0 2px 10px rgba(11, 61, 46, 0.05)`) and hairline `1px` `outline-variant` borders where needed. The hero card uses a rich forest green gradient (`#0B3D2E` → `#0F4A38`) with elevated depth (`0 8px 24px rgba(11, 61, 46, 0.18)`).

## Shapes

Cards use generous, friendly **20px–24px** rounded corners (`rounded-lg` = `20px` for task cards, `rounded-xl` = `24px` for the hero deadline card). All filter chips, course tags, status badges, and action buttons are **pill-shaped** (`rounded-full`).

```yaml
rounded:
  sm: 8px
  md: 12px
  DEFAULT: 16px
  lg: 20px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions follow Material Design 3 springy yet calm transitions: state changes on filter chips, task completion toggles, and bottom-nav indicators settle in `150ms`–`200ms` with `cubic-bezier(0.2, 0, 0, 1)`. Only `transform`, `opacity`, and color properties animate.

```yaml
motion:
  state-change:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-enter:
    duration: 250ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Copy is written in natural, polite Indonesian suited for university students:
- **Tone:** Warm, encouraging, and organized—never pushy or robotic.
- **Capitalisation:** Sentence case for task titles, subtitles, and action buttons (`Tandai selesai`); concise title case for course names and navigation tabs (`Tugas`, `Mata Kuliah`, `Pengaturan`).
- **Time & Deadlines:** Relative Indonesian time on urgent cards (`2 jam lagi`, `Hari ini, 23:59`, `Kemarin, 17:00`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
