# UI_UX_GUIDE.md

# Cliniqo AI — UI/UX Design Guide

> Design system, visual patterns, component guidelines, and layout reference for the frontend.
> For frontend coding standards (React, TypeScript rules), see **AGENTS.md §7**.
> For dashboard features and acceptance criteria, see **PRODUCT_REQUIREMENTS.md §3.8–3.9**.
> For frontend architecture and file structure, see **ARCHITECTURE.md §12**.

---

## 1. Design Principles

| Principle         | Description                                                    |
| ----------------- | -------------------------------------------------------------- |
| Clinic-first      | Designed for busy clinic staff — fast, scannable, zero friction |
| Accessible        | WCAG 2.1 AA compliant — readable, keyboard-navigable          |
| Responsive        | Desktop-primary, tablet-functional, mobile-aware               |
| Consistent        | Same patterns, spacing, and interactions everywhere            |
| Information-dense | Show relevant data upfront — minimize clicks to key actions    |

---

## 2. Color System

### 2.1 Brand Palette

| Token             | Hex       | Usage                                    |
| ----------------- | --------- | ---------------------------------------- |
| `primary-500`     | `#2563EB` | Primary buttons, active states, links    |
| `primary-600`     | `#1D4ED8` | Primary button hover                     |
| `primary-700`     | `#1E40AF` | Primary button active/pressed            |
| `primary-50`      | `#EFF6FF` | Primary background tints, selected rows  |
| `secondary-500`   | `#6366F1` | Secondary actions, accent elements       |

### 2.2 Semantic Colors

| Token             | Hex       | Usage                                    |
| ----------------- | --------- | ---------------------------------------- |
| `success-500`     | `#22C55E` | Completed appointments, confirmations    |
| `success-50`      | `#F0FDF4` | Success background                       |
| `warning-500`     | `#F59E0B` | Pending actions, approaching reminders   |
| `warning-50`      | `#FFFBEB` | Warning background                       |
| `error-500`       | `#EF4444` | Errors, cancellations, failed states     |
| `error-50`        | `#FEF2F2` | Error background                         |
| `info-500`        | `#3B82F6` | Information alerts, tips                 |

### 2.3 Neutral Palette

| Token             | Hex       | Usage                                    |
| ----------------- | --------- | ---------------------------------------- |
| `gray-900`        | `#111827` | Primary text                             |
| `gray-700`        | `#374151` | Secondary text                           |
| `gray-500`        | `#6B7280` | Placeholder text, disabled states        |
| `gray-300`        | `#D1D5DB` | Borders, dividers                        |
| `gray-100`        | `#F3F4F6` | Page background, subtle backgrounds      |
| `gray-50`         | `#F9FAFB` | Card backgrounds, alternating table rows |
| `white`           | `#FFFFFF` | Card surfaces, modals                    |

### 2.4 Appointment Status Colors

| Status       | Badge Color   | Background   | Text Color    |
| ------------ | ------------- | ------------ | ------------- |
| SCHEDULED    | `primary-500` | `primary-50` | `primary-700` |
| COMPLETED    | `success-500` | `success-50` | `success-700` |
| CANCELLED    | `error-500`   | `error-50`   | `error-700`   |
| NO_SHOW      | `warning-500` | `warning-50` | `warning-700` |
| RESCHEDULED  | `secondary-500`| `secondary-50`| `secondary-700`|

---

## 3. Typography

### 3.1 Font Stack

```css
font-family: 'Inter', system-ui, -apple-system, sans-serif;
```

