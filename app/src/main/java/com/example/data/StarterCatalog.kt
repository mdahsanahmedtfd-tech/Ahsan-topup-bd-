package com.example.data

object StarterCatalog {

    val categories: List<StoreCategory> = PackageCategory.entries.mapIndexed { idx, cat ->
        StoreCategory(
            id = cat.name,
            title = cat.title,
            bannerLabel = cat.bannerLabelBn,
            subtitleTag = cat.subtitleTag,
            deliveryBadge = cat.deliveryBadgeBn,
            serverType = cat.serverType,
            imageUrl = null,
            active = true,
            sortOrder = (idx + 1).toLong()
        )
    }

    private fun pkg(
        id: String,
        title: String,
        category: PackageCategory,
        diamonds: Long,
        priceBdt: Long,
        sortOrder: Long,
        bonusLabel: String? = null,
        desc: String = "AHSAN TOPUP BD থেকে ১০ সেকেন্ডে দ্রুত ডেলিভারি।"
    ) = TopUpPackage(
        id = id,
        title = title,
        category = category.name,
        diamondsCount = diamonds,
        bonusLabel = bonusLabel,
        priceBdt = priceBdt,
        active = true,
        sortOrder = sortOrder,
        description = desc
    )

    val packages: List<TopUpPackage> = listOf(
        // 1. Free Fire (BD SERVER)
        pkg("pkg_bd_25", "25 Diamond", PackageCategory.FF_BD_SERVER, 25, 20, 1),
        pkg("pkg_bd_50", "50 Diamond", PackageCategory.FF_BD_SERVER, 50, 36, 2),
        pkg("pkg_bd_weekly_lite", "Weekly Lite", PackageCategory.FF_BD_SERVER, 90, 40, 3),
        pkg("pkg_bd_100", "100 Diamond", PackageCategory.FF_BD_SERVER, 100, 72, 4),
        pkg("pkg_bd_115", "115 Diamond", PackageCategory.FF_BD_SERVER, 115, 78, 5, "Popular"),
        pkg("pkg_bd_240", "240 Diamond", PackageCategory.FF_BD_SERVER, 240, 158, 6),
        pkg("pkg_bd_355", "355 Diamond", PackageCategory.FF_BD_SERVER, 355, 235, 7),
        pkg("pkg_bd_480", "480 Diamond", PackageCategory.FF_BD_SERVER, 480, 315, 8),
        pkg("pkg_bd_505", "505 Diamond", PackageCategory.FF_BD_SERVER, 505, 340, 9),
        pkg("pkg_bd_610", "610 Diamond", PackageCategory.FF_BD_SERVER, 610, 400, 10, "Best Value"),
        pkg("pkg_bd_725", "725 Diamond", PackageCategory.FF_BD_SERVER, 725, 480, 11),
        pkg("pkg_bd_850", "850 Diamond", PackageCategory.FF_BD_SERVER, 850, 555, 12),
        pkg("pkg_bd_1015", "1015 Diamond", PackageCategory.FF_BD_SERVER, 1015, 680, 13),
        pkg("pkg_bd_1090", "1090 Diamond", PackageCategory.FF_BD_SERVER, 1090, 715, 14),
        pkg("pkg_bd_1240", "1240 Diamond", PackageCategory.FF_BD_SERVER, 1240, 800, 15),
        pkg("pkg_bd_1480", "1480 Diamond", PackageCategory.FF_BD_SERVER, 1480, 960, 16),
        pkg("pkg_bd_1595", "1595 Diamond", PackageCategory.FF_BD_SERVER, 1595, 1035, 17),
        pkg("pkg_bd_1850", "1850 Diamond", PackageCategory.FF_BD_SERVER, 1850, 1200, 18),
        pkg("pkg_bd_2090", "2090 Diamond", PackageCategory.FF_BD_SERVER, 2090, 1355, 19),
        pkg("pkg_bd_2530", "2530 Diamond", PackageCategory.FF_BD_SERVER, 2530, 1595, 20),
        pkg("pkg_bd_5060", "5060 Diamond", PackageCategory.FF_BD_SERVER, 5060, 3185, 21),
        pkg("pkg_bd_10120", "10120 Diamond", PackageCategory.FF_BD_SERVER, 10120, 6360, 22),
        pkg("pkg_bd_weekly", "Weekly", PackageCategory.FF_BD_SERVER, 450, 158, 23),
        pkg("pkg_bd_2x_weekly", "2x Weekly", PackageCategory.FF_BD_SERVER, 900, 315, 24),
        pkg("pkg_bd_3x_weekly", "3x Weekly", PackageCategory.FF_BD_SERVER, 1350, 474, 25),
        pkg("pkg_bd_4x_weekly", "4x Weekly", PackageCategory.FF_BD_SERVER, 1800, 630, 26),
        pkg("pkg_bd_monthly", "Monthly", PackageCategory.FF_BD_SERVER, 2600, 790, 27),
        pkg("pkg_bd_weekly_monthly", "Weekly+Monthly", PackageCategory.FF_BD_SERVER, 3050, 945, 28),

        // 2. Free Fire Membership
        pkg("pkg_mem_weekly_lite", "Weekly Lite", PackageCategory.FF_MEMBERSHIP, 90, 40, 101),
        pkg("pkg_mem_weekly", "Weekly", PackageCategory.FF_MEMBERSHIP, 450, 158, 102, "7 Days"),
        pkg("pkg_mem_2x_weekly", "2x Weekly", PackageCategory.FF_MEMBERSHIP, 900, 315, 103),
        pkg("pkg_mem_3x_weekly", "3x Weekly", PackageCategory.FF_MEMBERSHIP, 1350, 474, 104),
        pkg("pkg_mem_4x_weekly", "4x Weekly", PackageCategory.FF_MEMBERSHIP, 1800, 630, 105),
        pkg("pkg_mem_monthly", "Monthly", PackageCategory.FF_MEMBERSHIP, 2600, 790, 106, "30 Days"),
        pkg("pkg_mem_weekly_monthly", "Weekly+Monthly", PackageCategory.FF_MEMBERSHIP, 3050, 945, 107),

        // 3. Weekly Lite Membership
        pkg("pkg_wl_1x", "Weekly Lite (1x)", PackageCategory.FF_WEEKLY_LITE, 90, 40, 201),
        pkg("pkg_wl_2x", "Weekly Lite (2x)", PackageCategory.FF_WEEKLY_LITE, 180, 80, 202),
        pkg("pkg_wl_3x", "Weekly Lite (3x)", PackageCategory.FF_WEEKLY_LITE, 270, 120, 203),
        pkg("pkg_wl_5x", "Weekly Lite (5x)", PackageCategory.FF_WEEKLY_LITE, 450, 195, 204),

        // 4. Free Fire Level Up Pass BD
        pkg("pkg_lvl_bd_full", "Full Level Up Pass BD", PackageCategory.LEVEL_UP_BD, 800, 190, 301, "800 Diamond"),
        pkg("pkg_lvl_bd_lv6", "Level 6 Pass", PackageCategory.LEVEL_UP_BD, 120, 45, 302),
        pkg("pkg_lvl_bd_lv10", "Level 10 Pass", PackageCategory.LEVEL_UP_BD, 200, 70, 303),
        pkg("pkg_lvl_bd_lv20", "Level 20 Pass", PackageCategory.LEVEL_UP_BD, 200, 70, 304),
        pkg("pkg_lvl_bd_lv30", "Level 30 Pass", PackageCategory.LEVEL_UP_BD, 280, 95, 305),

        // 5. Free Fire Indonesia
        pkg("pkg_id_70", "70 Diamond (ID)", PackageCategory.ID_SERVER_TOPUP, 70, 65, 401),
        pkg("pkg_id_140", "140 Diamond (ID)", PackageCategory.ID_SERVER_TOPUP, 140, 125, 402),
        pkg("pkg_id_355", "355 Diamond (ID)", PackageCategory.ID_SERVER_TOPUP, 355, 295, 403),
        pkg("pkg_id_720", "720 Diamond (ID)", PackageCategory.ID_SERVER_TOPUP, 720, 585, 404),
        pkg("pkg_id_1450", "1450 Diamond (ID)", PackageCategory.ID_SERVER_TOPUP, 1450, 1160, 405),
        pkg("pkg_id_weekly", "Weekly Pass (ID)", PackageCategory.ID_SERVER_TOPUP, 450, 170, 406),
        pkg("pkg_id_monthly", "Monthly Pass (ID)", PackageCategory.ID_SERVER_TOPUP, 2600, 820, 407),

        // 6. Level Up Pass Indonesia
        pkg("pkg_id_lvl_full", "Level Up Pass (ID)", PackageCategory.ID_LEVEL_UP, 800, 210, 501, "Indonesia Server"),
        pkg("pkg_id_lvl_combo", "Indo Level Up + 70 Diamond", PackageCategory.ID_LEVEL_UP, 870, 270, 502)
    )
}
