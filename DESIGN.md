---
version: alpha
colors:
  paper: "#F2EEE4"
  surface: "#FAF8F2"
  ink: "#17211F"
  inkMuted: "#4F5A56"
  rule: "#CFC8B6"
  primary: "#1F4D45"
  danger: "#A4412A"
  ochre: "#8A6D2F"
  slate: "#4A5D78"
typography:
  display:
    fontFamily: "Source Serif 4, serif"
  sans:
    fontFamily: "IBM Plex Sans, sans-serif"
  mono:
    fontFamily: "IBM Plex Mono, monospace"
rounded:
  DEFAULT: "2px"
spacing:
  unit: "4px"
components:
  button:
    radius: "2px"
  panel:
    border: "1px solid #CFC8B6"
---

## Overview

College ballot is an editorial civic interface for students and election administrators. Its signature is a ruled ledger layout that makes process and state readable without decorative dashboard styling.

## Colors

Paper and surface distinguish the application background from bordered working areas. Teal indicates the primary action and LIVE state. Brick is reserved for errors and irreversible state. Ochre marks a paused or cautionary condition. Flat fills only.

## Typography

Source Serif 4 gives section headings institutional clarity. IBM Plex Sans handles body and controls. IBM Plex Mono identifies hashes, IDs, and audit values.

## Layout

Use a constrained wide column, left-aligned headings, ruled tables, narrow label columns, and 4px-based spacing. Tables own horizontal scroll on narrow screens.

## Elevation & Depth

No shadows. Surfaces use paper fills, 1px rules, and whitespace to establish hierarchy.

## Shapes

Rectangular controls and panels use 0 to 2px radius. State is described with text inside a bordered tag.

## Components

Use shared Button, Field, Alert, StateTag, SkeletonTable, Footer, and election panels. Buttons are 44px minimum height. Async tables use flat skeleton rows.

## Do's and Don'ts

Do use semantic native controls, visible focus, direct action labels, and plain error messages. Do not use gradients, shadows, icon libraries, rounded pills, color-only state, or hover motion.
