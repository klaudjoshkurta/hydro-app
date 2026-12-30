# Store listing assets

Fishbowl can produce Google Play screenshots on a Linux JVM. No emulator, device, or KVM is required.

The pipeline has two steps:

1. Roborazzi + Robolectric render the real Compose screens with test-only sample data.
2. `tools/store-assets/compose_store_assets.py` frames those renders and writes the feature graphic.

## Regenerate

From the repository root, with an Android SDK installed (`local.properties` or `ANDROID_HOME`):

```bash
./gradlew :app:generateStoreAssets
```

That records screenshots, then composes the store images. The two steps can also run separately:

```bash
./gradlew :app:recordRoborazziDebug --tests com.klaudjoshkurta.fishbowl.screenshots.StoreScreenshotsTest
python3 tools/store-assets/compose_store_assets.py
```

`recordRoborazziDebug` is the screenshot command. Existing unit tests still run with `./gradlew :app:testDebugUnitTest`. The first Robolectric run downloads an Android SDK jar; this project points that download at Google’s Maven Central mirror so a rate-limited `repo1.maven.org` does not block recording.

Outputs:

| Path | What it is |
| --- | --- |
| `store-assets/raw/{en,el}/{light,dark}/*.png` | Raw 1080×2400 phone renders |
| `store-assets/play/{en,el}/phone/*.png` | Framed 1080×1920 Play screenshots (light) |
| `store-assets/play/{en,el}/phone-dark/*.png` | Same frames from the dark renders |
| `store-assets/play/{en,el}/feature-graphic.png` | 1024×500 feature graphic |

Headlines live in `tools/store-assets/headlines.json`. Edit that file and rerun the Python script to reframe without recording again.

The framing script needs Python 3 and Pillow (`pip install pillow`). Headlines use Noto Sans so Greek glyphs render.

## What the screenshot tests do

`StoreScreenshotsTest` draws each listing screen at `w360dp-h800dp-xxhdpi` (1080×2400). Sample content is in `ScreenshotSampleData` in the test source set. Screens are composed with `LocalInspectionMode`, which this app already uses for Studio previews: stickers decode on the first frame, looping fish motion freezes, DiceBear avatars stay offline, and bottom sheets draw inline.

Languages come from `app/src/main/res/xml/locales_config.xml` (English and Greek). Both light and dark themes are recorded.

Screens that are not rendered:

- Photo-container camera / ML Kit background removal (needs a camera and Google Play services)
- Custom photo containers in History (same dependency)
- History is recorded, but Robolectric’s `SimpleDateFormat` treats the narrow weekday pattern `EEEEE` as a full weekday name, so the calendar headers wrap. The framed Play set uses Daily goal instead.

Those camera flows stay out of the listing set. Built-in cups, the fishbowl, daily goal, Achievements, onboarding, Menu, tips, and Settings cover the product.

## Reuse on another Compose app

1. Keep screenshot tests and sample data in the test source set. Render the real screen composables with fake state; do not boot Hilt, Room, or the network.
2. If a screen loads artwork asynchronously, give previews and tests a synchronous path (this app uses `LocalInspectionMode`).
3. Point `roborazzi.outputDir` at `store-assets/raw` and write `{lang}/{theme}/{screen}.png`.
4. Copy `tools/store-assets/` and replace colors, fonts, headlines, and feature-graphic artwork with the other app’s theme.
5. Skip any screen that needs Play services, maps, ads, or a camera, and document that gap. Also check JVM date formatting if a screen uses narrow `SimpleDateFormat` patterns.

Production UI, package structure, and signing stay untouched. The only Gradle changes are test dependencies, Robolectric unit-test options, and the `generateStoreAssets` task.
