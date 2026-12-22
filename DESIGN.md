# WorkforceOS Design Direction (PrimeNG 16 Sakai Dashboard Theme)

## Identity & Audience
WorkforceOS is an operational workforce management platform used by shift supervisors, HR administrators, and floor managers across day and night shifts. The UI uses **PrimeNG 16** structured in the **Sakai Enterprise Dashboard** pattern: a persistent vertical navigation sidebar, a compact utility topbar with a working Light/Dark theme switcher, structured data tables (`p-table`), semantic status tags (`p-tag`), and accessible modal dialogs (`p-dialog`).

## Liveliness Dials
- **Dial:** `ENERGY 2 / RHYTHM 2 / MOTION 1`
- **Design Read:** Enterprise operational dashboard for shift supervisors and HR teams, in a Sakai structured data-first language, dial `ENERGY 2 / RHYTHM 2 / MOTION 1`.

## Color System (WCAG AA Verified in Light & Dark Modes)
Core palette uses 2 neutral surface tiers + 1 solid royal-blue primary accent (`R-29`), plus semantic status tokens for operational states (active, warning/break, critical/high risk). No decorative gradients (`R-01`).

### Light Mode (`[data-theme="light"]`, default)
- `--surface-ground`: `#f1f5f9` (page canvas separating cards from background)
- `--surface-card`: `#ffffff` (elevated panels, sidebar, topbar, tables)
- `--surface-hover`: `#e2e8f0` (interactive row and menu hover state)
- `--surface-border`: `#64748b` (form control and interactive boundaries, >= 4.7:1 on white)
- `--surface-divider`: `#cbd5e1` (structural card and table row dividers)
- `--text-color`: `#0f172a` (primary copy, 17.8:1 on white)
- `--text-color-secondary`: `#475569` (labels and metadata, 7.5:1 on white)
- `--primary-color`: `#1d4ed8` with `--primary-color-text`: `#ffffff` (6.7:1 contrast)

### Dark Mode (`[data-theme="dark"]`, night-shift operator mode)
- `--surface-ground`: `#0b1120` (low-glare night floor canvas)
- `--surface-card`: `#111827` (cards, sidebar, topbar, tables)
- `--surface-hover`: `#1e293b` (interactive hover surface)
- `--surface-border`: `#64748b` (form control and interactive boundaries, 3.75:1 on `#111827`)
- `--surface-divider`: `#334155` (structural dividers)
- `--text-color`: `#f8fafc` (primary copy, 16.9:1 on `#111827`)
- `--text-color-secondary`: `#cbd5e1` (labels and metadata, 11.2:1 on `#111827`)
- `--primary-color`: `#60a5fa` with `--primary-color-text`: `#0b1120` (7.9:1 contrast)

## Typography (`R-06`)
- **Primary UI Font (`IBM Plex Sans`):** Chosen for high x-height legibility in dense tables, employee directories, and form labels across desktop and tablet screens.
- **Tabular Data Font (`IBM Plex Mono`):** Reserved strictly for live shift clocks, attendance timestamps, KPI figures, and employee codes (`EMP-001`) so digits align vertically (`font-variant-numeric: tabular-nums`).

## Icon Relevance Map (`R-04`)
PrimeIcons (`pi`) are used only where they reinforce navigation scanning or control state, always paired with visible text or `aria-label` and `aria-hidden="true"` on the glyph:
- `pi-chart-bar`: Overview (workforce KPIs and department breakdown)
- `pi-users`: Employees (staff directory and assignments)
- `pi-clock`: Attendance (live time clock and session history)
- `pi-shield`: Risk intelligence (coverage protection and operational risk alerts)
- `pi-comments`: AI Assistant (conversational Q&A interface; avoids generic AI sparkle/robot glyphs)
- `pi-building`: Tenant Admin (organization directory and seat subscriptions)
- `pi-sun` / `pi-moon`: Theme switcher (indicates Light vs Dark mode)
- `pi-bars` / `pi-times`: Sidebar/drawer open and close triggers
- `pi-sign-out`: End authenticated session

## One-Line Decision Reasons (`R-31`)
- **Color:** Solid royal blue (`#1d4ed8` / `#60a5fa`) over slate surfaces separates interactive primary actions from amber/red operational risk alerts without colliding with warning badges.
- **Layout:** Persistent left vertical sidebar + compact Sakai utility header keeps all 6 modules one click away while reserving horizontal width for data tables and Container Queries (`@container main`).
- **Typography:** Pairing `IBM Plex Sans` prose with `IBM Plex Mono` tabular numerals prevents clock jitter and aligns numeric columns.
- **Spacing:** Fluid `clamp()` container padding (`1rem` mobile to `2rem` desktop) and `44px` (`2.75rem`) minimum touch heights balance desktop density with mobile thumb usability.
- **Cards & Tables:** Cards group distinct operational decisions (KPI summary, department bars, live clock, `p-table` records), while `p-table` handles sorting, pagination, and responsive row stacking below `640px`.
- **Theme Toggle:** Built-in Light and Dark mode supports both bright office monitors and low-light night-shift control desks (`R-21`, `R-34`).
