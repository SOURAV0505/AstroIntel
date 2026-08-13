MOST ADVANCED MULTI-SYSTEM JYOTISH AI APP – FULL BUILD BLUEPRINT (FREE)
Ultra-detailed professional mobile app UI design for a premium astrology application, extreme maximalism aesthetic fused with intense psychedelic trippy effects, hyper-ornate cosmic interface, shot as a high-fidelity product mockup on a sleek black smartphone, front view, 8k resolution, photorealistic screen rendering with subtle glass reflections

Full-screen home dashboard layout:
- Deep void-black background exploding into liquid neon galaxies, swirling fractal nebulae, and infinite recursive mandalas that pulse and melt
- Massive central interactive zodiac wheel constructed from liquid chrome, iridescent holographic metals, and glowing plasma, constantly morphing with kaleidoscopic fractal patterns and optical-illusion depth
- All 12 zodiac symbols rendered as living, hyper-detailed luminous entities made of liquid gold, electric amethyst, and phosphorescent green, each surrounded by orbiting micro-planets, asteroids, and particle trails that leave psychedelic afterimages
- Floating constellation maps that warp and fold like melting LSD visuals, connected by glowing neural-network style ley lines
- Orbiting planets (Saturn with rings of pure light, Jupiter with swirling storm fractals, Moon phases that drip liquid silver) that cast dynamic iridescent reflections across the entire interface

Color palette & lighting (pure maximalist psychedelia):
Electric magenta, radioactive cyan, solar-flare orange, deep ultraviolet purple, phosphorescent lime, pure white starbursts, and liquid gold accents — all oversaturated and constantly shifting with chromatic aberration, light leaks, and prismatic rainbows
Soft volumetric god-rays, bloom, lens flares, and particle systems that feel alive and breathing

Typography & UI elements (professional yet extreme):
- Bold, ultra-ornate custom display font that looks carved from liquid crystal and neon, with psychedelic glow and subtle glitch edges
- Floating holographic cards for “Daily Horoscope”, “Birth Chart”, “Compatibility”, “Transit Alerts” — each card has depth, glassmorphism edges that refract rainbows, and internal animated fractal backgrounds
- Navigation bar at bottom made of molten cosmic metal with glowing iconography that morphs slightly
- Micro-interactions suggested: buttons that ripple like water when pressed, progressive blur layers, soft shadows that bleed color

Composition & style references:
Extreme visual density — every pixel filled with intentional detail, zero empty space, layered depth of field, multiple overlapping translucent planes, recursive patterns, sacred geometry fused with digital glitch art
Inspired by modern maximalist digital art, Alejandro Jodorowsky aesthetics, Tool album visuals, and high-end fintech + mystical app hybrids
Clean professional hierarchy still readable despite the chaos: primary content centered, secondary widgets orbiting, tertiary details in the far periphery

Technical quality: hyper-realistic UI mockup, perfect perspective, crystal-clear screen content, cinematic lighting, intricate micro-details, masterpiece, best quality, ultra-sharp
Author: You (Jyotish student & web developer)
Goal: Build a free, dharmic, classical Vedic Jyotish web app that integrates Parashari, Jaimini, KP, and Nadi systems on top of a precise sidereal Ganita engine.
============================================================
1. CORE VISION
============================================================
This app is NOT an entertainment horoscope chatbot. It is a serious Jyotish “desk” that:
* Uses sidereal zodiac (Nirayana) with Lahiri ayanamsa by default; KP ayanamsa only inside KP module.
* Computes astronomically precise planetary longitudes, house cusps, divisional charts, dashas, and transits.
* Applies four systems in parallel:
    1. Parashari
    2. Jaimini
    3. KP (Krishnamurti Paddhati)
    4. Nadi (Bhrigu/Nandi style)
