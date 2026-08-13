package com.astrointel.jyotish.domain.model

enum class Planet(
    val displayName: String,
    val shortName: String
) {
    SUN("Sun", "Su"),
    MOON("Moon", "Mo"),
    MARS("Mars", "Ma"),
    MERCURY("Mercury", "Me"),
    JUPITER("Jupiter", "Ju"),
    VENUS("Venus", "Ve"),
    SATURN("Saturn", "Sa"),
    RAHU("Rahu", "Ra"),
    KETU("Ketu", "Ke")
}

enum class Rashi(val displayName: String, val lord: Planet) {
    ARIES("Aries", Planet.MARS),
    TAURUS("Taurus", Planet.VENUS),
    GEMINI("Gemini", Planet.MERCURY),
    CANCER("Cancer", Planet.MOON),
    LEO("Leo", Planet.SUN),
    VIRGO("Virgo", Planet.MERCURY),
    LIBRA("Libra", Planet.VENUS),
    SCORPIO("Scorpio", Planet.MARS),
    SAGITTARIUS("Sagittarius", Planet.JUPITER),
    CAPRICORN("Capricorn", Planet.SATURN),
    AQUARIUS("Aquarius", Planet.SATURN),
    PISCES("Pisces", Planet.JUPITER);

    companion object {
        fun fromIndex(index: Int): Rashi = entries[Math.floorMod(index, 12)]
    }
}

enum class Nakshatra(
    val displayName: String,
    val lord: Planet
) {
    ASHWINI("Ashwini", Planet.KETU),
    BHARANI("Bharani", Planet.VENUS),
    KRITTIKA("Krittika", Planet.SUN),
    ROHINI("Rohini", Planet.MOON),
    MRIGASHIRA("Mrigashira", Planet.MARS),
    ARDRA("Ardra", Planet.RAHU),
    PUNARVASU("Punarvasu", Planet.JUPITER),
    PUSHYA("Pushya", Planet.SATURN),
    ASHLESHA("Ashlesha", Planet.MERCURY),
    MAGHA("Magha", Planet.KETU),
    PURVA_PHALGUNI("Purva Phalguni", Planet.VENUS),
    UTTARA_PHALGUNI("Uttara Phalguni", Planet.SUN),
    HASTA("Hasta", Planet.MOON),
    CHITRA("Chitra", Planet.MARS),
    SWATI("Swati", Planet.RAHU),
    VISHAKHA("Vishakha", Planet.JUPITER),
    ANURADHA("Anuradha", Planet.SATURN),
    JYESHTHA("Jyeshtha", Planet.MERCURY),
    MULA("Mula", Planet.KETU),
    PURVA_ASHADHA("Purva Ashadha", Planet.VENUS),
    UTTARA_ASHADHA("Uttara Ashadha", Planet.SUN),
    SHRAVANA("Shravana", Planet.MOON),
    DHANISHTA("Dhanishta", Planet.MARS),
    SHATABHISHA("Shatabhisha", Planet.RAHU),
    PURVA_BHADRAPADA("Purva Bhadrapada", Planet.JUPITER),
    UTTARA_BHADRAPADA("Uttara Bhadrapada", Planet.SATURN),
    REVATI("Revati", Planet.MERCURY);

    companion object {
        fun fromIndex(index: Int): Nakshatra = entries[Math.floorMod(index, 27)]
    }
}

enum class ChartStyle { NORTH, SOUTH, EAST }

enum class TimePrecision {
    PRECISE,      // within 5 minutes
    APPROXIMATE   // ±30 min or more
}

enum class LifeTopic(
    val displayName: String,
    val description: String
) {
    CAREER("Career", "Profession, status, and work path"),
    MARRIAGE("Marriage", "Partnership and marital promise"),
    HEALTH("Health", "Vitality and constitution"),
    FINANCE("Finance", "Wealth and resources"),
    CHILDREN("Children", "Progeny promise"),
    FOREIGN_TRAVEL("Foreign Travel", "Abroad movement & settlement"),
    SPIRITUAL("Spiritual Path", "Dharma and inner growth")
}

enum class CharaKaraka(val displayName: String, val shortName: String) {
    AK("Atmakaraka", "AK"),
    AMK("Amatyakaraka", "AmK"),
    BK("Bhratrikaraka", "BK"),
    MK("Matrikaraka", "MK"),
    PK("Putrakaraka", "PK"),
    GK("Gnatikaraka", "GK"),
    DK("Darakaraka", "DK")
}

data class BirthData(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val second: Int = 0,
    val latitude: Double,
    val longitude: Double,
    /** Fixed offset used as fallback / display; engine prefers [timezoneId] when set. */
    val timezoneOffsetHours: Double,
    val placeName: String,
    val precision: TimePrecision = TimePrecision.PRECISE,
    val chartStyle: ChartStyle = ChartStyle.NORTH,
    /** IANA zone e.g. Asia/Kolkata, America/New_York — enables DST-correct JD. */
    val timezoneId: String = ""
)

