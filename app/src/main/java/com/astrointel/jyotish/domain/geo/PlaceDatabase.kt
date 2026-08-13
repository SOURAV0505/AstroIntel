package com.astrointel.jyotish.domain.geo

/**
 * Offline city catalog for birth-form place picker.
 * [timezoneId] is IANA (DST-aware via [TimezoneResolver]).
 * [timezoneOffsetHours] is a standard-time fallback only.
 */
data class PlaceEntry(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val timezoneOffsetHours: Double
) {
    val displayLabel: String get() = "$name, $country"
}

object PlaceDatabase {

    private fun p(
        name: String,
        country: String,
        lat: Double,
        lon: Double,
        zone: String,
        fallback: Double
    ) = PlaceEntry(name, country, lat, lon, zone, fallback)

    val places: List<PlaceEntry> = listOf(
        // India (no DST)
        p("New Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata", 5.5),
        p("Mumbai", "India", 19.0760, 72.8777, "Asia/Kolkata", 5.5),
        p("Bengaluru", "India", 12.9716, 77.5946, "Asia/Kolkata", 5.5),
        p("Chennai", "India", 13.0827, 80.2707, "Asia/Kolkata", 5.5),
        p("Kolkata", "India", 22.5726, 88.3639, "Asia/Kolkata", 5.5),
        p("Hyderabad", "India", 17.3850, 78.4867, "Asia/Kolkata", 5.5),
        p("Pune", "India", 18.5204, 73.8567, "Asia/Kolkata", 5.5),
        p("Ahmedabad", "India", 23.0225, 72.5714, "Asia/Kolkata", 5.5),
        p("Jaipur", "India", 26.9124, 75.7873, "Asia/Kolkata", 5.5),
        p("Lucknow", "India", 26.8467, 80.9462, "Asia/Kolkata", 5.5),
        p("Varanasi", "India", 25.3176, 82.9739, "Asia/Kolkata", 5.5),
        p("Patna", "India", 25.5941, 85.1376, "Asia/Kolkata", 5.5),
        p("Bhopal", "India", 23.2599, 77.4126, "Asia/Kolkata", 5.5),
        p("Indore", "India", 22.7196, 75.8577, "Asia/Kolkata", 5.5),
        p("Chandigarh", "India", 30.7333, 76.7794, "Asia/Kolkata", 5.5),
        p("Amritsar", "India", 31.6340, 74.8723, "Asia/Kolkata", 5.5),
        p("Srinagar", "India", 34.0837, 74.7973, "Asia/Kolkata", 5.5),
        p("Guwahati", "India", 26.1445, 91.7362, "Asia/Kolkata", 5.5),
        p("Bhubaneswar", "India", 20.2961, 85.8245, "Asia/Kolkata", 5.5),
        p("Thiruvananthapuram", "India", 8.5241, 76.9366, "Asia/Kolkata", 5.5),
        p("Kochi", "India", 9.9312, 76.2673, "Asia/Kolkata", 5.5),
        p("Coimbatore", "India", 11.0168, 76.9558, "Asia/Kolkata", 5.5),
        p("Madurai", "India", 9.9252, 78.1198, "Asia/Kolkata", 5.5),
        p("Mysuru", "India", 12.2958, 76.6394, "Asia/Kolkata", 5.5),
        p("Nagpur", "India", 21.1458, 79.0882, "Asia/Kolkata", 5.5),
        p("Surat", "India", 21.1702, 72.8311, "Asia/Kolkata", 5.5),
        p("Vadodara", "India", 22.3072, 73.1812, "Asia/Kolkata", 5.5),
        p("Rajkot", "India", 22.3039, 70.8022, "Asia/Kolkata", 5.5),
        p("Visakhapatnam", "India", 17.6868, 83.2185, "Asia/Kolkata", 5.5),
        p("Vijayawada", "India", 16.5062, 80.6480, "Asia/Kolkata", 5.5),
        p("Tirupati", "India", 13.6288, 79.4192, "Asia/Kolkata", 5.5),
        p("Rishikesh", "India", 30.0869, 78.2676, "Asia/Kolkata", 5.5),
        p("Haridwar", "India", 29.9457, 78.1642, "Asia/Kolkata", 5.5),
        p("Udaipur", "India", 24.5854, 73.7125, "Asia/Kolkata", 5.5),
        p("Jodhpur", "India", 26.2389, 73.0243, "Asia/Kolkata", 5.5),
        p("Agra", "India", 27.1767, 78.0081, "Asia/Kolkata", 5.5),
        p("Kanpur", "India", 26.4499, 80.3319, "Asia/Kolkata", 5.5),
        p("Ranchi", "India", 23.3441, 85.3096, "Asia/Kolkata", 5.5),
        p("Raipur", "India", 21.2514, 81.6296, "Asia/Kolkata", 5.5),
        p("Dehradun", "India", 30.3165, 78.0322, "Asia/Kolkata", 5.5),
        p("Shimla", "India", 31.1048, 77.1734, "Asia/Kolkata", 5.5),
        p("Gangtok", "India", 27.3389, 88.6065, "Asia/Kolkata", 5.5),
        p("Imphal", "India", 24.8170, 93.9368, "Asia/Kolkata", 5.5),
        p("Shillong", "India", 25.5788, 91.8933, "Asia/Kolkata", 5.5),
        p("Pondicherry", "India", 11.9416, 79.8083, "Asia/Kolkata", 5.5),
        p("Goa (Panaji)", "India", 15.4909, 73.8278, "Asia/Kolkata", 5.5),
        // Neighbors / diaspora (DST-relevant zones included)
        p("Kathmandu", "Nepal", 27.7172, 85.3240, "Asia/Kathmandu", 5.75),
        p("Colombo", "Sri Lanka", 6.9271, 79.8612, "Asia/Colombo", 5.5),
        p("Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka", 6.0),
        p("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi", 5.0),
        p("Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi", 5.0),
        p("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai", 4.0),
        p("Abu Dhabi", "UAE", 24.4539, 54.3773, "Asia/Dubai", 4.0),
        p("Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore", 8.0),
        p("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", 8.0),
        p("Bangkok", "Thailand", 13.7563, 100.5018, "Asia/Bangkok", 7.0),
        p("Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta", 7.0),
        p("Hong Kong", "China", 22.3193, 114.1694, "Asia/Hong_Kong", 8.0),
        p("Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo", 9.0),
        p("Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney", 10.0),
        p("Melbourne", "Australia", -37.8136, 144.9631, "Australia/Melbourne", 10.0),
        p("London", "UK", 51.5074, -0.1278, "Europe/London", 0.0),
        p("Paris", "France", 48.8566, 2.3522, "Europe/Paris", 1.0),
        p("Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin", 1.0),
        p("Moscow", "Russia", 55.7558, 37.6173, "Europe/Moscow", 3.0),
        p("New York", "USA", 40.7128, -74.0060, "America/New_York", -5.0),
        p("Los Angeles", "USA", 34.0522, -118.2437, "America/Los_Angeles", -8.0),
        p("Chicago", "USA", 41.8781, -87.6298, "America/Chicago", -6.0),
        p("Houston", "USA", 29.7604, -95.3698, "America/Chicago", -6.0),
        p("San Francisco", "USA", 37.7749, -122.4194, "America/Los_Angeles", -8.0),
        p("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto", -5.0),
        p("Vancouver", "Canada", 49.2827, -123.1207, "America/Vancouver", -8.0),
        p("Johannesburg", "South Africa", -26.2041, 28.0473, "Africa/Johannesburg", 2.0),
        p("Nairobi", "Kenya", -1.2921, 36.8219, "Africa/Nairobi", 3.0),
        p("Port of Spain", "Trinidad", 10.6596, -61.5086, "America/Port_of_Spain", -4.0),
        p("Suva", "Fiji", -18.1416, 178.4419, "Pacific/Fiji", 12.0)
    )

    fun search(query: String, limit: Int = 12): List<PlaceEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return places.take(limit)
        return places
            .map { place ->
                val label = place.displayLabel.lowercase()
                val score = when {
                    place.name.lowercase().startsWith(q) -> 0
                    label.startsWith(q) -> 1
                    place.name.lowercase().contains(q) -> 2
                    label.contains(q) -> 3
                    place.timezoneId.lowercase().contains(q) -> 4
                    else -> 99
                }
                place to score
            }
            .filter { it.second < 99 }
            .sortedBy { it.second }
            .map { it.first }
            .take(limit)
    }
}