* Gives deterministic, multi-system, cross-verified predictions:
Parashari → natal promise & strength
Jaimini → dharma, soul purpose, Arudha (image), timing
KP → exact event timing (will it happen / when)
Nadi → deep karmic linkages & ultra-fine detail
* Follows strict dharmic ethics: free will, karma, remedies, no fear-mongering.
* Is 100% free to use; code can be open-source.
============================================================
1. HIGH-LEVEL ARCHITECTURE
============================================================
Layers:
(1) Ganita Core (Astronomy + Math)
- One precise ephemeris layer that outputs:
- Planet longitudes (Nirayana)
- House cusps (Placidus for KP, other systems if needed)
- Nakshatra and pada
- Divisional chart positions (D1–D60)
- Shadbala and Ashtakavarga values (if available)
- Powered by an open-source library like:
- VedAstro (Python) – comprehensive Vedic calculations
- vedic-calc (Python) – Swiss Ephemeris-based Vedic engine
- jyotishganit (Python) – focused Ganita library
- Sidereal zodiac, Lahiri ayanamsa; KP ayanamsa switch for KP module only.
(2) System Modules (Logic Layer)
- PARASHARI MODULE
- Shodashavarga: D1, D2, D3, D4, D7, D9, D10, D12, D16, D20, D24, D27, D30, D40, D45, D60.
- Shadbala: positional, directional, temporal, motional, etc., plus Ishta/Kashta.
- Ashtakavarga: Savashtakavarga and individual charts per planet.
- Yogas: 400+ classical yogas with bhanga (cancellation) rules.
- Dashas: Vimshottari primary; Yogini, Ashtottari, conditional dashas.
- Gochara (Transits): from Lagna and Moon, plus Ashtakavarga transit view.
- JAIMINI MODULE
- Chara karakas (Atmakaraka etc.) determined by longitude ranking.
- Arudha Lagna and all padas (AL, UL, etc.).
- Upapada (UL), Mrityu Pada, and other special padas.
- Rashi drishti (sign-based aspects).
- Argala (primary, secondary, and obstructing).
- Karakamsha Lagna and graha placements there.
- Chara dasha timeline per rashi.
- KP MODULE (KRISHNAMURTI PADDHATI)
- House cusps using Placidus + KP ayanamsa.
- For planets and cusps: sign lord, nakshatra lord, sub-lord (249 subs).
- Significators of houses (by position, lordship, aspects).
- Ruling Planets (RP) logic for horary and rectification.
- KP Golden Rule: planet shows promise, star lord gives direction, sub-lord decides event’s manifestation.
- NADI MODULE (BHRIGU/NANDI STYLE)
- Depositor chains: planet → sign lord → nakshatra lord → deeper links.
- Planetary interlinks (mutual aspects, conjunctions, shared depositors).
- Nadi-style combinations for career, marriage, travel, children, etc.
- Pushkara Navamsa detection.
- Optional Nadiamsha (D-150) or refined micro-logic.
(3) Decision Engine (Prediction Layer)
- For each user question or life event (marriage, job, foreign travel, health, wealth peak, children):
- Collect signals from all four modules.
- Score support/denial and timing windows for each system.
- Apply mandatory cross-verification: only declare strong predictions when ≥ 3 systems converge on:
– Promise (event likely in this life)
– Approximate timing (year/month window)
- If systems conflict, mark prediction as conditional, explain the tension, and show the most dharmic way forward.
(4) Frontend UI (Web Interface)
- Web app with:
- Chart views (North/South/East Indian styles).
- Tabs for: Charts, Dashas, KP, Jaimini, Nadi, Transits, Remedies, Learning.
- Multilingual text (English + major Indian languages).
- Clean, ad-free, serious look.
============================================================
1. TECH STACK (FREE-FRIENDLY)
============================================================
Backend:
* Language: Python
* Framework: FastAPI (lightweight, fast) or Django REST Framework (more features).
* Ganita libraries:
    * VedAstro / vedic-calc / jyotishganit + KP package (pyswisseph-based).
* Database (optional at first):
    * SQLite or PostgreSQL for user accounts, saved charts, notes.
* Hosting:
    * Free/low-cost platforms like Render, Railway, Fly.io, or a cheap VPS.
Frontend:
* Next.js (React) or Vue.js for SPA/SSR.
* Hosted on Vercel (excellent free tier) or Netlify.
* UI libraries: Tailwind CSS / Chakra UI / Vuetify (for quick, clean design).
Other:
* GitHub for open-source code.
* i18n framework (i18next / next-intl / vue-i18n) for multi-language support.
============================================================
1. DATA FLOW PER READING
============================================================
2. User opens app → chooses “Serious Reading” or “Learning Mode”.
3. Birth Data Form:
    * Inputs: date, exact time (HH:MM:SS), place (city, country), time zone.
    * Checkbox: “My birth time is precise (within 5 minutes)” / “Approximate (±30 min or more)”
    * If approximate: route to a limited or rectification mode; do NOT promise minute-level timing.
4. System Disclosure:
    * Show a banner:
“Systems applied in this reading: Parashari (BPHS etc.), Jaimini, KP (Krishnamurti Paddhati), Nadi. Zodiac: Sidereal (Lahiri).”
5. Topic Selection:
    * User chooses areas: Career, Marriage/Relationships, Health, Finance, Children, Foreign Travel, Spiritual Path, etc.
6. Backend Processing:
    * Step A: Ganita core calculates:
        * Planet positions, cusps, divisional charts, nakshatra, Shadbala/Ashtakavarga.
    * Step B: System modules compute their structures (yogas, Arudhas, KP tables, Nadi interlinks).
    * Step C: Decision engine merges results for each topic.
7. Response Structuring:
    * For each topic, structure as:
(a) PROMISE – What the chart allows (strengths, yogas, supportive factors).
(b) OBSTACLES – Doshas, weak areas, challenging dashas/transits.
(c) TIMING – Windows where 3+ systems agree; mark strong vs tentative.
(d) REMEDIES – Classical upayas only (mantra, dana, vrata, puja, lifestyle).
8. UI Display:
    * Show charts + textual interpretation.
    * Provide buttons to see raw data: “View Parashari Details”, “View Jaimini Details”, “View KP Table”, “View Nadi Links”.
============================================================
1. SYSTEM MODULE DETAILS (CODING VIEW)
============================================================
A. PARASHARI MODULE – IMPLEMENTATION NOTES
Input:
* Planet longitudes, sign, house.
* Divisional chart positions.
* Shadbala, Ashtakavarga values.
* Vimshottari dasha sequence.
Logic:
* Yogas:
    * Write pure rule-based functions: if grahas and houses satisfy conditions, flag yoga.
    * Example: Gaja-Kesari Yoga (Jupiter in kendra from Moon, not debilitated, etc.).
* Dashas:
    * Use library functions to compute Vimshottari periods.
    * Add interpretation templates: what each dasha lord does given its house, strength, yogas.
* Varga confirmation:
    * Check D9 (Navamsa), D10 (Dashamsa), D7 (Saptamsa) etc. for repeating patterns; strengthen or weaken predictions accordingly.
* Gochara:
    * For current date, compute transits; overlay with natal positions and Ashtakavarga scores.
Output:
* Structured JSON:
    * { "parashari": { "yogas": [...], "shadbala": {...}, "ashtakavarga": {...}, "vimshottari": [...], "transits": [...] } }
B. JAIMINI MODULE – IMPLEMENTATION NOTES
Input:
* Planet longitudes and sign positions.
* House mapping.
Logic:
* Chara Karakas:
    * Sort planets by longitude; assign AK, AmK, BK, PK, GK, MK, DK.
