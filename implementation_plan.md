# Enhance Instructor Dashboard UI and Curve Line Charts

## Goal Description

Upgrade the visual design of the **Instructor Dashboard** to a premium, modern look and make the line charts display with a smoother, more curved appearance. This includes:
- Applying a cohesive design system (colors, typography, glassmorphism, micro‑animations).
- Updating CSS for layout, hover effects, and transitions.
- Adjusting the line‑chart component to use a higher tension value for smoother curves.
- Ensuring the changes are responsive and maintain accessibility.

## User Review Required

> [!IMPORTANT]
> Review the proposed design direction and confirm the desired curvature for the line charts (e.g., tension value). If you have a specific color palette or branding guidelines, let us know.

## Proposed Changes

---
### Component: Instructor Layout CSS

- **[MODIFY]** `instructor-layout.component.css`
  - Introduce CSS variables for a unified color palette (primary, secondary, background, surface, text).
  - Apply glassmorphism to cards (`.chart-card`, `.schedule-card`, `.stat-card`).
  - Add subtle box‑shadow and backdrop‑filter for depth.
  - Update hover states with scale and translate effects.
  - Use a modern Google Font (e.g., **Inter**) via `@import`.
  - Add transition animations for interactive elements.

---
### Component: Instructor Dashboard HTML

- **[MODIFY]** `instructor-dashboard.component.html`
  - Replace static class names with the new design tokens where appropriate.
  - Wrap chart containers in a `<div class="card-glass">` to apply glassmorphism.
  - Add `aria-label`s for accessibility.

---
### Component: Line Chart Component

- **[MODIFY]** `src/app/features/performance-analytics/shared/charts/line-chart/line-chart.ts` (if exists) or adjust usage in HTML.
  - Set default `[tension]` to `0.3` (or a value you confirm) for smoother curves.
  - Add CSS for smooth transition on data updates.

- **[MODIFY]** `instructor-dashboard.component.html`
  - Change `[tension]="0.1"` to `[tension]="0.3"` (or the chosen value).

---
### Component: Global Styles (optional)

- **[MODIFY]** `styles.css` or a design‑system file
  - Define the CSS variables and import the Google Font globally.

## Open Questions

> [!WARNING]
> - **Curvature Value**: Do you prefer a tension of `0.3` (moderate curve) or `0.4` (more pronounced)?
> - **Color Palette**: Any brand colors you want to incorporate, or should we use a curated dark‑mode friendly palette?
> - **Animations**: Should we add entrance animations for cards (e.g., fade‑in, slide‑up) on page load?

## Verification Plan

### Automated Tests
- Run `ng test` to ensure no compilation errors after CSS/HTML changes.
- Lint the project (`ng lint`) for style issues.

### Manual Verification
- Serve the app (`ng serve`) and visually inspect the Instructor Dashboard:
  - Cards should display glass‑like background with subtle blur.
  - Hovering cards should slightly lift and change shadow.
  - Line charts should appear smoother (curved lines).
  - Ensure responsiveness on mobile breakpoints.
- Verify that the dark mode toggle still works and colors adapt correctly.

---
*Please approve this implementation plan or provide feedback on the open questions.*
