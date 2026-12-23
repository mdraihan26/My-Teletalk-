package com.example.data

import kotlin.math.roundToInt

object TeletalkCatalog {

    val suggestedAmounts = listOf(10, 20, 30, 40, 50, 100)

    val teleplanInternetOptions = listOf(
        0.0 to "0 MB",
        1024.0 to "1 GB",
        2048.0 to "2 GB",
        3072.0 to "3 GB",
        5120.0 to "5 GB",
        8192.0 to "8 GB",
        10240.0 to "10 GB",
        15360.0 to "15 GB"
    )

    val teleplanMinuteOptions = listOf(0, 10, 25, 50, 100, 150, 200, 250, 300, 400)
    val teleplanValidityOptions = listOf(3, 7, 30)
    val teleplanSmsOptions = listOf(0, 50, 100)

    fun calculateTeleplanPrice(dataMb: Double, minutes: Int, sms: Int, validityDays: Int): Double {
        if (dataMb <= 0.0 && minutes <= 0 && sms <= 0) return 0.0
        val validityMultiplier = when (validityDays) {
            3 -> 0.85
            7 -> 1.0
            else -> 1.28
        }
        val dataCost = (dataMb / 1024.0) * 14.5 * validityMultiplier
        val minCost = minutes * 0.62 * validityMultiplier
        val smsCost = sms * 0.13 * validityMultiplier
        return ((dataCost + minCost + smsCost) * 10.0).roundToInt() / 10.0
    }

