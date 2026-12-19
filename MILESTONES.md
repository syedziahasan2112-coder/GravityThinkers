# Checkpoint contributor frontend

Android contributor demo, 19 December 2026. No backend, real login, public lookup, automatic redaction or network uploads. The project still uses the temporary com.example.myapplication ID.

Emulator test on API 37.0 passed using sample views at Central Library. Completed all questions, skipped slope, queued offline, simulated reconnect, retook view 2, confirmed the answers survived and verified the result. Impact showed one visit and 50 demo points. Checkboxes indicate implemented frontend behaviour. Camera hardware, sensor accuracy, accessibility and physical device validation remain open.

M01.4 includes the optional .env template and blank-key build. The backend team owns Supabase integration. See HANDOVER.md for details.

M02 and M07 design update. Warm paper theme, bundled Bebas Neue and DM Sans, outlined controls, offset shadows and round tabs. Emulator build passed. Tested the lift, ramp and gate demo updates on API 37. No GPS or live routing. Reduced motion presets skip pin animations.

Current contributor flow supersedes the three-view sample. API 37 emulator test passed with both virtual cameras, four-photo blocking, five-photo unlock, ten-photo cap, one-time simulated coordinates, Demo Hall details, two observations, four questions, review, local receipt and replacement of the second photo. Physical device testing remains open.

Latest update supersedes earlier map and location notes. M06–M10 now support opt-in foreground nearby prompts, Leaflet 1.9.4, mandatory coordinates, topic selection and a linked rating with up to one photo. Verified on API 37 using the simulated Demo Hall GPS location. Tapping the single pin opened the prior report with 10 photos plus a separate linked rating with one photo. Street tiles, background notifications, real media checks, shared venue matching and real rewards are outside the tested path.

M09 observations are compulsory for new reports and linked ratings. ObservationTest passed for blank fields, draft routing and rating validation. Debug APK installed on API 37.

Home review loop • M06 now shows personal totals, recent activity and five separate practice reports. Emulator test passed for required notes, feedback, next report and unchanged contribution totals. Sample reviews stay separate from real reports and rewards.

Photo review update • Home uses the contributor’s original local photos. Text-only practice remains separate. API 37 test used Demo Hall with ten source photos and one separate review attachment. The independent four-question comparison returned 2/3 (67%) with one excluded and a separate uncertain genuineness rating. Three observation and comparison tests passed.

Impact rewards update. Impact shows earned, redeemed and available demo points, filters for verified checks, pending contributions and drafts, plus linked reviewer feedback. Wallet adds redemption confirmation and local history. Emulator checks passed for filters, feedback, reward history and insufficient points. Six unit tests passed. Successful redemption was tested through balance calculations only.

Fullscreen camera update. The Check tab opens an edge-to-edge CameraX preview with a centred shutter, lens switch, optional flash, grid, counter and photo review. API 37 emulator checks passed for switching, framing grid, five-photo continuation, ten-photo limit, preview and removal. Removed all ten simulated photos. Physical camera, flash and TalkBack checks remain open. Debug build and six unit tests passed.

## M01 Project foundation

- [x] M01.1 Review Android starter
- [ ] M01.2 Confirm permanent package ID and app identity
- [x] M01.3 Organise frontend folders
- [x] M01.4 Check dependencies for this preview
- [x] M01.5 Set coding conventions
- [x] M01.6 Document project and AGENTS.md
- [x] M01.7 Separate sample data
- [x] M01.8 Verify debug build

## M02 Design system

- [x] M02.1 Visual identity
- [x] M02.2 Colours
- [x] M02.3 Typography
- [x] M02.4 Spacing and sizing
- [x] M02.5 Shapes
- [x] M02.6 Elevation
- [x] M02.7 Icons
- [x] M02.8 Light and dark themes
- [x] M02.9 Accessibility presets
- [x] M02.10 Motion
- [ ] M02.11 Theme preview

## M03 Shared components

- [x] M03.1 Buttons
- [x] M03.2 Inputs and validation
- [x] M03.3 Cards
- [x] M03.4 Top bar
- [x] M03.5 Bottom navigation
- [x] M03.6 Dialogs and sheets
- [x] M03.7 Filters
- [x] M03.8 Progress indicators
- [ ] M03.9 Alerts
- [ ] M03.10 Loading, empty and error states
- [x] M03.11 Place and reward cards
- [ ] M03.12 Component gallery

