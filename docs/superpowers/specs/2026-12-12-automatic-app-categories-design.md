# Automatic app categories

## App browsing

Open the app view to **Categories**. Tap **A–Z** or swipe horizontally across the apps to switch views. Use the existing app grid or list setting in both views. Categories add section headings and show every app in its section. A–Z shows one alphabetical list or grid. App icons, labels, and actions follow Kvaesitso’s existing styling and controls.

```text
Search apps and other items
[ Categories ]  [ A–Z ]

Social
Signal    WhatsApp

Travel & Maps
Maps      Transit

Other
…
```

Each app appears in one category. Hide empty categories, alphabetize apps within each group, and put **Other** last. Show the tabs when the all-apps view is enabled and the search query is empty. Typing uses the existing search results. Keep Favorites and profile controls in place, and group only the apps already visible in the selected profile. Hidden apps and apps in locked profiles follow the existing visibility rules. The swipe applies to app content so it does not replace the profile controls or vertical scrolling.

## Catalog and classification

The chosen approach is one shared, versioned catalog published as a compressed file over HTTPS. Kvaesitso downloads the same URL for every device and matches package IDs locally. The file contains only package IDs and stable category IDs. Category labels are localized in the launcher. The catalog maintainer can update the mapping independently of launcher releases. Seed the catalog with a small curated set, publish the source mapping and its provenance, and expand it using sources with documented permission for redistribution.

The first release uses the [catalog v1 release asset](https://github.com/jmanoj0905/Kvaesitso/releases/download/app-category-catalog-v1/catalog.json.gz) in the fork. Development can use a local fixture before that URL is available. Release configuration supplies the catalog URL. A build with no configured URL uses Android categories and Other. Publish and verify the hosted seed before declaring the online feature ready for release. Follow the project’s distribution policy for external services when choosing which variants configure the URL.

A static file fits the requested small footprint and keeps installed app IDs on the phone. A package lookup API would reduce the payload for a single device and would send package IDs to a service at lookup time. An Android-only approach would remove the download and use the categories Android provides, which can be missing or too broad for this UI. [Android application category reference](https://developer.android.com/reference/android/content/pm/ApplicationInfo#category)

Use the catalog category when it recognizes a package, then use Android’s category where available, then **Other**. Group immediately using the last valid cache and Android metadata. Refresh in the background when the app view is opened and the catalog is stale. Throttle attempts to once per day and use conditional requests when supported. Cache one last valid copy and replace it atomically after validation. Keep the existing copy on download, validation, or compatibility failure. New installs use the cached catalog immediately. Installs, removals, searches, and profile changes trigger no package-specific requests. Use the platform HTTPS stream and the project’s existing JSON dependency. Start with limits of 512 KiB transferred and 2 MiB decoded, and use a fixture to verify that the seed catalog fits.

Catalog refresh is a browsing operation and runs independently of the **Online Results** search filter. It sends the same catalog request regardless of the selected profile, current search, or installed apps.

The initial category list is Social, Games, Entertainment, Creativity, Productivity, Finance, Shopping, Travel & Maps, News, Utilities, and Other. This is a proposed starting list. The catalog can expand coverage within these categories through regular data updates.

## Existing manual tags

Remove app tag editing and assignment from app customization, tag settings, and Favorites editing. Manual tagging continues for other supported items. An existing app tag becomes an app search keyword. A mixed tag keeps its other items, and a tag with only app members stops appearing as a manual group. Individual Favorites keep working.

Preserve keywords independently of editable tags so that renaming, merging, or deleting a manual tag cannot change an old app keyword. Handle both launcher upgrades and restoring older backups. Preserve the existing app identity, including its profile, for each keyword. Conversion must be safe to repeat and preserve all non-app tag associations.

## Verification

- Open both tabs by tap and swipe. Check scrolling, keyboard search, app launch, long press, and list and grid preferences.
- Check hidden apps, work profiles, and locked and unlocked Private Space in both tabs.
- Exercise cold start offline, a last valid cache, a catalog update, a malformed or oversized file, and install and removal events. Verify the refresh request contains no installed app data.
- Upgrade and restore samples with app-only and mixed tags. Check that app keywords still find the original apps, other items remain grouped, and later edits to those groups leave app keywords intact.
