package com.example.emergencyhelp_india

import com.example.emergencyhelp_india.data.model.HelplineCategory
import com.example.emergencyhelp_india.data.repository.FirstAidRepository
import com.example.emergencyhelp_india.data.repository.HelplinesRepository
import com.example.emergencyhelp_india.data.repository.MetroExpresswayRepository
import com.example.emergencyhelp_india.data.repository.StateDirectoryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyHelpUnitTest {

    @Test
    fun testCriticalNationalNumbersPresent() {
        val numbers = HelplinesRepository.helplines.map { it.number }
        assertTrue("ERSS 112 must be present", numbers.contains("112"))
        assertTrue("Police 100 must be present", numbers.contains("100"))
        assertTrue("Fire 101 must be present", numbers.contains("101"))
        assertTrue("Ambulance 108 must be present", numbers.contains("108"))
        assertTrue("Women helpline 1091 must be present", numbers.contains("1091"))
        assertTrue("Childline 1098 must be present", numbers.contains("1098"))
        assertTrue("Cyber crime 1930 must be present", numbers.contains("1930"))
        assertTrue("Tele-MANAS 14416 must be present", numbers.contains("14416"))
    }

    @Test
    fun testMasterDirectoryNationalHelplinesCount() {
        val helplines = HelplinesRepository.helplines
        assertEquals("Master directory must contain all 47 official national helplines", 47, helplines.size)

        // Verify metadata integrity
        for (item in helplines) {
            assertTrue("Helpline ${item.id} must have a valid number", item.number.isNotBlank())
            assertTrue("Helpline ${item.id} must have a valid name", item.name.isNotBlank())
            assertTrue("Helpline ${item.id} must have operating hours", item.operatingHours.isNotBlank())
            assertTrue("Helpline ${item.id} must have nodal authority", item.nodalMinistry.isNotBlank())
        }
    }

    @Test
    fun testStateDirectoryCoverage() {
        val states = StateDirectoryRepository.statesAndUts
        assertEquals("State directory must cover all 28 States and 8 Union Territories (36 total)", 36, states.size)

        val statesCount = states.count { it.type == "State" }
        val utsCount = states.count { it.type == "UT" }
        assertEquals("28 States expected", 28, statesCount)
        assertEquals("8 Union Territories expected", 8, utsCount)

        // Verify key states
        assertTrue(states.any { it.stateName == "Karnataka" && it.police.contains("112") })
        assertTrue(states.any { it.stateName == "Maharashtra" && it.police.contains("112") })
        assertTrue(states.any { it.stateName.contains("Delhi") && it.type == "UT" })
        assertTrue(states.any { it.stateName == "Tamil Nadu" && it.disasterControl.contains("1070") })
    }

    @Test
    fun testStateDirectorySearch() {
        val karnatakaSearch = StateDirectoryRepository.searchStates("Karnataka")
        assertEquals(1, karnatakaSearch.size)
        assertEquals("Karnataka", karnatakaSearch.first().stateName)

        val bescomSearch = StateDirectoryRepository.searchStates("BESCOM")
        assertTrue("BESCOM search must return Karnataka", bescomSearch.any { it.stateName == "Karnataka" })

        val southRegionSearch = StateDirectoryRepository.searchStates("South")
        assertTrue("South region search must return multiple states", southRegionSearch.size >= 5)
    }

    @Test
    fun testMetrosAndExpresswaysDirectory() {
        val entries = MetroExpresswayRepository.allEntries
        assertTrue("Metros and expressways must have 24 entries (Universal Formula + 23 routes/cities)", entries.size >= 24)

        // Verify Universal District Formula
        val universal = entries.first()
        assertEquals("<STD Code>", universal.stdCode)
        assertTrue(universal.name.contains("780+", ignoreCase = true))
        assertTrue(universal.notes.contains("District Disaster Control", ignoreCase = true))

        // Verify Expressways
        val expressways = entries.filter { it.isExpressway }
        assertTrue("Must include major expressways", expressways.size >= 5)
        assertTrue(expressways.any { it.name.contains("Samruddhi") })
        assertTrue(expressways.any { it.name.contains("Yamuna") })

        // Verify Search
        val searchYamuna = MetroExpresswayRepository.searchMetros("Yamuna")
        assertEquals(1, searchYamuna.size)
        assertEquals("Yamuna Expressway (Greater Noida-Agra)", searchYamuna.first().name)

        val searchFormula = MetroExpresswayRepository.searchMetros("1077")
        assertTrue(searchFormula.any { it.stdCode == "<STD Code>" })
    }

    @Test
    fun testSearchFunctionality() {
        // Query by number
        val search112 = HelplinesRepository.search("112", HelplineCategory.ALL)
        assertTrue(search112.isNotEmpty())
        assertEquals("112", search112.first().number)

        // Query by keyword "cyber"
        val cyberResults = HelplinesRepository.search("cyber", HelplineCategory.ALL)
        assertTrue(cyberResults.any { it.number == "1930" })

        // Query by category filter
        val policeResults = HelplinesRepository.search("", HelplineCategory.POLICE)
        assertTrue(policeResults.any { it.number == "100" })
        assertTrue(policeResults.any { it.number == "112" })
    }

    @Test
    fun testFirstAidGuidesIntegrity() {
        val guides = FirstAidRepository.guides
        assertTrue("Must contain multiple life-saving guides", guides.size >= 6)

        val cpr = guides.find { it.id == "cpr" }
        assertNotNull("CPR guide must exist", cpr)
        assertTrue("CPR must contain steps", cpr!!.steps.isNotEmpty())
        assertTrue("CPR must have DOs", cpr.dos.isNotEmpty())
        assertTrue("CPR must have DON'Ts", cpr.donts.isNotEmpty())

        val snakeBite = guides.find { it.id == "snake_bite" }
        assertNotNull("Snake bite protocol must exist for India", snakeBite)
        assertTrue(snakeBite!!.donts.any { it.contains("tourniquet", ignoreCase = true) || it.contains("cut", ignoreCase = true) })
    }

    @Test
    fun testAdaptiveBannerDimensions() {
        val dimension = com.example.emergencyhelp_india.util.AdaptiveAdHelper.AdaptiveBannerDimension(360, 54)
        assertTrue("Width must be positive", dimension.widthDp > 0)
        assertTrue("Adaptive banner height must be at least 50dp", dimension.heightDp >= 50)
        assertEquals(
            "ca-app-pub-3782279282658975/3521426038",
            com.example.emergencyhelp_india.util.AdaptiveAdHelper.BANNER_AD_UNIT_ID
        )
        assertEquals(
            "ca-app-pub-3940256099942544/9214589741",
            com.example.emergencyhelp_india.util.AdaptiveAdHelper.TEST_ADAPTIVE_BANNER_AD_UNIT_ID
        )
    }
}
