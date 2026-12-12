# Category cards and customization

The automatic categories browser opens with Favorites visually above the app controls, whenever Favorites is enabled. Below it, the existing profile selector controls which apps are visible. **Categories** remains the default tab, with **A–Z** available by tap or swipe. The A–Z tab retains the familiar app grid or list.

```text
Favorites
  Signal   Maps   Camera

Personal     Work
[ Categories ] [ A–Z ]     Customize

Social                      Travel & Maps
[Signal] [WhatsApp]         [Maps] [Transit]
```

## Cards

The Categories page shows a grid of labeled category cards using Kvaesitso's own styling. Each card shows a configurable preview of its apps. A tap on a preview icon launches that app. A tap on the title or card opens the complete category. The sheet shows the category title and the complete app grid. Closing it returns to the same place in the browser.

Cards contain only apps visible in the selected profile. Categories with no visible apps are omitted. The complete category reflects installs, removals, visibility changes, and catalog updates. App icons use the current icon theme and launch behavior.

## Controls and ordering

**Customize** on the Categories page opens controls with the same values as **Settings → Search → Apps → Categories**. Changes apply to the category cards and persist in launcher settings.

| Control | Proposed initial behavior |
| --- | --- |
| Columns | One, two, or three, default two. Fit fewer columns on narrow screens when needed to keep icons usable. |
| Card size | Compact, Standard, and Large, default Standard. |
| Preview icon size | Small, Medium, and Large, default Medium. |
| Preview count | Two through eight icons, default four. Icons wrap within a card. |
| App labels | Show or hide preview labels, shown by default. Preserve accessible names in both modes. |
| Preview order | A–Z or most used, default A–Z. Break usage ties alphabetically. |
| Category order | Reorder opens an edit mode with draggable cards. Reset restores the default order. |

In edit mode, card previews become inactive so dragging can start without launching an app. Provide accessibility actions to move a card earlier or later in the order. Save completed reorders across sessions. Persist by category ID and share the order across profiles so missing or temporarily empty categories retain their positions. New categories appear in the default order after any explicitly ordered categories. Reordering moves cards and leaves app classification automatic.

## Approaches

A card grid with a sheet preserves the current browsing scroll position and keeps the full category accessible without changing the main layout. Inline expansion keeps everything on one page and shifts other cards as it opens. A full-screen category gives its apps more space and introduces another navigation destination. The first version uses a sheet and reuses the existing launcher components for app icons, settings, and drag handling where they fit.

## Verification

Check Favorites placement in normal and reversed layouts, grid and list A–Z, card and icon taps, profile visibility, controls at both entry points, persistence, reset, and dragging with two or three columns. Check that preview icons and category titles remain usable at narrow widths and with larger text.