    val offers: List<OfferItem> = listOf(
        // Featured / Top Picks
        OfferItem("min_75_5d", OfferCategory.MINUTES, "0 GB", 0.0, 75, 0, 5, "5 DAY", 49, bonusPoints = 10, isFeatured = true),
        OfferItem("int_20gb_30d", OfferCategory.INTERNET, "20 GB", 20480.0, 0, 0, 30, "30 DAY", 229, bonusPoints = 45, isFeatured = true),
        OfferItem("bnd_5gb_250m_7d", OfferCategory.BUNDLE, "5 GB", 5120.0, 250, 50, 7, "7 DAY", 167, bonusPoints = 35, isFeatured = true),
        OfferItem("bnd_50gb_1000m_30d", OfferCategory.BUNDLE, "50 GB", 51200.0, 1000, 0, 30, "30 DAY", 648, bonusPoints = 120, isFeatured = true),
        OfferItem("int_1gb_1d", OfferCategory.INTERNET, "1 GB", 1024.0, 0, 0, 1, "1 DAY", 16, bonusPoints = 5, isFeatured = true),

        // Internet Packs
        OfferItem("int_100mb_7d", OfferCategory.INTERNET, "100 MB", 100.0, 0, 0, 7, "7 DAY", 11, bonusPoints = 2),
        OfferItem("int_100mb_30d", OfferCategory.INTERNET, "100 MB", 100.0, 0, 0, 30, "30 DAY", 23, bonusPoints = 4),
        OfferItem("int_500mb_7d", OfferCategory.INTERNET, "500 MB", 500.0, 0, 0, 7, "7 DAY", 18, bonusPoints = 3),
        OfferItem("int_500mb_30d", OfferCategory.INTERNET, "500 MB", 500.0, 0, 0, 30, "30 DAY", 37, bonusPoints = 7),
        OfferItem("int_1gb_2d", OfferCategory.INTERNET, "1 GB", 1024.0, 0, 0, 2, "2 DAY", 13, bonusPoints = 3),
        OfferItem("int_1gb_7d", OfferCategory.INTERNET, "1 GB", 1024.0, 0, 0, 7, "7 DAY", 22, bonusPoints = 5),
        OfferItem("int_1gb_30d", OfferCategory.INTERNET, "1 GB", 1024.0, 0, 0, 30, "30 DAY", 56, bonusPoints = 12),
        OfferItem("int_2gb_1d", OfferCategory.INTERNET, "2 GB", 2048.0, 0, 0, 1, "1 DAY", 28, bonusPoints = 6),
        OfferItem("int_2_1gb_7d", OfferCategory.INTERNET, "2.10 GB", 2150.4, 0, 0, 7, "7 DAY", 38, bonusPoints = 8),
        OfferItem("int_2gb_30d", OfferCategory.INTERNET, "2 GB", 2048.0, 0, 0, 30, "30 DAY", 88, bonusPoints = 18),
        OfferItem("int_3_15gb_3d", OfferCategory.INTERNET, "3.15 GB", 3225.6, 0, 0, 3, "3 DAY", 41, bonusPoints = 8),
        OfferItem("int_3_15gb_7d", OfferCategory.INTERNET, "3.15 GB", 3225.6, 0, 0, 7, "7 DAY", 46, bonusPoints = 9),
        OfferItem("int_3gb_30d", OfferCategory.INTERNET, "3 GB", 3072.0, 0, 0, 30, "30 DAY", 131, bonusPoints = 26),
        OfferItem("int_4_21gb_7d", OfferCategory.INTERNET, "4.21 GB", 4311.0, 0, 0, 7, "7 DAY", 55, bonusPoints = 11),
        OfferItem("int_4gb_30d", OfferCategory.INTERNET, "4 GB", 4096.0, 0, 0, 30, "30 DAY", 166, bonusPoints = 33),
        OfferItem("int_5_26gb_7d", OfferCategory.INTERNET, "5.26 GB", 5386.2, 0, 0, 7, "7 DAY", 67, bonusPoints = 13),
        OfferItem("int_5gb_30d", OfferCategory.INTERNET, "5 GB", 5120.0, 0, 0, 30, "30 DAY", 191, bonusPoints = 38),
        OfferItem("int_10gb_7d", OfferCategory.INTERNET, "10 GB", 10240.0, 0, 0, 7, "7 DAY", 102, bonusPoints = 20),
        OfferItem("int_15_77gb_7d", OfferCategory.INTERNET, "15.77 GB", 16148.5, 0, 0, 7, "7 DAY", 136, bonusPoints = 27),
        OfferItem("int_15gb_30d", OfferCategory.INTERNET, "15 GB", 15360.0, 0, 0, 30, "30 DAY", 259, bonusPoints = 52),
        OfferItem("int_30gb_30d_a", OfferCategory.INTERNET, "30 GB", 30720.0, 0, 0, 30, "30 DAY", 284, bonusPoints = 57),
        OfferItem("int_30gb_30d_b", OfferCategory.INTERNET, "30 GB", 30720.0, 0, 0, 30, "30 DAY", 359, bonusPoints = 72),
        OfferItem("int_45gb_30d", OfferCategory.INTERNET, "45 GB", 46080.0, 0, 0, 30, "30 DAY", 419, bonusPoints = 84),
        OfferItem("int_25gb_unl", OfferCategory.INTERNET, "25 GB", 25600.0, 0, 0, 0, "UNLIMITED", 271, bonusPoints = 55),
        OfferItem("int_50gb_unl", OfferCategory.INTERNET, "50 GB", 51200.0, 0, 0, 0, "UNLIMITED", 563, bonusPoints = 110),
        OfferItem("int_75gb_unl", OfferCategory.INTERNET, "75 GB", 76800.0, 0, 0, 0, "UNLIMITED", 751, bonusPoints = 150),

        // Minutes Packs
        OfferItem("min_23_3d", OfferCategory.MINUTES, "0 GB", 0.0, 23, 0, 3, "3 DAY", 15, bonusPoints = 3),
        OfferItem("min_53_3d", OfferCategory.MINUTES, "0 GB", 0.0, 53, 0, 3, "3 DAY", 34, bonusPoints = 7),
        OfferItem("min_108_7d", OfferCategory.MINUTES, "0 GB", 0.0, 108, 0, 7, "7 DAY", 69, bonusPoints = 14),
        OfferItem("min_143_7d", OfferCategory.MINUTES, "0 GB", 0.0, 143, 0, 7, "7 DAY", 91, bonusPoints = 18),
        OfferItem("min_116_10d", OfferCategory.MINUTES, "0 GB", 0.0, 116, 0, 10, "10 DAY", 74, bonusPoints = 15),
        OfferItem("min_168_30d", OfferCategory.MINUTES, "0 GB", 0.0, 168, 0, 30, "30 DAY", 109, bonusPoints = 22),
        OfferItem("min_214_30d", OfferCategory.MINUTES, "0 GB", 0.0, 214, 0, 30, "30 DAY", 139, bonusPoints = 28),
        OfferItem("min_477_30d", OfferCategory.MINUTES, "0 GB", 0.0, 477, 0, 30, "30 DAY", 301, bonusPoints = 60),

        // SMS Packs
        OfferItem("sms_50_3d", OfferCategory.SMS, "0 GB", 0.0, 0, 50, 3, "3 DAY", 7, bonusPoints = 2),
        OfferItem("sms_100_7d", OfferCategory.SMS, "0 GB", 0.0, 0, 100, 7, "7 DAY", 14, bonusPoints = 3),
        OfferItem("sms_500_30d", OfferCategory.SMS, "0 GB", 0.0, 0, 500, 30, "30 DAY", 61, bonusPoints = 12),

        // Bundle Packs
        OfferItem("bnd_1gb_55m_50s", OfferCategory.BUNDLE, "1 GB", 1024.0, 55, 50, 7, "7 DAY", 52, bonusPoints = 11),
        OfferItem("bnd_1_2gb_150m_120s", OfferCategory.BUNDLE, "1.20 GB", 1228.8, 150, 120, 30, "30 DAY", 106, bonusPoints = 22),
        OfferItem("bnd_2gb_350m_20s", OfferCategory.BUNDLE, "2 GB", 2048.0, 350, 20, 30, "30 DAY", 234, bonusPoints = 47),
        OfferItem("bnd_5gb_250m_300s", OfferCategory.BUNDLE, "5 GB", 5120.0, 250, 300, 30, "30 DAY", 208, bonusPoints = 42),
        OfferItem("bnd_5gb_470m", OfferCategory.BUNDLE, "5 GB", 5120.0, 470, 0, 30, "30 DAY", 302, bonusPoints = 60),
        OfferItem("bnd_5gb_450m_50s", OfferCategory.BUNDLE, "5 GB", 5120.0, 450, 50, 30, "30 DAY", 311, bonusPoints = 62),
        OfferItem("bnd_10gb_350m_100s", OfferCategory.BUNDLE, "10 GB", 10240.0, 350, 100, 30, "30 DAY", 312, bonusPoints = 62),
        OfferItem("bnd_25gb_600m_100s", OfferCategory.BUNDLE, "25 GB", 25600.0, 600, 100, 30, "30 DAY", 468, bonusPoints = 94),
        OfferItem("bnd_40gb_800m_200s", OfferCategory.BUNDLE, "40 GB", 40960.0, 800, 200, 30, "30 DAY", 573, bonusPoints = 115),
        OfferItem("bnd_40gb_900m_100s", OfferCategory.BUNDLE, "40 GB", 40960.0, 900, 100, 30, "30 DAY", 624, bonusPoints = 125),

        // Free Offers (TelePoints Redemption)
        OfferItem("free_4gb_7d", OfferCategory.FREE, "4 GB", 4096.0, 0, 0, 7, "7 DAY", 0, pointsCost = 2500),
        OfferItem("free_1gb_3d", OfferCategory.FREE, "1 GB", 1024.0, 0, 0, 3, "3 DAY", 0, pointsCost = 750),
        OfferItem("free_50m_3d", OfferCategory.FREE, "0 GB", 0.0, 50, 0, 3, "3 DAY", 0, pointsCost = 500),
        OfferItem("free_100s_7d", OfferCategory.FREE, "0 GB", 0.0, 0, 100, 7, "7 DAY", 0, pointsCost = 250)
    )

