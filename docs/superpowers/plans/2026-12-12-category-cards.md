# Category Cards Implementation Plan

> **For agentic workers:** Use subagent-driven development to implement and verify each track.

**Goal** Keep Favorites visually at the top and ship category cards, preview controls, and persisted drag ordering.

**Architecture** SearchColumn preserves the existing app/profile and favorite streams. Category cards render via the existing lazy list. Shared DataStore settings support both the Apps settings and the in-browser customization sheet. The reorder sheet uses the existing launcher drag grid.

**Tech stack** Kotlin, Compose, Koin, and the existing settings DataStore.

**Spec** docs/superpowers/specs/2026-12-12-category-cards-design.md

## Global constraints

Keep category classification automatic. Reuse app launch behavior, profile filtering, and the existing catalog. Keep the A–Z and typed search paths working with list or grid settings. Persist order by stable category ID. Provide accessible settings and drag alternatives.

## Review focus

Check reverse layout Favorites placement, narrow widths and larger text, icon versus card taps, profile locks while sheets are open, usage tie order, and the ordering of cards absent from a profile.

## Track 1. Shared settings

- [x] Add AppCategorySettings, CategoryDisplaySize, and CategoryPreviewSort in preferences.ui. Persist the settings through SearchUiSettings.appCategories and updateAppCategories.
- [x] Add reusable AppCategoryPreferences entries for columns, card size, icon size, preview count, labels, sorting, reorder, and reset. Surface them under Settings → Search → Apps and reuse the same entries in Categories.
- [x] Verify default values and bounded settings.

## Track 2. Category cards and detail

- [x] Add AppCategoryCards to render lazy rows of category previews. Tap an icon to launch and tap the card to open the selected category.
- [x] Add AppCategoryDetailsSheet to display all visible apps in that category, sharing the existing launch and icon components.
- [x] Verify icons at narrow sizes, label accessibility, and reverse row ordering.

## Track 3. Drag editor

- [x] Add AppCategoryReorderSheet with the existing drag grid, Save, dismissal, and accessible earlier/later actions.
- [x] Ensure unsaved order is discarded on dismissal and that completed order uses stable category IDs.

## Integration

- [x] Connect controls, app grouping, sorting, selected profile, sheets, and saved order to SearchColumn and the existing tab path.
- [x] Verify the debug APK, catalog tests, and JVM checks for saved order and settings. Update the user guide.

## Verification status

The debug APK compiled, six catalog tests passed, and JVM checks passed for category ordering, reset, and setting bounds. Device interaction testing requires an Android device or emulator.
