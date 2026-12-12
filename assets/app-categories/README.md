# App category seed catalog

`catalog.json` is the editable source and `catalog.json.gz` is the byte-for-byte reproducible hosted payload.

The initial mapping is a small hand-curated seed for well-known Android package IDs. Entries were selected from public app identity knowledge and package IDs exposed by app publishers; this is not a scraped Play Store dataset. Package IDs and category assignments are factual identifiers, with no app labels, user data, or profile information. Review additions individually and remove entries whose mapping is uncertain. The catalog schema is `{"version":1,"categories":{"package.id":"CATEGORY"}}`; category IDs are the stable `AppCategory` enum names.

Regenerate and verify the payload from this directory:

```sh
python3 verify_catalog.py
python3 verify_catalog.py --check
```

The verifier checks schema, package IDs, allowed categories, limits (512 KiB compressed and 2 MiB decoded), and deterministic gzip output. Use `--check` in CI to verify the checked-in compressed payload without changing files. To override the host, set `-PappCategoryCatalogUrl=https://your-static-host/path/catalog.json.gz`.

The fork hosts the seed as the [catalog v1 release asset](https://github.com/jmanoj0905/Kvaesitso/releases/download/app-category-catalog-v1/catalog.json.gz). Builds use this URL by default. Pass `-PappCategoryCatalogUrl=` to disable catalog downloads.