data class NakshatraPada(
    val nakshatra: Nakshatra,
    val pada: Int, // 1–4
    val degreeInNakshatra: Double
)

data class PlanetPosition(
    val planet: Planet,
    val longitude: Double,          // 0–360 sidereal
    val rashi: Rashi,
    val degreeInSign: Double,
    val house: Int,                 // 1–12
    val nakshatraPada: NakshatraPada,
    val isRetrograde: Boolean = false
)

data class HouseCusp(
    val house: Int,
    val longitude: Double,
    val rashi: Rashi,
    val degreeInSign: Double
)

data class DivisionalChart(
    val name: String,               // D1, D9, …
    val positions: Map<Planet, PlanetPosition>
)

data class VimshottariPeriod(
    val lord: Planet,
    val startJd: Double,
    val endJd: Double,
    val startLabel: String,
    val endLabel: String,
    val level: String,              // maha / antar
    val parentLord: Planet? = null
)

data class YogaResult(
    val name: String,
    val present: Boolean,
    val description: String,
    val strengthNote: String = "",
    val bhangaNote: String = ""
)

data class KpPlanetRow(
    val planet: Planet,
    val longitude: Double,
    val signLord: Planet,
    val starLord: Planet,
    val subLord: Planet,
    val nakshatra: Nakshatra,
    val house: Int
)

data class KpCuspRow(
    val house: Int,
    val longitude: Double,
    val signLord: Planet,
    val starLord: Planet,
    val subLord: Planet
)

data class KpSignificatorRow(
    val house: Int,
    /** Primary: occupants of the house */
    val byOccupation: List<Planet>,
    /** Planets in stars of occupants */
    val byStarOfOccupant: List<Planet>,
    /** Lord of the house */
    val byLordship: List<Planet>,
    /** Planets in stars of the lord */
    val byStarOfLord: List<Planet>
)

data class SystemSupport(
    val system: String,
    val score: Double,              // 0–1
    val notes: List<String>
)

data class TopicReading(
    val topic: LifeTopic,
    val status: String,             // strong / conditional / unlikely
    val promise: List<String>,
    val obstacles: List<String>,
    val timing: List<String>,
    val remedies: List<String>,
    val systemsAgree: List<String>,
    val systemSupports: List<SystemSupport>,
    val dharmaNote: String
)

data class AshtakavargaChart(
    /** Points contributed by each planet (and lagna) into each sign 0–11 */
    val bhinna: Map<Planet, IntArray>,
    /** SAV: total points per sign 0–11 */
    val sav: IntArray
)

data class ShadbalaSnapshot(
    val planet: Planet,
    val total: Double,
    val notes: List<String>
)

data class JaiminiBundle(
    val charaKarakas: Map<CharaKaraka, Planet>,
    val arudhas: Map<Int, Int>,          // house 1–12 → sign index 0–11 of Arudha
    val arudhaLagnaSign: Rashi,
    val upapadaSign: Rashi,
    val karakamshaSign: Rashi,
    val rashiDrishti: Map<Rashi, List<Rashi>>,
    val argala: Map<Rashi, List<String>>,
    val charaDasha: List<CharaDashaPeriod>
)

data class CharaDashaPeriod(
    val sign: Rashi,
    val startJd: Double,
    val endJd: Double,
    val startLabel: String,
    val endLabel: String
)

data class NadiChain(
    val planet: Planet,
    val steps: List<Planet>         // planet → sign lord → next …
)

data class NadiInterlink(
    val a: Planet,
    val b: Planet,
    val kind: String,
    val note: String
)

data class NadiPattern(
    val name: String,
    val present: Boolean,
    val topics: List<LifeTopic>,
    val description: String
)

data class NadiBundle(
    val chains: List<NadiChain>,
    val interlinks: List<NadiInterlink>,
    val patterns: List<NadiPattern>,
    val pushkara: List<Planet>
)

data class TransitHit(
    val planet: Planet,
    val natalHouseFromLagna: Int,
    val natalHouseFromMoon: Int,
    val transitRashi: Rashi,
    val savPoints: Int,
    val note: String
)

data class ChartBundle(
    val birthData: BirthData,
    val julianDay: Double,
    val ayanamsa: Double,
    val ayanamsaName: String,
    val lagnaLongitude: Double,
    val lagnaRashi: Rashi,
    val planets: List<PlanetPosition>,
    val houses: List<HouseCusp>,
    val d1: DivisionalChart,
    val d9: DivisionalChart,
    val vargas: Map<String, DivisionalChart>,
    val vimshottari: List<VimshottariPeriod>,
    val yogas: List<YogaResult>,
    val ashtakavarga: AshtakavargaChart?,
    val shadbala: List<ShadbalaSnapshot>,
    val gochara: List<TransitHit>,
    val kpPlanets: List<KpPlanetRow>,
    val kpCusps: List<KpCuspRow>,
    val kpSignificators: List<KpSignificatorRow>,
    val jaimini: JaiminiBundle?,
    val nadi: NadiBundle?,
    val readings: Map<LifeTopic, TopicReading>
)
