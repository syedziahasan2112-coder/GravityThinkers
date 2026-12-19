# Checkpoint
The first release covers the Android contributor frontend. Students, volunteers and disabled contributors record observable facts about places. A contributor can stop or indicate uncertainty. The local contributor demo covers place discovery, guided capture, four questions, optional measurement, review, simulated verification and impact. See HANDOVER.md.
The backend team owns live data, authentication, validation and rewards. Keep samples visibly labelled. Never present sample observations as real access guidance.

## Supabase handover
Copy .env.example to .env at the project root if missing. Use plain unquoted KEY=value lines. Leave both entries empty during frontend development. Fill SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY locally and rebuild. Environment variables override the file. Use BuildConfig.SUPABASE_URL and BuildConfig.SUPABASE_PUBLISHABLE_KEY. Both fields are public in the APK. Only use sb_publishable_ keys. The backend team owns access policies and client integration.
