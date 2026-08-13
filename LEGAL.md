# AstroIntel — Legal & distribution gates

## Swiss Ephemeris (release blocker)

AstroIntel links the **Swiss Ephemeris Java port** (Thomas Mack) / Astrodienst Swiss Ephemeris.

**You must pick one path before a closed-source Play Store release:**

1. **AGPL open-source distribution**  
   - Release full corresponding source under AGPL (or compatible obligations as advised by counsel).  
   - Provide source offer as required.

2. **Commercial license from Astrodienst**  
   - Purchase/obtain a commercial Swiss Ephemeris license for your distribution model.  
   - See: https://www.astro.com/swisseph/

Shipping a closed binary with SE without a commercial license or AGPL compliance is a **legal risk**. This is not optional polish.

App Settings → Engine & license surfaces this gate to developers and operators.

## Other notices

- Birth data is sensitive personal data; see `app/src/main/assets/privacy_policy.html`.
- Health-related topics are educational only.
- Rectification is heuristic, not professional certification of birth time.

## Suggested open-source LICENSE

If you choose the AGPL path for SE, place an AGPL-3.0 `LICENSE` at repo root and keep `NOTICE` attributions updated. If you choose commercial SE + a different app license, document that clearly with counsel.
