# PrismCalc Design & Motion Showcase

- **HyperFrames Composition**: `index.html` (`1920x1080`, `30fps`, `10s` seekable GSAP timeline registered on `window.__timelines["main"]`).
  - Act 1 (0–3.2s): Animated faceted glass Prism logo sting with refracted spectral beams and kinetic wordmark.
  - Act 2 (3.2–10s): Interactive Android phone mockup showing `Simple ↔ Scientific` morph, expression preview, glowing `=` press physics, and live crossfades across *Obsidian*, *Solar*, *Emerald*, and *Editorial* themes.

## Preview & Render (on a PC/Mac or Node 20+ environment)

```bash
npx hyperframes lint
npx hyperframes check
npx hyperframes preview
npx hyperframes render --output prismcalc-showcase.mp4
```

You can also open `index.html` directly in any browser (with GSAP loaded from CDN) to inspect the layout.