    val genZOffers: List<OfferItem> = listOf(
        OfferItem("genz_25gb_unl", OfferCategory.INTERNET, "25 GB", 25600.0, 0, 0, 0, "UNLIMITED", 282, bonusPoints = 56, isFeatured = true),
        OfferItem("genz_24m_10s_365d", OfferCategory.BUNDLE, "0 GB", 0.0, 24, 10, 365, "365 DAY", 18, bonusPoints = 4),
        OfferItem("genz_2gb_7d", OfferCategory.INTERNET, "2 GB", 2048.0, 0, 0, 7, "7 DAY", 17, bonusPoints = 4),
        OfferItem("genz_1gb_30d", OfferCategory.INTERNET, "1 GB", 1024.0, 0, 0, 30, "30 DAY", 21, bonusPoints = 5),
        OfferItem("genz_5gb_7d", OfferCategory.INTERNET, "5 GB", 5120.0, 0, 0, 7, "7 DAY", 47, bonusPoints = 10),
        OfferItem("genz_10gb_7d", OfferCategory.INTERNET, "10 GB", 10240.0, 0, 0, 7, "7 DAY", 71, bonusPoints = 15)
    )

    val jobOrganizations: List<JobOrganization> = listOf(
        JobOrganization(
            "ccffd",
            "Office of the Chief Conservator of Forests (CCFFD)",
            "CCFFD",
            "Government",
            5,
            "Deadline Today",
            listOf("Forest Guard", "Junior Wildlife Scout", "Office Assistant Cum Computer Typist", "Field Surveyor", "Driver")
        ),
        JobOrganization(
            "zpngn",
            "Zila Parishad, Naogaon (ZPNGN)",
            "ZPNGN",
            "Government",
            2,
            "Expires in 3 days",
            listOf("Sub-Assistant Engineer", "Accounts Assistant")
        ),
        JobOrganization(
            "dcsylhet",
            "DC Office SYLHET (DCSYLHET)",
            "DCSYLHET",
            "Government",
            2,
            "Posted Today",
            listOf("Certificate Assistant", "Nazir Cum Cashier")
        ),
        JobOrganization(
            "dcjashore",
            "DC Office Jashore (DCJSH)",
            "DCJSH",
            "Government",
            6,
            "Expires in 3 days",
            listOf("Union Parishad Secretary", "Bench Clerk", "Office Support Staff")
        ),
        JobOrganization(
            "bpdb",
            "Bangladesh Power Development Board (BPDB)",
            "BPDB",
            "Government",
            14,
            "Open",
            listOf("Assistant Engineer (Electrical)", "Sub-Assistant Engineer", "Chemist")
        ),
        JobOrganization(
            "dghs",
            "Directorate General of Health Services (DGHS)",
            "DGHS",
            "Government",
            28,
            "Open",
            listOf("Medical Technologist (Lab)", "Pharmacist", "Health Assistant")
        )
    )