## M04 Navigation and app structure

- [x] M04.1 Routes
- [x] M04.2 App layout
- [x] M04.3 Bottom navigation integration
- [ ] M04.4 Transitions
- [x] M04.5 Back behaviour
- [x] M04.6 State restoration
- [x] M04.7 Mock session

## M05 Onboarding and sign-in

- [ ] M05.1 Splash
- [x] M05.2 Welcome
- [x] M05.3 Login
- [x] M05.4 Registration
- [x] M05.5 OTP preview
- [x] M05.6 Contributor introduction
- [x] M05.7 Accessibility preferences
- [x] M05.8 Appearance
- [x] M05.9 Permission explanations

## M06 Contributor home

- [x] M06.1 Header and greeting
- [x] M06.2 Statistics
- [x] M06.3 Level and progress
- [x] M06.4 Start contribution
- [x] M06.5 Pending submissions
- [x] M06.6 Nearby opportunities
- [x] M06.7 Daily challenges
- [x] M06.8 Notifications

## M07 Map and place discovery

- [x] M07.1 Map interface
- [x] M07.2 Search
- [x] M07.3 Markers
- [x] M07.4 Filters
- [x] M07.5 Accessible place list
- [x] M07.6 Place details
- [x] M07.7 Add missing place
- [x] M07.8 Confirm location
- [x] M07.9 Start Access Quest

## M08 Access Quest and camera

- [x] M08.1 Introduction
- [x] M08.2 Camera permissions
- [x] M08.3 CameraX preview
- [x] M08.4 Controls
- [x] M08.5 Level indicator
- [x] M08.6 Capture 5–10 photos
- [x] M08.7 Switch front and rear cameras
- [x] M08.8 Place, automatic or manual location and observations
- [x] M08.9 Preview and retake
- [x] M08.10 Accessible guidance
- [ ] M08.11 Privacy and processing states

## M09 Questions and measurements

- [x] M09.1 Question layout
- [x] M09.2 Step-free entrance
- [x] M09.3 Door type
- [x] M09.4 Noise level
- [x] M09.5 Restroom accessibility
- [x] M09.6 Slope interface
- [x] M09.7 Sensor interaction
- [x] M09.8 Skip and uncertainty
- [x] M09.9 Answer review

## M10 Submission and verification

- [x] M10.1 Summary
- [x] M10.2 Edit answers
- [x] M10.3 Simulate upload
- [x] M10.4 Offline and draft states
- [x] M10.5 Pending
- [x] M10.6 Retake request
- [x] M10.7 Verified
- [x] M10.8 Rejected or inconclusive
- [x] M10.9 Thank-you receipt and contribution details

## M11 Rewards and impact

- [x] M11.1 Impact dashboard
- [x] M11.2 History
- [x] M11.3 Points wallet
- [ ] M11.4 Trust levels
- [x] M11.5 Badges
- [x] M11.6 Leaderboard
- [x] M11.7 Campus challenges
- [ ] M11.8 NSS certificate preview
- [x] M11.9 Reward redemption UI

## M12 Profile and settings

- [x] M12.1 Profile
- [x] M12.2 Edit profile
- [x] M12.3 Accessibility
- [x] M12.4 Appearance
- [x] M12.5 Notifications
- [ ] M12.6 Language
- [x] M12.7 Privacy
- [x] M12.8 Help
- [x] M12.9 Logout and account UI

## M13 Accessibility validation

- [ ] M13.1 TalkBack
- [ ] M13.2 Contrast
- [ ] M13.3 Large fonts
- [ ] M13.4 Touch targets
- [ ] M13.5 Screen reader descriptions
- [ ] M13.6 Reduced motion
- [ ] M13.7 High contrast
- [ ] M13.8 One-handed use
- [ ] M13.9 Camera accessibility
- [ ] M13.10 Test with disabled contributors

## M14 Testing and handover

- [ ] M14.1 Screen sizes
- [x] M14.2 Navigation tests
- [x] M14.3 Interaction tests
- [ ] M14.4 Performance
- [ ] M14.5 Motion refinement
- [ ] M14.6 Consistency audit
- [ ] M14.7 Cleanup
- [x] M14.8 Mock data and integration notes
- [x] M14.9 Backend team handover
- [x] M14.10 Final testing APK