* Arudha & Padas:
    * For each house, compute Arudha based on lord and counting rules.
    * Identify AL, UL, etc.
* Rashi Drishti:
    * Implement Jaimini sign-aspect rules (movable aspects fixed signs, etc.).
* Argala:
    * Primary and secondary argala houses for each rashi; note obstructing argala.
* Chara Dasha:
    * Implement dasha sequence based on rashi, gender, and rules.
Output:
* JSON:
    * { "jaimini": { "chara_karakas": {...}, "arudhas": {...}, "upapada": {...}, "chara_dasha": [...], "argala": [...], "rashi_drishti": [...] } }
C. KP MODULE – IMPLEMENTATION NOTES
Input:
* Placidus cusps, planet longitudes.
* KP ayanamsa.
Logic:
* For each cusp and planet:
    * Determine sign lord, nakshatra lord, sub-lord.
* Significators:
    * Compute primary and secondary significators for each house.
* Ruling Planets:
    * Based on day lord, sunrise chart, etc., for horary or rectification.
* Event decisions:
    * For a given event (marriage, travel, etc.), check if sub-lord of relevant cusp (7th for marriage, 9th/12th for foreign travel, etc.) supports the event.
    * Use KP Golden Rule: sub-lord is final authority.
Output:
* JSON:
    * { "kp": { "cusps": {...}, "planet_table": [...], "significators": {...}, "ruling_planets": [...], "event_support": {...} } }
D. NADI MODULE – IMPLEMENTATION NOTES
Input:
* Planet positions, lords, aspects.
* Navamsa positions (for Pushkara, etc.).
Logic:
* Depositor chains:
    * For each planet, do: planet → sign lord → that lord’s sign lord, etc.
* Interlinks:
    * Identify strong mutual links and clusters.
* Nadi combinations:
    * Encode classical Nadi patterns such as “Guru linked to 10th and 2nd gives teaching career”, etc.
* Pushkara Navamsa:
    * Mark planets occupying Pushkara Navamsa.
Output:
* JSON:
    * { "nadi": { "chains": [...], "interlinks": [...], "patterns": [...], "pushkara": [...] } }
============================================================
1. DECISION ENGINE (CROSS-VERIFICATION)
============================================================
Goal: For each topic, combine module outputs into clear predictions.
Process:
1. Define event schema:
    * Example fields:
        * event_type: "marriage", "job_change", "foreign_travel", "child_birth", "health_crisis", etc.
        * timeframe_unit: "year" / "month" / "week".
2. For each event_type, write rule sets:
    * Parashari rules: which houses, yogas, dashas must be active or strong.
    * Jaimini rules: which Arudhas/padas and Chara dashas indicate event.
    * KP rules: which cusps and sub-lords must support event.
    * Nadi rules: which interlinks and patterns must exist.
3. Scoring:
    * For each system, compute a support score from 0–1.
    * Example: parashari_support=0.8, jaimini_support=0.7, kp_support=0.9, nadi_support=0.6.
4. Convergence:
    * If ≥ 3 systems have support ≥ threshold (say 0.7), then mark event as “strongly indicated”.
    * Determine timing window by intersecting dasha windows (Parashari, Jaimini) with KP sub-periods.
5. Output structure:
    * For each event:
        * status: "strong", "conditional", "unlikely".
        * systems_agree: ["parashari", "jaimini", "kp"]
        * main_window: { "start": "YYYY-MM", "end": "YYYY-MM" }
        * backup_window: optional.
        * notes: textual explanation summarizing why.
============================================================
1. ETHICAL & INTERACTION PROTOCOL
============================================================
A. Before Every Serious Reading
* Confirm birth data precision.
* Explain systems used and ayanamsa.
* Ask the user to choose serious topics only.
B. Output Structure (Per Topic)
1. PROMISE
    * Explain the positive potentials: strengths, yogas, supportive dashas, good transits.
2. OBSTACLES
    * Honestly describe challenges: doshas, difficult grahas, tough dashas.
    * No exaggeration or fear-mongering.
3. TIMING
    * Give time windows when 3+ systems converge.
    * Distinguish strong vs tentative windows.
4. REMEDIES
    * Only shastra-approved upayas: mantra, dana, vrata, puja, seva, lifestyle corrections.
    * Encourage medical/legal help for serious issues (health, court cases).
C. Free Will & Dharma Emphasis
* Always print a short dharma note at the end:
"Jyotish shows tendencies. Right action, faith, and effort can greatly improve outcomes."
D. Language & Tone Rules
* Avoid words implying absolute doom or guarantee.
* Use respectful, humble tone, like a traditional Jyotishi.
============================================================
1. UI/UX DESIGN
============================================================
Essential pages:
1. Home
    * Short description of app’s purpose.
    * Buttons: "Serious Reading", "Learning Jyotish".
2. Birth Data & Settings
    * Form for birth details.
    * Options:
        * Chart style: North / South / East Indian.
        * Language selection.
        * Time precision checkbox.
3. Topic Selection
    * Cards/buttons for major life areas.
4. Results – Topic View
    * Sections: Promise, Obstacles, Timing, Remedies.
    * Side panel: multi-system explanation.
    * Buttons to view raw: Parashari, Jaimini, KP, Nadi details.
5. Charts & Tables
    * Rashi + varga charts.
    * Shadbala/Ashtakavarga tables.
    * KP tables (planet, cusp, sub-lord, significators).
    * Nadi interlink graph.
6. Learning Mode
    * Simple articles explaining each concept.
    * Sample chart walkthrough with four systems.
