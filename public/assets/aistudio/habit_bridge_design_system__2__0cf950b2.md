---
name: "Habit Bridge"
description: "High-contrast dark-mode mobile habit reminder and focus timer system built on Swift Red, Bridge Charcoal, Route Black, and Montserrat."
---

## Overview

Habit Bridge is a disciplined, high-contrast mobile habit tracker, reminder, and focus timer application. Built around a bold dark-mode aesthetic, it pairs deep Route Black backgrounds with Bridge Charcoal cards and high-energy Swift Red accents to keep daily routines, active timers, and streaks unmistakable at a glance.

The design style is **High-Contrast Modern**: crisp geometric typography, generous `24px` rounded card surfaces inspired by the brand swatch geometry, clear visual hierarchy, and zero decorative clutter.

## Colors

The palette preserves the four core brand colors verbatim and pairs them with neutral tonal steps for subtle dividers, muted metadata, and interactive states.

- **Swift Red (`#D30000`)**: Primary buttons, active navigation states, progress indicators, and timer rings.
- **Bridge Charcoal (`#383838`)**: Elevated card surfaces, secondary containers, and input fields.
- **Route Black (`#000000`)**: Primary app background and header/navigation chrome.
- **Clear White (`#FFFFFF`)**: Primary typography and high-contrast icons on dark and red surfaces.

```yaml
colors:
  swift-red: "#D30000"
  bridge-charcoal: "#383838"
  route-black: "#000000"
  clear-white: "#FFFFFF"
  primary: "#D30000"
  on-primary: "#FFFFFF"
  primary-container: "#410000"
  on-primary-container: "#FFDAD4"
  primary-soft: "#930000"
  surface: "#000000"
  on-surface: "#FFFFFF"
  surface-container-low: "#1B1C1C"
  surface-container: "#383838"
  on-surface-container: "#FFFFFF"
  surface-container-high: "#474747"
  on-surface-variant: "#C8C6C6"
  outline: "#5F5E5E"
  outline-variant: "#474747"
  success: "#4ADE80"
  on-success: "#000000"
```

## Typography

**Montserrat** is the sole brand typeface across all headlines, numbers, body copy, and interface labels. Its geometric proportions and clean legibility carry both bold numeric readouts (streaks, countdowns, alarm times) and compact mobile labels. Numeric readouts use `tabular-nums` so timers and counters never jitter.

```yaml
typography:
  display-lg:
    fontFamily: "Montserrat"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Montserrat"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Montserrat"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Montserrat"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Montserrat"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Montserrat"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Montserrat"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Montserrat"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Montserrat"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.2px
  label-md:
    fontFamily: "Montserrat"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.3px
  label-sm:
    fontFamily: "Montserrat"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.3px
```

## Layout & Spacing

Mobile-first single-column layout (`390px` viewport) with `20px` horizontal page padding and a consistent `4px` / `8px` spacing scale. Content sits above a persistent bottom navigation bar (`Today`, `Timer`, `Alarms`, `Progress`) with generous bottom clearance so the last card never hides behind the dock.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 20px
  section: 24px
  page-margin: 20px
```

## Elevation & Depth

Hierarchy relies on **tonal surface contrast** rather than drop shadows. Route Black (`#000000`) anchors the canvas, while Bridge Charcoal (`#383838`) lifts interactive habit cards, alarm rows, and chart containers forward. Subtle `1px` `outline-variant` (`#474747`) borders define secondary controls without visual noise.

## Shapes

Inspired by the rounded bottom corners of the Habit Bridge brand swatches, primary cards and containers use a generous `24px` (`rounded-xl`) corner radius. Nested elements step down to `16px` (`rounded-md`) or `12px` (`rounded`), while primary buttons, toggles, and day pills use full pill rounding (`9999px`).

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are crisp and immediate, matching the athletic precision of the red-and-black palette. Button presses, habit check-offs, and toggle switches respond in `120ms` with `ease-out`. View transitions and progress ring updates decelerate smoothly over `220ms`.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone**: Direct, encouraging, and action-oriented. No fluff or filler copy.
- **Capitalisation**: Sentence case for greetings, habit names, and helper text; concise title case for navigation labels (`Today`, `Timer`, `Alarms`, `Progress`).
- **Actions**: Verb-led labels (`Save Habit`, `Start Focus`, `Pause`, `Reset`).
- **Numbers**: Always use `tabular-nums` for countdowns (`25:00`), alarm times (`07:30 AM`), and streak counts (`14 days`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Toggle** → `@components/toggle.html` — `toggle-standard`, `toggle-label`, `toggle-description`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
