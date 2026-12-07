package com.example.emergencyhelp_india.data.repository

import com.example.emergencyhelp_india.data.model.MetroExpresswayInfo

object MetroExpresswayRepository {

    val universalFormula = MetroExpresswayInfo(
        name = "UNIVERSAL DISTRICT FORMULA (All 780+ Districts)",
        state = "All States & UTs",
        stdCode = "<STD Code>",
        deoc = "<STD Code>-1077 (24x7 DEOC)",
        police = "<STD Code>-100 / 112",
        municipal = "<STD Code>-155304 / 1916",
        utility = "1912 (Electricity) / 1906 (LPG)",
        expresswayHelp = "1033 (All National Highways)",
        notes = "For ANY district in India: Dial <STD Code> + 1077 for District Disaster Control, or <STD Code> + 100 for District Police HQ."
    )

    val metrosAndExpressways: List<MetroExpresswayInfo> = listOf(
        // --- Major Expressways ---
        MetroExpresswayInfo(
            name = "Samruddhi Mahamarg (Mumbai-Nagpur)",
            state = "Maharashtra",
            stdCode = "Expy",
            deoc = "MSRDC Control Room",
            police = "112 / Highway Police",
            municipal = "1800-233-2233",
            utility = "9822498224 (24x7 Crane/Medical)",
            expresswayHelp = "1800-233-2233 / 9822498224",
            notes = "701 km Expressway Patrol with 24x7 emergency crane & medical trauma response.",
            isExpressway = true
        ),
        MetroExpresswayInfo(
            name = "Yamuna Expressway (Greater Noida-Agra)",
            state = "Uttar Pradesh",
            stdCode = "Expy",
            deoc = "YEIDA Control Room",
            police = "112 (UP Police)",
            municipal = "1800-102-7777",
            utility = "1800-102-7777",
            expresswayHelp = "1800-102-7777 (24x7 SOS)",
            notes = "165 km Expressway Patrol with dedicated highway rescue teams.",
            isExpressway = true
        ),
        MetroExpresswayInfo(
            name = "Agra-Lucknow & Purvanchal Expressways",
            state = "Uttar Pradesh",
            stdCode = "Expy",
            deoc = "UPEIDA Control Room",
            police = "112 (UP Police)",
            municipal = "14449 (UPEIDA)",
            utility = "14449",
            expresswayHelp = "14449 (UPEIDA 24x7 Helpline)",
            notes = "Includes Bundelkhand Expressway & Purvanchal corridors.",
            isExpressway = true
        ),
        MetroExpresswayInfo(
            name = "Delhi-Mumbai Expressway (NE-4)",
            state = "Multi-State",
            stdCode = "Expy",
            deoc = "NHAI Centralized Control",
            police = "112",
            municipal = "1033 (NHAI)",
            utility = "1033",
            expresswayHelp = "1033 (24x7 Crane & Ambulance)",
            notes = "SOS emergency calling boxes installed every 2 km across the corridor.",
            isExpressway = true
        ),
        MetroExpresswayInfo(
            name = "Eastern & Western Peripheral Expressways",
            state = "Delhi NCR / HR / UP",
            stdCode = "Expy",
            deoc = "NHAI / KMP Control",
            police = "112",
            municipal = "1033 (NHAI)",
            utility = "1033",
            expresswayHelp = "1033",
            notes = "KGP & KMP ring expressways surrounding Delhi NCR.",
            isExpressway = true
        ),

        // --- Major Metros & Cities ---
        MetroExpresswayInfo(
            name = "New Delhi (NCT)",
            state = "Delhi",
            stdCode = "011",
            deoc = "011-1077 / 011-23831077",
            police = "112 / Traffic: 011-25844444",
            municipal = "155305 (MCD) / 1916 (DJB)",
            utility = "19123 (BSES-R) / 19122 (BSES-Y)",
            expresswayHelp = "1033 (NH-48 / Dwarka Expy)",
            notes = "delhi.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Mumbai (City & Suburban)",
            state = "Maharashtra",
            stdCode = "022",
            deoc = "022-22694725 (BMC Disaster)",
            police = "112 / Traffic: 8454999999",
            municipal = "1916 (BMC 24x7 Civic & Flood)",
            utility = "19122 (Adani) / 19123 (Tata) / 1912",
            expresswayHelp = "9822498224 (Mumbai-Pune Expy)",
            notes = "portal.mcgm.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Bengaluru Urban",
            state = "Karnataka",
            stdCode = "080",
            deoc = "080-1077 / 080-22253707",
            police = "112 / Traffic: 080-22868550",
            municipal = "1533 (BBMP Control Room)",
            utility = "1912 (BESCOM) / 1916 (BWSSB)",
            expresswayHelp = "1033 (Bengaluru-Mysuru Expy)",
            notes = "bengaluruurban.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Chennai",
            state = "Tamil Nadu",
            stdCode = "044",
            deoc = "044-1077 / 044-25384520",
            police = "112 / Traffic: 044-23452362",
            municipal = "1913 (Greater Chennai Corp)",
            utility = "9498794987 (TANGEDCO) / 044-28454040",
            expresswayHelp = "1033 (ECR / GST Road NH)",
            notes = "chennai.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Hyderabad",
            state = "Telangana",
            stdCode = "040",
            deoc = "040-1077 / 040-23202813",
            police = "112 / Traffic: 040-27852482",
            municipal = "040-21111111 (GHMC / HYDRAA)",
            utility = "1912 (TGSPDCL) / 155313 (HMWSSB)",
            expresswayHelp = "105888 (Hyderabad ORR Patrol)",
            notes = "hyderabad.telangana.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Kolkata",
            state = "West Bengal",
            stdCode = "033",
            deoc = "033-1077 / 033-22143526",
            police = "100 / Traffic: 1073",
            municipal = "033-22861212 (KMC Control)",
            utility = "1912 (CESC) / 19121 (WBSEDCL)",
            expresswayHelp = "1033 (Kona / NH-16 / NH-19)",
            notes = "kmcgov.in"
        ),
        MetroExpresswayInfo(
            name = "Pune",
            state = "Maharashtra",
            stdCode = "020",
            deoc = "020-1077 / 020-26123371",
            police = "112 / Traffic: 020-26208225",
            municipal = "020-25501000 (PMC Disaster)",
            utility = "1912 (MSEDCL)",
            expresswayHelp = "9822498224 (Mumbai-Pune Expy)",
            notes = "pune.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Ahmedabad",
            state = "Gujarat",
            stdCode = "079",
            deoc = "079-1077 / 079-27552144",
            police = "112 / Traffic: 1095",
            municipal = "155303 (AMC Control Room)",
            utility = "079-22551912 (Torrent Power)",
            expresswayHelp = "1033 (Ahmedabad-Vadodara NE1)",
            notes = "ahmedabad.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Jaipur",
            state = "Rajasthan",
            stdCode = "0141",
            deoc = "0141-1077 / 0141-2204475",
            police = "112 / Traffic: 1095",
            municipal = "0141-2747400 (JMC Control)",
            utility = "1912 / 1800-180-6507 (JVVNL)",
            expresswayHelp = "1033 (Delhi-Mumbai Expy)",
            notes = "jaipur.rajasthan.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Lucknow",
            state = "Uttar Pradesh",
            stdCode = "0522",
            deoc = "0522-1077 / 0522-2623024",
            police = "112 / Traffic: 9454405155",
            municipal = "1533 (Lucknow Nagar Nigam)",
            utility = "1912 (LESA / UPPCL)",
            expresswayHelp = "14449 (Agra / Purvanchal Expy)",
            notes = "lucknow.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Visakhapatnam",
            state = "Andhra Pradesh",
            stdCode = "0891",
            deoc = "0891-1077 / 0891-2590100",
            police = "112 / Traffic: 0891-2782333",
            municipal = "1800-4250-0009 (GVMC)",
            utility = "1912 (APEPDCL)",
            expresswayHelp = "1033 (NH-16 Corridor)",
            notes = "visakhapatnam.ap.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Vijayawada (NTR District)",
            state = "Andhra Pradesh",
            stdCode = "0866",
            deoc = "0866-1077 / 0866-2575833",
            police = "112 / Traffic: 0866-2579999",
            municipal = "0866-2422400 (VMC Control)",
            utility = "1912 (APCPDCL)",
            expresswayHelp = "1033 (NH-16 / NH-65)",
            notes = "ntr.ap.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Bhimavaram (West Godavari)",
            state = "Andhra Pradesh",
            stdCode = "08816",
            deoc = "08816-1077 / 08816-299219",
            police = "112 / 08816-222333",
            municipal = "08816-223002 (Municipality)",
            utility = "1912 (APEPDCL)",
            expresswayHelp = "1033 (NH-216 / NH-165)",
            notes = "westgodavari.ap.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Kochi (Ernakulam)",
            state = "Kerala",
            stdCode = "0484",
            deoc = "0484-1077 / 0484-2423513",
            police = "112 / Traffic: 0484-2394218",
            municipal = "0484-2369007 (Kochi Corp)",
            utility = "1912 (KSEB)",
            expresswayHelp = "9846100100 (Kerala Highway Police)",
            notes = "ernakulam.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Guwahati (Kamrup Metro)",
            state = "Assam",
            stdCode = "0361",
            deoc = "0361-1077 / 0361-2733052",
            police = "112 / Traffic: 0361-2730989",
            municipal = "0361-2540529 (GMC Control)",
            utility = "1912 (APDCL)",
            expresswayHelp = "1033 (NH-27 Corridor)",
            notes = "kamrupmetro.assam.gov.in"
        ),
        MetroExpresswayInfo(
            name = "Bhopal",
            state = "Madhya Pradesh",
            stdCode = "0755",
            deoc = "0755-1077 / 0755-2540494",
            police = "112 / Traffic: 0755-2443850",
            municipal = "155304 (BMC Smart City)",
            utility = "1912 (MPMKVVCL)",
            expresswayHelp = "1033 (NH-46 Corridor)",
            notes = "bhopal.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Patna",
            state = "Bihar",
            stdCode = "0612",
            deoc = "0612-1077 / 0612-2219320",
            police = "112 / Traffic: 0612-2219151",
            municipal = "155304 (PMC Control Room)",
            utility = "1912 (SBPDCL / PESU)",
            expresswayHelp = "1033 (JP Ganga Path / NH)",
            notes = "patna.nic.in"
        ),
        MetroExpresswayInfo(
            name = "Bhubaneswar (Khordha)",
            state = "Odisha",
            stdCode = "0674",
            deoc = "0674-1077 / 06755-220002",
            police = "112 / Traffic: 0674-2530035",
            municipal = "1929 (Bhubaneswar One / BMC)",
            utility = "1912 (TPCODL)",
            expresswayHelp = "1033 (NH-16 Corridor)",
            notes = "khordha.odisha.gov.in"
        )
    )

    val allEntries: List<MetroExpresswayInfo> = listOf(universalFormula) + metrosAndExpressways

    fun searchMetros(query: String): List<MetroExpresswayInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allEntries
        return allEntries.filter {
            it.name.lowercase().contains(q) ||
            it.state.lowercase().contains(q) ||
            it.stdCode.lowercase().contains(q) ||
            it.notes.lowercase().contains(q) ||
            it.deoc.lowercase().contains(q) ||
            it.police.lowercase().contains(q) ||
            it.expresswayHelp.lowercase().contains(q)
        }
    }
}