============================================================
1. MULTILINGUAL SUPPORT
============================================================
Plan:
* Base language: English.
* Target languages: Hindi first, then other Indian languages (Telugu, Tamil, Marathi, Bengali, etc.).
Implementation:
* Use an i18n library.
* Store static texts in JSON resource files per language.
* Generate dynamic Jyotish interpretations via templates that can be translated.
* Offer an option for dual-language display (English + chosen language).
============================================================
1. DEVELOPMENT ROADMAP (PHASES)
============================================================
Phase 1 – MVP (8–10 weeks)
* Backend:
    * Setup FastAPI.
    * Integrate a Ganita library (VedAstro / vedic-calc / jyotishganit).
    * Implement basic Parashari module: D1, D9, Vimshottari, a core set of yogas.
    * Implement basic KP module: cusps, planetary table (lord, star, sub), simple event support.
* Frontend:
    * Build Next.js/Vue UI with birth form and chart display.
    * Simple results page for 1–2 topics (e.g., Career, Marriage).
* Ethics:
    * Hard-code 4-section output (Promise, Obstacles, Timing, Remedies).
Phase 2 – Jaimini & Nadi (8–12 weeks)
* Add Jaimini module (karakas, Arudhas, Chara dasha).
* Add Nadi chains and interlinks; a few tested Nadi patterns.
* Expand topics (Foreign Travel, Children, Health).
* Improve chart visualizations and tables.
Phase 3 – Refinement & Teaching Mode
* Sophisticated cross-verification logic.
* Birth-time rectification tools using KP + Nadi.
* Multilingual teaching content.
* Better hosting & scaling.
============================================================
1. HOW TO USE THIS BLUEPRINT
============================================================
* Treat this file as your master specification.
* Break it into GitHub issues or Trello tasks.
* Implement one layer at a time: Ganita → Parashari → KP → Jaimini → Nadi → Decision Engine → UI.
* Keep everything free and ad-less.
* Always test predictions against known charts and events.
END OF BLUEPRINT
This is exactly the content of jyotish-ai-blueprint.txt that I created and shared.

============================================================
LEFT WORK (STATUS AS OF PHASE 1–2 ANDROID PUSH)
============================================================
Platform choice: Android app first (Kotlin + Jetpack Compose).
Web (Next.js) and FastAPI backend were deferred.

--------------------------------------------------
A. ALREADY DONE
--------------------------------------------------
* Android project: Compose UI, navigation, birth form, results tabs
* Maximalist cosmic UI pass (starfield, nebula, neon glass cards, zodiac mandala)
* Offline Ganita core powered by Swiss Ephemeris Java (Moshier) + Meeus fallback
* Sidereal Lahiri / KP ayanamsa via SE official sidereal modes
* Lagna (SE Placidus ASC), equal houses (Parashari), true Placidus cusps (KP)
* Golden-chart unit tests (J2000, India 1947, Delhi 1990 sample)
* Shodashavarga scaffold: D1, D2, D3, D4, D7, D9, D10, D12, D16, D20, D24, D27, D30, D40, D45, D60
* Parashari: Vimshottari maha/antar, expanded yogas + bhanga notes
* Ashtakavarga (BAV + SAV), Shadbala snapshot, Gochara from Lagna/Moon with SAV
* KP: sign/star/sub lords; significator tables; Golden Rule event support; topic house maps; ruling-planet helper
* Jaimini: 7 Chara karakas, Arudhas A1–A12, Upapada, Karakamsha, rashi drishti, argala, Chara dasha
* Nadi: depositor chains, interlinks, Pushkara, multi-topic patterns
* Decision engine: ALL life topics (Career, Marriage, Health, Finance, Children, Foreign, Spiritual)
  with Promise / Obstacles / Timing / Remedies and ≥3-system convergence scoring
* City/place offline search → auto lat, lon, timezone offset
* North / South / East Indian chart drawings + planet/house tables
* Results tabs: Reading, Chart, Vargas, Dasha, KP, Jaimini, Nadi, Yogas, Transits
* Ethics: systems banner, birth-time precision flag, dharma note
* Learning screen + short glossary
* Unit tests: chart, vargas, KP, Jaimini, Nadi, Ashtakavarga, places, full multi-topic pipeline

--------------------------------------------------
B. HIGH PRIORITY — REMAINING
--------------------------------------------------
1) GANITA ACCURACY (mostly done — refine further)
   * [DONE] Swiss Ephemeris Java port (Moshier) for planets, ASC, Placidus, ayanamsa
   * [DONE] Golden-chart tests (J2000, India 1947, Delhi 1990) at arcminute gates
   * Optional: bundle sepl/semo .se1 files + configureEphePath for SWIEPH mode
   * Optional: cross-check anchors against published printed charts (Jagannatha Hora etc.)
   * Review AGPL/commercial SE license before Play Store release

2) PRODUCT USABILITY
   * [DONE] Persist recent charts (Room) + favorites + library screen
   * [DONE] Auto-save on generate; reopen recompute with current engine
   * [DONE] Share reading (system share sheet)
   * [DONE] Loading / error / empty states; bottom nav; Settings
   * [DONE] Hilt DI, use cases, typed AppError, opt-in analytics, guest-first auth
   * [DONE] Product audit pass: CTA-first home, approx-time default, precision gate,
           honest status labels, share PII redaction, cloud-backup exclusion of birth DB,
           delete-all charts, medical/privacy/monetization framing (see PRODUCT_AUDIT.md)
   * [DONE] IANA/DST timezone (TimezoneResolver + zone id on places/birth/Room v2)
   * [DONE] Material date/time pickers on birth form
   * [DONE] Timing windows: Vimshottari ∩ Jaimini Chara intersections
   * [DONE] In-app full privacy policy text (host public URL still needed for Play)
   * Custom app icon / splash polish; Play release signing — still open
   * Swiss Ephemeris commercial license or AGPL source release — Play blocker
   * SQLCipher / encryption-at-rest — still open
   * Calm / quiet-luxury UI mode — still open

