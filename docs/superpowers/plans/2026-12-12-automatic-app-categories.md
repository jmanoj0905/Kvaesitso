# Automatic App Categories Implementation Plan

> **For agentic workers:** Use subagent-driven development to implement and review each track.

**Goal** Add automatic app browsing categories with an online shared catalog and preserve prior app tags as keywords.

**Architecture** App data owns classification and the static catalog. Launcher UI groups its existing profile-filtered results. Tag conversion and editing boundaries live in the tag and custom attribute paths.

**Tech stack** Kotlin, Android, Compose, Room, Koin and the existing HTTP stack.

**Spec** docs/superpowers/specs/2026-12-12-automatic-app-categories-design.md

## Global constraints

No app IDs, profile data, or search text in catalog requests. Maintain existing search, Favorites, app actions, and profile visibility. Avoid extra dependencies. Treat the catalog as optional and keep the last valid data. Work in the existing feature worktree.

## Review focus

Verify first load offline and fallback classification. Reject corrupted or oversized replacements. Preserve legacy keywords when a mixed tag is renamed or removed. Keep both browsing tabs within the visible profile. Verify app installs are regrouped using cached data.

## Track 1. Catalog and classification

- [x] Add AppCategory and AppCategoryCatalog to data/applications. Expose AppCategoryCatalog.categories as StateFlow<Map<String, AppCategory>>, classify(app: Application, catalog: Map<String, AppCategory>): AppCategory with the catalog and Android fallbacks, and refreshIfStale() to use from UI.
- [x] Register the catalog with applications Koin bindings. Add optional release URL configuration, bounded validation, conditional background refresh and atomic last-good cache.
- [x] Supply a publishable curated seed and reproducible size/format verification. Exercise fallback priority, payload limits, and valid versus invalid replacements.

## Track 2. Browsing

- [x] Update SearchColumn and the app rendering helpers so a blank search shows Categories and A–Z, with Categories selected initially. Wire in the public contract from Track 1.
- [x] Render labeled sections using existing app controls and localized headings. Preserve lazy rendering, sorting, orientation, profile selection, lock controls, and keyboard selection. Support tapping and swiping.
- [x] Verify categories, list and grid, A–Z, and the nonempty search path.

## Track 3. Legacy tags

- [x] Update custom attribute queries and upgrade/restore handling to preserve app tags independently as keywords using existing saved app identity.
- [x] Remove app membership from manual tag inputs, pickers and Favorites editing. Preserve non-app tags and individual Favorites.
- [x] Verify upgraded and restored app-only and mixed data, including rename and deletion of the remaining manual tag.

## Integration

- [x] Review all tracks and run the narrowest relevant Gradle tasks, then a full app build where supported.
- [x] Validate the online request and catalog artifact. Publish and verify the authorized release asset on the fork, then configure its URL.