Use [Inter](https://fonts.google.com/specimen/Inter) as the primary typeface. It is optimized for screen readability at small sizes — ideal for data-dense dashboards.

### 3.2 Type Scale

| Name      | Size   | Weight  | Line Height | Usage                          |
| --------- | ------ | ------- | ----------- | ------------------------------ |
| `h1`      | 30px   | 700     | 36px        | Page titles                    |
| `h2`      | 24px   | 600     | 32px        | Section headings               |
| `h3`      | 20px   | 600     | 28px        | Card titles, modal headers     |
| `h4`      | 16px   | 600     | 24px        | Sub-section headings           |
| `body`    | 14px   | 400     | 20px        | Default body text, table cells |
| `body-sm` | 13px   | 400     | 18px        | Secondary text, labels         |
| `caption` | 12px   | 400     | 16px        | Timestamps, metadata, hints    |

### 3.3 Tailwind Classes

```html
<!-- Page title -->
<h1 class="text-3xl font-bold text-gray-900">Today's Appointments</h1>

<!-- Section heading -->
<h2 class="text-xl font-semibold text-gray-900">Patient Details</h2>

<!-- Body text -->
<p class="text-sm text-gray-700">Appointment scheduled for 4:00 PM</p>

<!-- Caption -->
<span class="text-xs text-gray-500">Created 2 hours ago</span>
```

---

## 4. Spacing & Layout

### 4.1 Spacing Scale

Use Tailwind's 4px base spacing consistently:

| Token | Value | Usage                              |
| ----- | ----- | ---------------------------------- |
| `1`   | 4px   | Tight inline gaps                  |
| `2`   | 8px   | Icon-to-text gaps, compact padding |
| `3`   | 12px  | Small component padding            |
| `4`   | 16px  | Default component padding          |
| `5`   | 20px  | Section gaps                       |
| `6`   | 24px  | Card padding, section spacing      |
| `8`   | 32px  | Section separations                |
| `12`  | 48px  | Page-level spacing                 |

### 4.2 Page Layout

```
┌──────────────────────────────────────────────────────────────────┐
│  Sidebar (w-64, fixed)   │  Main Content Area                   │
│                          │                                       │
│  ┌────────────────────┐  │  ┌─ Header ──────────────────────┐   │
│  │  Logo / App Name   │  │  │  Page Title    [Search] [User]│   │
│  ├────────────────────┤  │  └────────────────────────────────┘   │
│  │  Navigation Links  │  │                                       │
│  │                    │  │  ┌─ Content ─────────────────────┐   │
│  │  Dashboard         │  │  │                                │   │
│  │  Appointments      │  │  │  Cards / Tables / Forms       │   │
│  │  Patients          │  │  │                                │   │
│  │  Doctors           │  │  │                                │   │
│  │  Conversations     │  │  │                                │   │
│  │  Analytics         │  │  │                                │   │
│  │  Settings          │  │  └────────────────────────────────┘   │
│  └────────────────────┘  │                                       │
└──────────────────────────────────────────────────────────────────┘
```

### 4.3 Responsive Breakpoints

| Breakpoint | Width    | Behavior                                  |
| ---------- | -------- | ----------------------------------------- |
| `sm`       | ≥640px   | Stack cards vertically                    |
| `md`       | ≥768px   | Sidebar collapses to icons                |
| `lg`       | ≥1024px  | Full sidebar visible, 2-column grids      |
| `xl`       | ≥1280px  | Full layout, 3-4 column metric grids      |

**Desktop-first approach:** The primary users (receptionists, clinic admins) work on desktop screens. Mobile is supported but not the primary experience.

---

## 5. Component Patterns

### 5.1 Buttons

| Variant     | Usage                                  | Tailwind Classes                                           |
| ----------- | -------------------------------------- | ---------------------------------------------------------- |
| Primary     | Main actions (Save, Book, Confirm)     | `bg-primary-500 text-white hover:bg-primary-600 rounded-lg px-4 py-2` |
| Secondary   | Alternate actions (Cancel, Back)       | `border border-gray-300 text-gray-700 hover:bg-gray-50 rounded-lg px-4 py-2` |
| Danger      | Destructive actions (Delete, Remove)   | `bg-error-500 text-white hover:bg-error-600 rounded-lg px-4 py-2` |
| Ghost       | Inline/subtle actions (Edit, View)     | `text-primary-500 hover:bg-primary-50 rounded-lg px-3 py-1` |
| Disabled    | Unavailable actions                    | `bg-gray-200 text-gray-400 cursor-not-allowed rounded-lg px-4 py-2` |

**Button rules:**

* One primary button per section maximum
* Destructive actions require confirmation modal
* Button labels should be verbs: "Book Appointment", "Save Changes", "Cancel"
* Loading state: replace label with spinner + "Saving..."

### 5.2 Cards

```html
<div class="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
  <h3 class="text-lg font-semibold text-gray-900 mb-4">Card Title</h3>
  <div class="text-sm text-gray-700">
    <!-- Content -->
  </div>
</div>
```

**Card usage:**

* Dashboard metric summaries
* Patient detail sections
* Appointment info blocks
* Settings sections

### 5.3 Tables

```html
<table class="w-full text-sm">
  <thead>
    <tr class="border-b border-gray-200 text-left text-gray-500 text-xs uppercase tracking-wider">
      <th class="pb-3 pr-4">Patient</th>
      <th class="pb-3 pr-4">Doctor</th>
      <th class="pb-3 pr-4">Time</th>
      <th class="pb-3 pr-4">Status</th>
      <th class="pb-3">Actions</th>
    </tr>
  </thead>
  <tbody>
    <tr class="border-b border-gray-100 hover:bg-gray-50">
      <td class="py-3 pr-4">Ramesh K.</td>
      <td class="py-3 pr-4">Dr. Sharma</td>
      <td class="py-3 pr-4">4:00 PM</td>
      <td class="py-3 pr-4"><StatusBadge status="SCHEDULED" /></td>
      <td class="py-3">...</td>
    </tr>
  </tbody>
</table>
```

**Table rules:**

* Striped rows or hover highlight — pick one (prefer hover)
* Always include pagination for lists > 10 items
* Sortable columns show sort indicator (▲ ▼)
* Empty state shows friendly message, not blank space

### 5.4 Status Badges

```tsx
function StatusBadge({ status }: { status: AppointmentStatus }) {
  const styles: Record<AppointmentStatus, string> = {
    SCHEDULED:   'bg-blue-50 text-blue-700',
    COMPLETED:   'bg-green-50 text-green-700',
    CANCELLED:   'bg-red-50 text-red-700',
    NO_SHOW:     'bg-amber-50 text-amber-700',
    RESCHEDULED: 'bg-indigo-50 text-indigo-700',
  };

  return (
    <span className={`px-2 py-1 rounded-full text-xs font-medium ${styles[status]}`}>
      {status.replace('_', ' ')}
    </span>
  );
}
```

### 5.5 Forms

| Pattern           | Guideline                                          |
| ----------------- | -------------------------------------------------- |
| Labels            | Above the input, `text-sm font-medium text-gray-700` |
| Placeholders      | Use as hints only, not as labels                   |
| Required fields   | Mark with `*` after label text                     |
| Validation errors | Red text below the input, show immediately on blur |
| Field spacing     | `space-y-4` between form fields                    |
| Submit button     | Right-aligned, primary variant                     |
| Cancel button     | Left of submit, secondary variant                  |

```html
<div class="space-y-4">
  <div>
    <label class="block text-sm font-medium text-gray-700 mb-1">
      Patient Name <span class="text-error-500">*</span>
    </label>
    <input type="text"
      class="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm
             focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
      placeholder="Enter patient name" />
    <!-- Error state -->
    <p class="mt-1 text-xs text-error-500">Patient name is required</p>
  </div>
</div>
```

### 5.6 Modals

| Property        | Value                                              |
| --------------- | -------------------------------------------------- |
| Overlay         | `bg-black/50` backdrop                             |
| Container       | `bg-white rounded-xl shadow-xl max-w-lg mx-auto`  |
| Header          | Title + close icon, bottom border                  |
| Footer          | Action buttons, right-aligned                      |
| Close behavior  | Click overlay, press Escape, or click close icon   |

**Modal usage:**

* Confirmation dialogs (cancel appointment, delete patient)
* Quick-view detail panels
* Form dialogs (manual booking, edit patient)

### 5.7 Toast Notifications

| Type    | Icon | Duration | Usage                          |
| ------- | ---- | -------- | ------------------------------ |
| Success | ✓    | 3 sec    | "Appointment booked"           |
| Error   | ✕    | 5 sec    | "Failed to save changes"       |
| Warning | ⚠    | 4 sec    | "Slot conflict detected"       |
| Info    | ℹ    | 3 sec    | "New WhatsApp message received" |

Position: top-right, stacked vertically. Auto-dismiss with manual close option.

---

## 6. Page Layouts

### 6.1 Dashboard (Home)

```
┌─────────────────────────────────────────────────┐
│  Welcome, [Name]                    [Date Today] │
├────────┬────────┬────────┬──────────────────────┤
│ Today's│ Pending│ No-Show│ Upcoming              │
│ Appts  │ Remind │ Rate   │ Reminders             │
│  12    │   3    │  8%    │   5                   │
├────────┴────────┴────────┴──────────────────────┤
│                                                  │
│  Today's Appointments (Table)                    │
│  ┌──────────────────────────────────────────┐   │
│  │ Time  │ Patient  │ Doctor   │ Status     │   │
│  │ 09:00 │ Ramesh K │ Dr. Shah │ SCHEDULED  │   │
│  │ 09:30 │ Priya M  │ Dr. Shah │ COMPLETED  │   │
│  │ ...                                      │   │
│  └──────────────────────────────────────────┘   │
│                                                  │
│  Recent Conversations (3 latest escalated)       │
│  ┌──────────────────────────────────────────┐   │
│  │ Patient │ Last Message │ Status │ Action  │   │
│  └──────────────────────────────────────────┘   │
└──────────────────────────────────────────────────┘
```

### 6.2 Appointment List

```
┌──────────────────────────────────────────────────┐
│  Appointments              [+ Book] [Filter ▾]   │
├──────────────────────────────────────────────────┤
│  Filters: [Date Range] [Doctor ▾] [Status ▾]    │
├──────────────────────────────────────────────────┤
│  ┌────────────────────────────────────────────┐  │
│  │ Time │ Patient │ Doctor │ Status │ Actions │  │
│  │ ...  │ ...     │ ...    │ ...    │ ⋮       │  │
│  └────────────────────────────────────────────┘  │
│                                                   │
│  ◀ Prev  Page 1 of 5  Next ▶                     │
└──────────────────────────────────────────────────┘
```

### 6.3 WhatsApp Conversation View

```
┌────────────────────────┬─────────────────────────┐
│  Conversation List     │  Chat Detail             │
│                        │                          │
│  [Search...]           │  Patient: Ramesh K.      │
│                        │  Phone: +91-98765-43210  │
│  🟡 Ramesh K.  2m ago │  Status: ESCALATED       │
│  🟢 Priya M.   1h ago │                          │
│  ⚪ Suresh P.  3h ago │  ┌─────────────────────┐ │
│                        │  │ [Patient] Hi, I want│ │
│  ● = Escalated         │  │ to book for tomorrow│ │
│  ○ = AI handling       │  │                     │ │
│                        │  │ [AI] Sure! Dr. Shah │ │
│                        │  │ is available at 3 PM│ │
│                        │  │                     │ │
│                        │  │ [Patient] Can I get │ │
│                        │  │ an earlier slot?    │ │
│                        │  │                     │ │
│                        │  │ 🔴 Escalated to you │ │
│                        │  └─────────────────────┘ │
│                        │                          │
│                        │  [Type reply...] [Send]  │
│                        │  [Resolve & Return to AI]│
└────────────────────────┴─────────────────────────┘
```

### 6.4 Analytics Dashboard

```
┌─────────────────────────────────────────────────┐
│  Analytics        [This Week ▾] [Export CSV]     │
├────────┬────────┬──────────┬────────────────────┤
│ Total  │ No-Show│ Cancel   │ Retention          │
│ Appts  │ Rate   │ Rate     │ Rate               │
│  156   │ 8.2%   │ 5.1%    │ 72%                │
├────────┴────────┴──────────┴────────────────────┤
│                                                  │
│  ┌──────────────────┐  ┌──────────────────┐     │
│  │ Appointments by  │  │ Bookings by      │     │
│  │ Doctor (bar)     │  │ Source (pie)      │     │
│  └──────────────────┘  └──────────────────┘     │
│                                                  │
│  ┌──────────────────┐  ┌──────────────────┐     │
│  │ Status Breakdown │  │ Peak Hours       │     │
│  │ (donut)          │  │ (heatmap/bar)    │     │
│  └──────────────────┘  └──────────────────┘     │
└──────────────────────────────────────────────────┘
```

---

## 7. Navigation Structure

### 7.1 Sidebar Navigation by Role

| Menu Item          | SUPER_ADMIN | CLINIC_ADMIN | RECEPTIONIST | DOCTOR |
| ------------------ | ----------- | ------------ | ------------ | ------ |
| Dashboard          | ✓           | ✓            | ✓            | ✓      |
| Clinics            | ✓           | —            | —            | —      |
| Appointments       | —           | ✓            | ✓            | ✓*     |
| Patients           | —           | ✓            | ✓            | —      |
| Doctors            | —           | ✓            | —            | —      |
| Conversations      | —           | ✓            | ✓            | —      |
| Analytics          | ✓           | ✓            | —            | —      |
| Settings           | ✓           | ✓            | —            | —      |

*DOCTOR sees only own appointments.

### 7.2 Active State

* Active nav item: `bg-primary-50 text-primary-700 font-medium border-l-3 border-primary-500`
* Inactive nav item: `text-gray-600 hover:bg-gray-50 hover:text-gray-900`

---

## 8. Empty States & Loading

### 8.1 Empty States

Every list/table must have a meaningful empty state:

```tsx
function EmptyState({ icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="text-center py-12">
      <div className="text-gray-400 text-4xl mb-4">{icon}</div>
      <h3 className="text-lg font-medium text-gray-900 mb-2">{title}</h3>
      <p className="text-sm text-gray-500 mb-6">{description}</p>
      {action && <Button variant="primary">{action}</Button>}
    </div>
  );
}

// Usage
<EmptyState
  icon="📅"
  title="No appointments today"
  description="When patients book via WhatsApp, appointments will appear here."
  action="Book Manually"
/>
```

### 8.2 Loading States

| Pattern          | Usage                                   |
| ---------------- | --------------------------------------- |
| Skeleton screens | Tables, cards, dashboard metrics        |
| Spinner          | Button loading, form submission         |
| Progress bar     | File uploads (future)                   |

Use skeleton screens over spinners for content areas — they feel faster and reduce layout shift.

### 8.3 Error States

* API error: Show inline error message with retry button
* Network error: Show top banner "Connection lost. Retrying..."
* 404 page: Friendly illustration with "Go to Dashboard" link

---

## 9. Accessibility Guidelines

| Requirement              | Implementation                                   |
| ------------------------ | ------------------------------------------------ |
| Color contrast           | 4.5:1 minimum for body text, 3:1 for large text |
| Keyboard navigation      | All interactive elements focusable via Tab        |
| Focus indicators         | `focus:ring-2 focus:ring-primary-500` on all controls |
| Screen readers           | All images have `alt`, icons have `aria-label`   |
| Form labels              | Every input has an associated `<label>`          |
| Error announcements      | Validation errors use `role="alert"`             |
| Skip navigation          | "Skip to content" link for keyboard users        |
| Reduced motion           | Respect `prefers-reduced-motion` for animations  |

---

## 10. Date & Time Formatting

Clinic software is time-sensitive. Use consistent formatting:

| Data          | Format             | Example             |
| ------------- | ------------------ | ------------------- |
| Date (display)| `DD MMM YYYY`      | `28 May 2026`       |
| Date (compact)| `DD/MM/YY`         | `28/05/26`           |
| Time          | `h:mm A`           | `4:00 PM`            |
| Date + Time   | `DD MMM, h:mm A`   | `28 May, 4:00 PM`   |
| Relative time | `X min/hours ago`  | `2 hours ago`        |
| Day of week   | Full name          | `Wednesday`          |

**Timezone:** All times displayed in clinic's local timezone. Store in UTC in the database, convert on display.

---

## 11. Charting & Data Visualization

### 11.1 Recommended Library

Use [Recharts](https://recharts.org/) — lightweight, React-native, composable.

### 11.2 Chart Color Palette

Use a consistent set of colors for multi-series charts:

```
Series 1: #2563EB (primary blue)
Series 2: #6366F1 (indigo)
Series 3: #22C55E (green)
Series 4: #F59E0B (amber)
Series 5: #EF4444 (red)
Series 6: #8B5CF6 (violet)
```

### 11.3 Chart Guidelines

* Always include axis labels and a legend
* Use tooltips for data point details
* Bar charts: appointments by doctor, by status
* Pie/donut charts: booking source breakdown, status distribution
* Line charts: trends over time (weekly/monthly)
* Keep charts simple — no 3D effects, no excessive gradients

---

## 12. Iconography

Use [Lucide Icons](https://lucide.dev/) — open source, consistent stroke width, tree-shakeable.

### Common Icon Mapping

| Concept          | Icon Name        |
| ---------------- | ---------------- |
| Dashboard        | `LayoutDashboard`|
| Appointments     | `Calendar`       |
| Patients         | `Users`          |
| Doctors          | `Stethoscope`    |
| Conversations    | `MessageSquare`  |
| Analytics        | `BarChart3`      |
| Settings         | `Settings`       |
| Search           | `Search`         |
| Add/Create       | `Plus`           |
| Edit             | `Pencil`         |
| Delete           | `Trash2`         |
| Phone            | `Phone`          |
| WhatsApp         | `MessageCircle`  |
| Notification     | `Bell`           |
| User/Profile     | `User`           |
| Logout           | `LogOut`         |
| Filter           | `Filter`         |
| Sort             | `ArrowUpDown`    |

Icon size: `16px` inline, `20px` in navigation, `24px` in empty states.

---

## 13. Dark Mode (Future)

Dark mode is **not in MVP scope** but the design system is structured for it:

* All colors reference tokens (not hardcoded hex values)
* Use Tailwind's `dark:` variant when implementing
* Backgrounds invert: `white → gray-900`, `gray-50 → gray-800`
* Text inverts: `gray-900 → gray-100`
* Borders lighten: `gray-300 → gray-700`

---

## 14. Design Checklist

Use this checklist when building any new page or component:

### Visual Consistency

- [ ] Uses colors from the defined palette (§2)
- [ ] Uses type scale from §3 (no arbitrary font sizes)
- [ ] Uses spacing scale from §4 (no arbitrary padding/margin)
- [ ] Status badges use the correct color mapping (§2.4)

### Interaction

- [ ] Primary action is visually prominent
- [ ] Destructive actions require confirmation
- [ ] Forms show validation errors on blur
- [ ] Loading states use skeleton screens for content areas
- [ ] Empty states show helpful message and action

### Accessibility

- [ ] All inputs have labels
- [ ] Focus states are visible
- [ ] Color contrast meets WCAG 2.1 AA
- [ ] Interactive elements are keyboard-accessible

### Responsiveness

- [ ] Renders correctly at `lg` (1024px) — primary target
- [ ] Doesn't break at `md` (768px) — sidebar collapses
- [ ] Content is readable at `sm` (640px) — cards stack