3) PARASHARI / KP POLISH
   * Full virupa Shadbala (temporal/motional with true speeds)
   * Larger yoga corpus toward 400+ with full bhanga
   * Richer dasha interpretation templates
   * KP aspect-based significators (beyond occ/lord/star levels)

--------------------------------------------------
C. PHASE 2 REMAINDER / PHASE 3
--------------------------------------------------
1) JAIMINI / NADI DEPTH
   * Mrityu Pada and more special padas
   * Dual-sign Chara dasha direction nuances; antardasha layers
   * Nadiamsha (D-150) / micro-logic
   * Interactive Nadi interlink graph (beyond list UI)

2) DECISION ENGINE
   * Real timing window intersection (Vimshottari × Chara × KP subs) as date ranges
   * Richer conflict explanation when systems disagree

3) BIRTH-TIME RECTIFICATION
   * Tools using KP + Nadi (+ event history)
   * Guardrails when time is approximate (no minute-level claims)

4) MULTILINGUAL
   * Hindi first; then Telugu, Tamil, Marathi, Bengali, etc.
   * i18n resource files + dual-language option
   * Translatable interpretation templates

5) LEARNING MODE
   * Longer articles + sample chart walkthrough with four systems

6) OPTIONAL BACKEND / WEB
   * FastAPI, Next.js/Vue, accounts/saved charts — keep free and ad-free

--------------------------------------------------
D. EXPLICITLY NOT BUILT YET (BY CHOICE / LATER)
--------------------------------------------------
* SWIEPH .se1 file-backed ephemeris (Moshier is in; SE files optional)
* Production commercial SE license decision for closed-source store builds
* Full classical yoga corpus (400+)
* AI chatbot / entertainment horoscope layer (intentionally out of scope)
* Photoreal 3D liquid-chrome / video-loop UI (Compose maximalism is partial)
* User accounts / cloud database
* Play Store listing, CI/CD release pipeline
* Open-source GitHub polish (issues, CONTRIBUTING, license file)

--------------------------------------------------
E. RECOMMENDED NEXT ORDER
--------------------------------------------------
1. Persist recent charts + share reading
2. DST timezone handling
3. Bundle SE .se1 (SWIEPH) if sub-arcsecond needed
4. Timing-window intersection refinements
5. Rectification tools
6. Hindi + other languages
7. Learning content expansion
8. Optional web/backend if needed

--------------------------------------------------
F. DEFINITION OF DONE (PER LAYER)
--------------------------------------------------
* Ganita: positions match a trusted reference within arcminutes for major planets
* Parashari: D1/D9/D10+, Vimshottari, yogas with bhanga notes, readable charts  [mostly done]
* KP: cusps + star/sub + significators + event support notes  [structure done; SE cusps later]
* Jaimini: karakas, Arudhas, Chara dasha in data + UI  [done baseline]
* Nadi: chains + pattern set for main topics  [done baseline]
* Decision: ≥3-system convergence with ethical 4-section output  [done]
* Product: offline-first Android app, free, ad-free, dharmic tone preserved  [done core]

END OF LEFT WORK

============================================================
BACKEND REQUIREMENTS (SENIOR ARCHITECT — OPTIONAL CLOUD)
============================================================
App name: AstroIntel
Client: Android (Kotlin/Compose) offline-first multi-system Vedic Jyotish desk
Features in scope for backend (when/if cloud is needed):
  * Guest-first multi-device chart sync
  * Optional user accounts (not required for readings)
  * Saved charts + notes backup/restore
  * Optional geocoding / place enrichment fallback
  * Learning content delivery (CMS-lite)
  * Privacy-safe product analytics aggregation
  * Share-link resolve (optional deep links)
  * Admin: content, abuse, deletion requests

Non-goals for backend (do NOT build):
  * Entertainment AI horoscope chatbot as core product
  * Ads / fear-based notification engines
  * Server-side as sole source of truth for natal math (client must remain capable offline)
  * Selling personal birth data

--------------------------------------------------
0. ARCHITECTURAL PRINCIPLES
--------------------------------------------------
1) Offline-first: core Ganita + Parashari/KP/Jaimini/Nadi + decision engine run on device.
2) Backend is optional enhancement: sync, content, optional geocode, analytics — never gate readings.
3) Privacy by design: minimize birth PII at rest; encrypt in transit; user-owned deletion.
4) Compute locality: prefer storing birth inputs + topic selection; recompute charts client-side
   (or optional server recompute for web clients only with same algorithms).
5) Free & ad-free: no ad network SDKs; monetization (if any) is dana/optional pro, not paywall core.
6) Dharmic ethics API: any generated narrative endpoints must enforce Promise/Obstacles/Timing/Remedies
   structure and ban absolute doom language (server-side validation if LLM ever used).
7) Idempotent sync: clients may be flaky; use UUIDs and version vectors / updated_at.
8) Multi-tenant isolation: users can only access their own charts/notes.

--------------------------------------------------
1. RECOMMENDED STACK (FREE-FRIENDLY)
--------------------------------------------------
* API: Python FastAPI (or Kotlin Ktor if monorepo preference)
* Auth: optional OAuth2/OIDC (Google) + email magic link; JWT access + refresh
* DB: PostgreSQL (prod) / SQLite for local dev
* Cache: Redis (rate limit, session blacklist) — optional at low scale
* Object storage: S3-compatible (export PDFs, if any) — optional
* Hosting: Render / Railway / Fly.io / cheap VPS
* Observability: OpenTelemetry + structured logs (no birth PII in logs)
* IaC: Docker Compose for dev; single region OK for MVP backend

