# AstroIntel — Brutal Product Audit (QA Lead + Growth PM)

**Date:** 2026-07-31  
**Verdict:** Strong technical ambition. Weak product. You built a multi-system desk for *yourself*, then dressed it as a consumer app. That will not retain normal users, will not pass a careful Play review unscathed, and will not monetize without either betraying the ethics promise or dying free.

---

## One-line truth

You are not competing with Co–Star. You are competing with **Jagannatha Hora + a local pandit**. If the math is wrong or the copy overclaims, you lose both audiences.

---

## Critical findings (P0)

### 1. False confidence is the product bug
The decision engine outputs `strong` / `conditional` / `unlikely` with percentage-like system scores. Those scores are **heuristic house/yoga/KP stubs**, not validated predictive models. Showing “87%” and “STRONG” trains users to treat a research tool as fate software.

**Fix shipped:** human status labels (Indicated / Mixed / Unclear), confidence disclaimer on every reading, approximate birth-time **cannot** stay at strong convergence.

### 2. Birth-time precision defaults to “precise”
Default `preciseTime = true` means most users leave it on, get KP-flavored timing language, and believe minute-level claims they cannot support.

**Fix shipped:** default approximate; form explains what precision unlocks; results banner when approximate.

### 3. Cloud backup of birth charts is a privacy bomb
`backup_rules` / `data_extraction_rules` **included** `astrointel.db` in cloud backup. Birth datetime + coordinates are sensitive PII (and culturally intimate). Auto-uploading that to Google backup without explicit consent is a DPDP/GDPR-class mistake and a trust killer.

**Fix shipped:** exclude DB from cloud backup; allow device-to-device transfer only; Settings privacy copy + delete-all charts.

### 4. Share leaks full birth data
Share sheet sent place + full birth clock + reading. One WhatsApp forward = permanent PII leak.

**Fix shipped:** share omits lat/lon/seconds; marks precision; ethical + medical disclaimer footer.

### 5. Swiss Ephemeris AGPL is a store / distribution landmine
Shipping SE without AGPL source release **or** a commercial Astrodienst license is not a “later” item. It is a **blocker** for closed-source Play distribution.

**Fix shipped:** louder Settings disclosure; audit calls this a release gate (not code-solvable without license decision).

### 6. HEALTH topic + remedies without hard medical framing is App Store risk
Google Play medical/claims policies hate “diagnosis-adjacent” copy. You already had one medical line; not enough surface area.

**Fix shipped:** stronger Health obstacle copy; share footer; reading-tab medical note when Health is present.

---

## Weak UX (P1)

| Issue | Why it hurts | Fix |
|--------|----------------|-----|
| Home is a feature dump + “PHASE 1–2 BUILD” changelog | Users scroll past CTA; looks unfinished | CTA first; kill build notes; value in 2 lines |
| 9 raw enum tabs (`VARGAS`, `NADI`) | Experts skim; beginners bounce | Human labels; Reading first (kept) |
| Birth form is one long advanced form | Cognitive overload; lat/lon frighten non-technical users | Collapse advanced coords |
| Manual D/M/Y text fields | Error-prone on mobile | Kept for now (no Material date picker dependency fight); better validation copy |
| Feature jewels not tappable | Dead UI | Left as education chips; primary path is CTA |
| Dual Share buttons on Results | Clutter | Single share action |
| Library empty state no action | Dead end | CTA → new reading |
| Maximalist “LSD mandala” aesthetic | Undermines “serious desk”; accessibility/readability risk for 40+ core Jyotish users | Softened copy; full visual redesign deferred (costly) |

---

## Confusing flows

1. **Home → Serious Reading → mega-form → 9-tab wall**  
   No intermediate “what you’ll get” or estimated time. Feels like filing a tax form to open an encyclopedia.

2. **Topic multi-select defaults to Career + Marriage**  
   Fine for demo; users may not notice other topics exist. OK for MVP if copy is clear.

3. **Reopen from library recomputes everything**  
   Good for engine upgrades; bad if results “change” silently. Need “engine version on chart” later.

4. **Timezone = fixed offset, not IANA**  
   DST / historical offset errors silently shift Lagna. Open P0 accuracy risk for non-India users.

---

## Retention risks

| Reality | Implication |
|---------|-------------|
| One-shot utility (birth → reading) | Day-7 retention will be near zero without a *return ritual* that is still dharmic |
| No entertainment daily horoscope (correct ethically) | You must retain via **library re-open**, **learning path**, **transit journal**, or **family charts** — not FOMO push |
| Learning is a glossary card | Not a habit loop |
| “100% free forever” with no community | No network effects |

**Honest retention model for this product:**
- Primary: multi-person chart library (self, spouse, child, client) — *already partially there*
- Secondary: learning that unlocks after first chart (“what is your Atmakaraka?”)
- Tertiary: optional monthly gochara note *on saved charts only* (not spammy sun-sign blasts)

