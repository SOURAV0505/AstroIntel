package com.astrointel.jyotish.ui

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationResourcesTest {

    @Test
    fun coreJourneyIsAvailableInEnglishAndHindi() {
        val requiredKeys = setOf(
            "language_prompt",
            "home_plain_summary",
            "home_what_you_get",
            "home_what_you_get_body",
            "birth_form_help",
            "birth_date_time",
            "birth_place",
            "birth_topics",
            "birth_time_precise",
            "birth_time_approximate",
            "action_back",
            "action_cancel",
            "action_pick_date",
            "action_pick_time",
            "action_generate_reading",
            "reading_title",
            "reading_status_help",
            "reading_promise",
            "reading_obstacles",
            "reading_timing",
            "reading_remedies",
            "library_empty_title",
            "settings_privacy_security"
        )

        val english = stringNames(File("src/main/res/values/strings.xml"))
        val hindi = stringNames(File("src/main/res/values-hi/strings.xml"))

        assertTrue("English is missing: ${requiredKeys - english}", english.containsAll(requiredKeys))
        assertTrue("Hindi is missing: ${requiredKeys - hindi}", hindi.containsAll(requiredKeys))
        assertTrue("Hindi must translate every English string", hindi.containsAll(english))
    }

    private fun stringNames(file: File): Set<String> {
        require(file.isFile) { "Missing resource file: ${file.absolutePath}" }
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val strings = document.getElementsByTagName("string")
        return (0 until strings.length)
            .mapNotNull { strings.item(it).attributes?.getNamedItem("name")?.nodeValue }
            .toSet()
    }
}