--------------------------------------------------
2. SERVICE BOUNDARIES
--------------------------------------------------
A) API Gateway / BFF
   - REST (JSON) primary; optional GraphQL later — not required
   - Version prefix: /v1/
B) Identity service (module)
   - Register/login/logout/delete-account
   - Device registration for sync
C) Chart sync service
   - CRUD charts metadata + birth payload
   - Conflict resolution
D) Content service
   - Learning articles, glossary, app messages
E) Places service (optional)
   - Proxy to geocoder with caching; never required if on-device DB hits
F) Analytics ingest (optional)
   - Accept only pre-approved event names + non-PII params
G) Admin (internal)
   - Content CMS, DSAR delete, ban token

Do NOT split microservices early: modular monolith FastAPI is preferred until scale requires it.

--------------------------------------------------
3. DATA MODEL (LOGICAL)
--------------------------------------------------
users
  id (uuid), email (nullable), auth_provider, created_at, deleted_at
  locale_pref, analytics_opt_in

devices
  id, user_id (nullable for anonymous-sync tokens), platform, app_version,
  push_token (nullable — unused if no push), last_seen

charts
  id (uuid, client-generated), user_id,
  title, place_name,
  birth_year, birth_month, birth_day, birth_hour, birth_minute, birth_second,
  latitude, longitude, timezone_offset_hours, timezone_iana (future),
  precision (PRECISE|APPROXIMATE), chart_style (NORTH|SOUTH|EAST),
  topics (text[] or csv), is_favorite,
  status_summary (short, optional),
  notes (user text, optional),
  created_at, updated_at, deleted_at (soft delete),
  client_rev (int), server_rev (int)

chart_exports (optional)
  id, chart_id, format (txt|pdf), storage_key, created_at, expires_at

learning_articles
  id, slug, locale, title, body_md, sort_order, published

glossary_terms
  id, locale, term, definition

analytics_events (optional, high volume → separate store)
  id, received_at, device_id_hash, event_name, params_json (allowlist only)
  NO birth fields, names, coordinates, or free-text chart content

deletion_requests
  id, user_id, status, requested_at, completed_at

Indexes: charts(user_id, updated_at desc); charts(id); users(email unique where not deleted)

--------------------------------------------------
4. API REQUIREMENTS (REST /v1)
--------------------------------------------------
Health
  GET  /health                 → { status, version, time }

Auth (optional for guest-only clients)
  POST /auth/oauth/google      → tokens
  POST /auth/magic-link        → { sent: true }
  POST /auth/refresh           → tokens
  POST /auth/logout            → revoke refresh
  DELETE /auth/account         → schedule wipe (GDPR/DPDP)

Me
  GET  /me
  PATCH /me                    → locale, analytics_opt_in

Charts sync
  GET  /charts?since={iso}&limit=
       → list summaries (no full recompute payload required)
  GET  /charts/{id}
       → full birth + topics + notes (client recomputes)
  PUT  /charts/{id}
       → upsert (idempotent); body includes client_rev; server returns server_rev
  DELETE /charts/{id}
       → soft delete
  POST /charts/batch-sync
       → { upserts: [...], deletes: [...] } → { accepted, conflicts[] }

Conflict policy:
  * If client_rev < server knows: return 409 with server copy; client merges (LWW on updated_at
    OR field-level: notes vs birth — birth wins if client newer; show UI conflict rare path)
  * Prefer Last-Write-Wins on updated_at for MVP with client clock skew max 5 minutes;
    server sets updated_at.

Places (optional fallback)
  GET  /places?q=delhi&limit=10
       → [{ name, country, lat, lon, tz_offset, tz_iana }]
  Cache responses ≥24h; rate-limit by IP/device.

Learning
  GET  /learning/articles?locale=en
  GET  /learning/articles/{slug}
  GET  /learning/glossary?locale=en

Share links (optional)
  POST /share/readings
       → stores ephemeral export text or birth+topics snapshot; returns token (TTL 7–30 days)
  GET  /share/readings/{token}
       → public read-only payload WITHOUT requiring auth
  Warning: share tokens must not be guessable (128-bit); no index listing.

Analytics (optional)
  POST /analytics/events
       → batch [{ name, params, ts }]; reject unknown event names (400)
  Allowlist examples: app_open, reading_started, reading_completed, tab_viewed,
    chart_saved, chart_deleted, share_tapped, learning_opened, error_shown
  Forbidden params: date_of_birth, place, lat, lon, name, chart_json, notes

Admin (authz role=admin only)
  CRUD learning content
  POST /admin/users/{id}/erase

--------------------------------------------------
5. AUTHN / AUTHZ
--------------------------------------------------
* Guest mode: app works with zero backend calls.
* Optional account: Bearer JWT (access 15–60m) + refresh (rotating, 30–90d).
* Anonymous sync alternative (if no email): device-bound keypair or opaque sync token
  stored in encrypted client storage; upgrade path to full account later.
* AuthZ: every chart row filtered by user_id == sub.
* Rate limits: auth 10/min/IP; chart write 60/min/user; places 30/min/device; analytics 120/min/device.
* CORS: only official web origins if web client exists.

--------------------------------------------------
6. COMPUTE POLICY (CRITICAL)
--------------------------------------------------
On-device (required):
  * Swiss Ephemeris / Moshier, Lahiri & KP ayanamsa, all system modules, decision engine

On-server (optional, only if web client or heavy export):
  * Same algorithms ported or shared library — versioned engine_id (e.g. ganita-2026.07)
  * POST /compute/reading { birth, topics } → ChartBundle JSON
  * Must stamp response with engine_id + ayanamsa_mode
  * Must NOT be required for Android path

