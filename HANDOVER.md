# Checkpoint contributor handover

Run the app configuration on an Android device or emulator. Select Try as a contributor or create a local demo profile. Demo sign-in accepts 123456 without sending a message. A nickname change keeps the same history. Use Me → Privacy and data → Clear demo data only when you intend to remove all local checks.

## Try a visit

1. Tap the red camera under Check. Grant camera permission and take 5–10 photos. Switch between the rear and front lenses when available. Tap thumbnails to inspect, remove or replace. Only use permitted photos. No automatic blur is applied.
2. Enter a place name. Foreground location can fill editable coordinates and accuracy. Type latitude and longitude if GPS is unavailable. Mark one or more access topics.
3. Describe the problem and what you observed, then answer four questions. Measure a ramp or skip that optional step.
4. Review, submit and check the local thank-you receipt. No network upload occurs. Try offline queueing and retakes from Visit details.
5. The journal now includes location, problem, findings and a replaceSecond flag. Photos live in private no-backup storage. Selfies and precise coordinates require explicit privacy and retention review before any future upload.

## Place reports and reviews

The stored root visit ID identifies a local report. Ratings reference it through parent. Use Map → Demo Hall → Revise on site on the test emulator. Other installations start with their own local journal. The new camera flow accepts 5–10 photos. A rating accepts 0–1. Stage changes are local simulations. Pending decisions earn 50 points only after demo verification.

Name matching normalizes punctuation, case and spacing, and checks some nearby variants. It cannot guarantee uniqueness across devices or resolve branches. Before launch use canonical venue IDs, server-side geospatial matching, distinct reviewer identities, independent reviews and authoritative reward decisions. Do not use face detection to infer accessibility or verify a place. Media privacy and verification services are pending.

Nearby prompts are optional on Home while the app is foregrounded. Ratings require a recent precise device reading, within 100 m of the report and with reported accuracy at most 75 m. These are provisional demo thresholds. The location pin is based on automatic or manually supplied coordinates. Existing records without usable coordinates remain view-only.

Leaflet assets and their license live under assets/leaflet. By default the map uses an offline coordinate grid. The optional online street layer requests the visible tiles from OpenStreetMap. Provide a suitable tile service and attribution for production. The illustrative route is separate from the geographic map.

## Team integration

The app module reads SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY from environment variables or the root .env file. Copy .env.example if needed. Leave blank during UI work. Public values appear in BuildConfig and the APK. Keep service secrets on the server. No Supabase SDK or live data is used.

Under app/src/main/java/com/example/myapplication, mock/SamplePlaces.kt contains fixtures. feature/home/Journal.kt persists one local profile, places, visit IDs, ordered view tokens, responses, optional estimate and stage. Capture.kt owns CameraX and sensor UI. Quest.kt owns the simulated decisions. ContributorHome.kt handles navigation. Account.kt owns local demo sign-in and sample rewards.

Before live use, replace sample venues and the single-device journal with account-scoped data, stable IDs for questions and options, authenticated access, explicit consent, redaction, protected storage and retryable uploads. Replace local review and wallet controls with server-authoritative decisions. Never import sample entries as real evidence. Test permissions, privacy, hardware accuracy, accessibility and signed builds separately.

## Home review loop

Home summarizes the local journal. Reports and on-site ratings exclude drafts. Verified is a subset of those totals. Pending includes queued and under-review entries. The practice queue uses ReviewExamples.kt, ReviewQueue.kt and separate local preference keys. Practice history, drafts and suggested ratings are excluded from points, maps and place reviews. Replace examples with authorized peer tasks only after the team establishes independent reviewer eligibility and server-side validation.

## Contributor photo review

Home prioritizes geotagged submitted reports with locally available original photos. Resolve the parent ID to load those images. The rating attachment stays on the child record. No synthetic images or practice examples are substituted. The same-device demo is not independent peer validation. Production must require distinct accounts and access-controlled, privacy-reviewed media.

Reviewers assess the photo set from 1 to 5 or select Can’t tell (0). Missing legacy assessments use -1. The same four survey prompts are used for both roles. A review saves its own answers plus a snapshot of the original answers. Agreement is the rounded percentage of exact matches among questions with two recognized answers. Uncertain or missing responses are excluded. Zero comparable answers means no score. Photo opinion stays separate. Never use agreement alone to approve media, award points or rank a contributor. Version questions and migrate to stable answer IDs before localization or server sync.

## Impact rewards
Verified demo entries earn 50 points each. A sample tea voucher costs 100 points. Wallet reads previous redeemed totals and stores new redemption times locally. Older awards display report dates. Practice is excluded. Linked reviewer feedback shows agreement, photo opinion and notes separately. The backend team will need to authorize awards and redemptions and supply independent reviewer records.