    val serviceLocations: List<ServiceLocation> = listOf(
        ServiceLocation("loc_1", "Teletalk Head Office Care", "Dhaka", "Rajuk Commercial Complex, Gulshan-1, Dhaka 1212", "9:00 AM – 6:00 PM", "121", "Customer Care"),
        ServiceLocation("loc_2", "Teletalk Customer Care Jashore", "Jashore", "M.K. Road, Chourasta, Jashore 7400", "9:30 AM – 5:30 PM", "01550157750", "Customer Care"),
        ServiceLocation("loc_3", "Teletalk Care Center Chattogram", "Chattogram", "Agrabad Commercial Area, Chattogram 4100", "9:00 AM – 6:00 PM", "01550157751", "Customer Care"),
        ServiceLocation("loc_4", "Teletalk Retail Point Mirpur-10", "Dhaka", "Plot 12, Section 10 Circle, Mirpur, Dhaka", "10:00 AM – 8:00 PM", "01550157752", "Retail"),
        ServiceLocation("loc_5", "Teletalk Retail Hub Sylhet", "Sylhet", "Zindabazar Point, Sylhet 3100", "10:00 AM – 8:00 PM", "01550157753", "Retail"),
        ServiceLocation("loc_6", "Teletalk Retail & SIM Center Rajshahi", "Rajshahi", "Shaheb Bazar Zero Point, Rajshahi", "10:00 AM – 7:30 PM", "01550157754", "Retail")
    )

    val emergencyServices: List<EmergencyServiceItem> = listOf(
        EmergencyServiceItem("em_999", "National Emergency Service", "Police, Fire Service & Ambulance (24/7 Toll-Free)", "999"),
        EmergencyServiceItem("em_121", "Teletalk Customer Care", "SIM, Balance, Offers & Network Support", "121"),
        EmergencyServiceItem("em_333", "National Info Helpline", "Government Services & Public Information", "333"),
        EmergencyServiceItem("em_16263", "Shastho Batayon (Health)", "24/7 Medical Advice & Ambulance", "16263"),
        EmergencyServiceItem("em_109", "Women & Children Helpline", "Emergency Prevention of Violence", "109"),
        EmergencyServiceItem("em_106", "Anti-Corruption Commission", "Report Corruption Toll-Free", "106")
    )

    val weatherForecast: List<WeatherForecastItem> = listOf(
        WeatherForecastItem("Today", "Partly Cloudy", "24° / 14°C", "10%"),
        WeatherForecastItem("Thu", "Sunny & Clear", "25° / 13°C", "0%"),
        WeatherForecastItem("Fri", "Light Breeze", "24° / 13°C", "5%"),
        WeatherForecastItem("Sat", "Sunny", "26° / 14°C", "0%"),
        WeatherForecastItem("Sun", "Scattered Clouds", "23° / 15°C", "20%")
    )

    val digitalServices: List<DigitalServiceItem> = listOf(
        DigitalServiceItem("ds_alljobs", "Alljobs by Teletalk", "Official Bangladesh government job application portal", "https://alljobs.teletalk.com.bd"),
        DigitalServiceItem("ds_portal", "Teletalk Official Portal", "Packages, tariffs, Gen Z & SIM registration guides", "https://www.teletalk.com.bd"),
        DigitalServiceItem("ds_recharge", "Online e-Recharge Portal", "Official Teletalk online recharge portal", "https://www.teletalk.com.bd/en/packages"),
        DigitalServiceItem("ds_edu", "Education Board Results", "Official SSC, HSC & admission result portal", "https://www.educationboardresults.gov.bd"),
        DigitalServiceItem("ds_mygov", "myGov Bangladesh", "Unified digital public services portal", "https://www.mygov.bd")
    )
}
