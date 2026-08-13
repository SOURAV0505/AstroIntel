Swiss Ephemeris — Java port by Thomas Mack (v2.01.00)
======================================================

File: swisseph-2.01.00-02.jar
Source: http://www.th-mack.de/international/download/
Original C library: Astrodienst AG — https://www.astro.com/swisseph/

This project uses the built-in Moshier analytic mode (no .se1 data files).

LICENSE
-------
Swiss Ephemeris is dual-licensed (AGPL for free/open use, or a commercial
license from Astrodienst). The Java port inherits those terms.
Review licensing carefully before closed-source / Play Store distribution:
  https://www.astro.com/swisseph/

Optional upgrade: place sepl_*.se1 / semo_*.se1 files in a directory and call
  SwissEphemeris.configureEphePath(path)
to switch from MOSHIER to SWISS_FILES mode.