**Do not build:** streak counters, fear alerts (“Saturn is attacking your 7th”), AI flirty chatbot.

---

## Monetization mistakes

1. **“100% free” as brand identity** blocks optional paid depth without looking hypocritical.  
2. **No sustainable free tier definition** (what stays free when server/sync appears).  
3. **Paywalling core readings** would destroy dharmic positioning and reviews.  
4. **Ads in a birth-data app** = privacy and tone suicide.

**Correct monetization (if any):**
- Core offline reading: **always free**
- Optional: PDF export polish, multi-device encrypted sync, printed-quality ephemeris (commercial SE), client-management for *professional* jyotishis
- Dana / “support the desk” — never required

**Fix shipped:** Settings framing — free core forever; no ads; optional future pro without gating readings.

---

## App Store / Play risks

| Risk | Severity | Action |
|------|----------|--------|
| SE AGPL vs closed binary | **Blocker** | Buy commercial license or open-source under AGPL |
| Medical claims (Health) | High | Disclaimers shipped; avoid “cure/predict illness” language forever |
| Sensitive events (marriage/children) | Medium | Keep free-will copy; no absolute doom |
| Privacy policy missing from listing | High for release | In-app privacy section shipped; host URL before listing |
| Data safety form (birth data stored) | High | Declare local storage; no sale; no ads |
| “AI” in branding if not using LLM | Medium | You are rule-based — do not market as generative AI |

---

## Privacy issues

| Issue | Status |
|-------|--------|
| Birth PII in Room unencrypted | Accepted for offline MVP; document; future SQLCipher if cloud |
| Cloud backup of charts | **Fixed: excluded** |
| Analytics opt-in, no birth fields | Good — keep |
| Share PII | **Fixed: redacted** |
| `allowBackup=true` | OK if rules exclude sensitive DB |
| No delete-all | **Fixed** |

---

## Tech debt traps (do not dig deeper)

1. **Expanding “400 yogas” before golden-chart accuracy + DST** — vanity depth.  
2. **Nadiamsha D-150 / liquid-chrome UI** — prestige features nobody asks for first.  
3. **FastAPI + accounts before 100 real users** — premature distributed system.  
4. **Scoring theater** — more systems ≠ more truth if each system is thin.  
5. **One god-object DecisionEngine** — will rot; split topic rules only after tests lock behavior.  
6. **Moshier marketed as “precise”** — disclose mode; bundle `.se1` only with license clarity.

---

## Unnecessary features (cut or defer)

| Feature | Verdict |
|---------|---------|
| Photoreal psychedelic home mockup | Defer — hurts serious brand |
| All 16 vargas dumped equally | Defer progressive disclosure (D1/D9/D10 first) |
| Entertainment chatbot | Correctly out of scope — keep out |
| Push transit fear engine | Never |
| Cloud accounts for MVP | Defer |
| Hindi before form UX works | Defer one sprint; then do Hindi (real market) |

---

## What “fixed” means in this pass

Shipped in code (this session):

1. Privacy backup exclusion + delete-all charts + privacy copy  
2. Safer birth form (approx default, advanced collapse, precision education)  
3. Results honesty (status labels, banners, medical note, tab labels, single share)  
4. Decision precision gate for approximate times  
5. Share redaction + disclaimers  
6. Home CTA prioritization + kill changelog bloat  
7. Library empty CTA  
8. Settings: privacy, data control, monetization honesty, license gate  

Still open (human / legal only — not fully automatable in code):

- Commercial Swiss Ephemeris license purchase **or** AGPL source release (see `LEGAL.md`)  
- Host `app/src/main/assets/privacy_policy.html` at a public HTTPS URL for Play listing  
- Real release keystore secrets (`keystore.properties` — never commit)  

Shipped in v0.3–v0.4:

- IANA/DST timezone, date/time pickers, timing intersections  
- SQLCipher encryption-at-rest + Keystore passphrase  
- Calm / Cosmic UI modes  
- Birth-time rectification scan  
- Hindi shell i18n (`values-hi`)  
- Privacy HTML asset + in-app WebView  
- CI workflow, signing template, launcher polish, NOTICE/LEGAL  


---

## North-star product (recommended)

**AstroIntel = offline multi-system chart desk for serious students and practitioners.**  
Not a horoscope toy. Not an AI oracle.  

**Activation metric:** first chart saved with *user’s own* birth data (not Delhi sample).  
**Retention metric:** 2+ charts in library OR reopen within 7 days.  
**Quality metric:** lagna/planet positions within arcminutes of JHora on golden set.  
**Ethics metric:** zero absolute-doom strings; health always defers to medicine.

If a feature does not improve those four, do not build it.