Never:
  * Store full ChartBundle as sole truth without birth inputs (engine upgrades break history)
  * Prefer store birth + topics; recompute on read

--------------------------------------------------
7. PRIVACY, COMPLIANCE, ETHICS
--------------------------------------------------
* Birth data = sensitive personal data: encrypt in transit (TLS 1.2+); encrypt at rest (DB volume
  or field-level for lat/lon/DOB if hosted multi-tenant shared DB).
* Retention: user can delete account → hard-delete charts within 30 days (soft delete ≤30d then purge).
* Logs: request_id, user_id hash, route, status, latency — NEVER log birth payload bodies.
* Backups: encrypted; access-controlled; retention policy documented.
* Jurisdictions: design for India DPDP + GDPR export/delete.
* Ethics middleware (if any generative text on server):
  - Force 4-section schema
  - Block absolute doom / guarantee language
  - Append dharma note
* SE license: if server uses Swiss Ephemeris, AGPL/commercial obligations apply to distribution.

--------------------------------------------------
8. NON-FUNCTIONAL REQUIREMENTS
--------------------------------------------------
Availability: 99.5% monthly for optional cloud (client degrades offline)
Latency: p95 < 300ms for chart GET; p95 < 800ms for batch-sync 50 items
Scale (MVP): 10k MAU, 100k charts — single Postgres OK
Payload: chart resource < 8KB typical; batch-sync ≤ 100 items/request
Idempotency: PUT /charts/{id} safe to retry
Migrations: Alembic/Flyway-style versioned SQL
Backups: daily automated + point-in-time if provider supports
Secrets: env/vault; never commit
CI: lint, unit tests, OpenAPI validate, container scan

--------------------------------------------------
9. OPENAPI / CONTRACTS
--------------------------------------------------
* Publish OpenAPI 3.1 for /v1
* Generate Kotlin client optional (Retrofit) for Android data/remote layer
* Contract tests: schema snapshots in CI
* Error envelope:
  { "error": { "code": "not_found|conflict|validation|rate_limited|unauthorized|internal",
               "message": "...", "details": {} } }

--------------------------------------------------
10. CLIENT INTEGRATION (ANDROID)
--------------------------------------------------
Existing production client already has:
  * Room local charts, DataStore settings, guest-first, Analytics interface

Backend wiring (when enabled):
  data/remote/AstroApi + TokenStore (encrypted)
  ChartRepository: local primary → push/pull sync when authenticated or sync-token present
  SyncWorker (WorkManager) on connectivity
  Settings: “Sign in to sync” — never required for Generate reading
  Feature flag: BACKEND_SYNC_ENABLED default false

--------------------------------------------------
11. SECURITY REQUIREMENTS
--------------------------------------------------
* HTTPS only; HSTS on public domains
* Input validation on all birth numeric ranges (lat −90..90, etc.)
* SQL parameterized only
* Dependency scanning (Snyk/GitHub)
* Pen-test before public auth launch
* Share tokens: high entropy; TTL; no robots index
* Admin: MFA, separate role, IP allowlist preferred

--------------------------------------------------
12. OBSERVABILITY
--------------------------------------------------
Metrics: request rate, error rate, sync conflict rate, auth success rate
Traces: optional OTel on sync endpoints
Alerts: 5xx spike, DB disk, cert expiry
Dashboards: exclude any ability to browse raw birth tables casually (admin audit log)

--------------------------------------------------
13. DELIVERY PHASES (BACKEND)
--------------------------------------------------
Phase B0 — Not required (current Android offline OK)

Phase B1 — Sync MVP
  * Auth (Google + magic link)
  * Charts upsert/list/delete
  * Batch sync + conflict LWW
  * Postgres + Docker + OpenAPI

Phase B2 — Content + places
  * Learning articles API
  * Places proxy + cache
  * Account delete / DSAR

Phase B3 — Polish
  * Share links
  * Analytics ingest allowlist
  * Admin CMS
  * Optional server compute for web

Phase B4 — Web
  * Next.js client consuming same API
  * Still free/ad-free

--------------------------------------------------
14. ACCEPTANCE CRITERIA (BACKEND MVP B1)
--------------------------------------------------
[ ] Android guest can use full desk with backend down
[ ] Signed-in user can upsert 50 charts and restore on second device
[ ] Delete account removes all charts from primary DB within SLA
[ ] No birth fields appear in application logs under test suite
[ ] OpenAPI published; 401/403/409 paths tested
[ ] Rate limits verified
[ ] TLS enforced in prod

--------------------------------------------------
15. COST / OPS GUARDRAILS
--------------------------------------------------
* Start single region, single instance + managed Postgres
* No Kafka/K8s until need proven
* Cache places aggressively to control geocoder spend
* Analytics sampling if volume grows

--------------------------------------------------
16. EXPLICIT OUT OF SCOPE (BACKEND)
--------------------------------------------------
* Real-time collaborative chart editing
* Push notification horoscope spam
* Marketplace of astrologers (unless separate product later)
* Storing full Swiss .se1 distribution illegally / without license compliance
* Training ML models on user birth charts without explicit consent and ethics review

END OF BACKEND REQUIREMENTS

============================================================
AGPL OPEN-SOURCE PATH (DO LATER) — STEP-BY-STEP
============================================================
Purpose: Use Swiss Ephemeris legally WITHOUT a commercial Astrodienst license
by distributing AstroIntel as open source under GNU AGPL v3.

What Swiss Ephemeris is used for in this app:
  * Planet longitudes, ASC / house cusps (incl. Placidus for KP)
  * Ayanamsa modes (Lahiri / KP)
  * Core Ganita math under Parashari / KP / Jaimini / Nadi

Two legal paths (pick ONE):
  A) AGPL open-source distribution  → free SE path (this section)
  B) Commercial SE license from Astrodienst → can stay closed-source
     See: https://www.astro.com/swisseph/

App price for end users: still FREE (AGPL is not a user paywall).

--------------------------------------------------
PHASE 0 — DECIDE
--------------------------------------------------
1. Choose AGPL (not commercial SE) for free SE use.
2. Prefer a PUBLIC GitHub repo (recommended).
3. Write down:
   * Copyright holder (your name or org)
   * Contact email (for source questions)
   * Repo URL plan: https://github.com/YOUR_USER/AstroIntel

--------------------------------------------------
PHASE 1 — CLEAN BEFORE PUBLISH
--------------------------------------------------
4. Never commit secrets:
   * local.properties
   * keystore.properties, *.jks, *.keystore
   * API keys / passwords
5. Confirm .gitignore covers:
   local.properties, keystore.properties, *.jks, *.keystore, .idea/, build/
6. Keep existing LEGAL.md and NOTICE; you will update them.

--------------------------------------------------
PHASE 2 — LICENSE FILES
--------------------------------------------------
7. Add full AGPL-3.0 text as project-root file: LICENSE
   Download: https://www.gnu.org/licenses/agpl-3.0.txt
8. Add copyright blurb to README.md (example):
   Copyright (c) 2026 YOUR NAME
   Free software under GNU AGPL v3 — see LICENSE.
9. Update NOTICE:
   * Your copyright line
   * Swiss Ephemeris © Astrodienst + Thomas Mack Java port
   * SQLCipher, AndroidX, etc.
10. Update LEGAL.md:
    Chosen path: AGPL open-source.
    Source: https://github.com/YOUR_USER/AstroIntel
    Commercial SE license: NOT used.

--------------------------------------------------
PHASE 3 — GITHUB
--------------------------------------------------
11. Create GitHub account if needed: https://github.com
12. Create PUBLIC repository AstroIntel (empty if local already has README).
13. From project folder (PowerShell example):

    cd "C:\Users\ss592\OneDrive\Desktop\AstroIntel"
    git init
    git add .
    git status
    # Verify: no keystore / secrets
    git commit -m "Initial public release under AGPL-3.0"
    git branch -M main
    git remote add origin https://github.com/YOUR_USER/AstroIntel.git
    git push -u origin main

14. On GitHub: set Topics (jyotish, android, agpl); confirm LICENSE detected as AGPL-3.0.
15. Tag release matching app version:

    git tag -a v0.4.0 -m "AstroIntel 0.4.0 AGPL"
    git push origin v0.4.0

    Then GitHub → Releases → Create release from tag.

--------------------------------------------------
PHASE 4 — POINT THE APP / DOCS AT SOURCE
--------------------------------------------------
16. Settings / About (user-visible):
    Source code (AGPL-3.0): https://github.com/YOUR_USER/AstroIntel
    Swiss Ephemeris used under AGPL path — see NOTICE
17. README “License” section:
    GNU AGPL v3 — see LICENSE.
    Swiss Ephemeris (Astrodienst / Thomas Mack) — AGPL path — see NOTICE + LEGAL.md

--------------------------------------------------
PHASE 5 — PRIVACY (SEPARATE FROM AGPL)
--------------------------------------------------
18. Host privacy HTML (already in repo):
    app/src/main/assets/privacy_policy.html
    e.g. GitHub Pages → https://YOUR_USER.github.io/AstroIntel/privacy.html
19. Use that HTTPS URL in:
    * Google Play → App content → Privacy policy
    * Optional: Settings external link

--------------------------------------------------
PHASE 6 — GOOGLE PLAY (WHEN READY)
--------------------------------------------------
20. Play Console developer account (~$25 one-time — not an app price).
21. Data safety: birth data on-device, encrypted DB, no sale of data, analytics opt-in.
22. Store listing: FREE app; privacy URL; link public source in description.
    Example: Free offline Vedic desk. Source AGPL-3.0: github.com/YOUR_USER/AstroIntel
23. Sign release AAB with your keystore (keystore.properties — NEVER commit):
    .\gradlew.bat bundleRelease
24. Ship only versions that match public git tag/commit.

--------------------------------------------------
PHASE 7 — ONGOING AGPL DUTIES
--------------------------------------------------
* Every Play/APK release → matching public source (tag/commit).
* If someone requests source → point to that tag.
* Forks under AGPL are allowed.
* Do not bolt on closed proprietary modules into the same AGPL+SE work without legal advice.

--------------------------------------------------
WHAT YOU DO NOT NEED
--------------------------------------------------
* Pay Astrodienst (on pure AGPL path)
* Publish keystore passwords
* Publish user birth charts (stay on device)

--------------------------------------------------
ONE-PAGE CHECKLIST
--------------------------------------------------
[ ] Decide AGPL
[ ] Add LICENSE (AGPL-3.0 full text)
[ ] Update NOTICE + LEGAL.md + README
[ ] Remove secrets from git
[ ] Public GitHub + first push
[ ] Tag version (e.g. v0.4.0)
[ ] Link source in app About/Settings
[ ] Host privacy policy URL
[ ] Play listing: free + privacy + source links
[ ] Each release = matching public source

--------------------------------------------------
FASTEST PATH (ONE WEEK)
--------------------------------------------------
Day 1: LICENSE + NOTICE/LEGAL + GitHub public push
Day 2: Privacy Pages URL + Settings source link
Day 3+: Play account + listing when build is ready

Also see project files: LEGAL.md, NOTICE, PRODUCT_AUDIT.md,
app/src/main/assets/privacy_policy.html, keystore.properties.example

END OF AGPL OPEN-SOURCE PATH
