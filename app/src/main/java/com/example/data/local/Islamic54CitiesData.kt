package com.example.data.local

data class CityCoordEntry(
    val nameAr: String,
    val nameEn: String,
    val lat: Double,
    val lng: Double
)

object Islamic54CitiesData {

    val islamicCountryIds: Set<String> = linkedSetOf(
        // Asia (27)
        "sa", "ae", "qa", "kw", "bh", "om", "ye", "jo", "ps", "lb", "sy", "iq",
        "tr", "ir", "af", "pk", "bd", "mv", "kz", "uz", "tm", "kg", "tj", "az",
        "my", "id", "bn",
        // Africa (24)
        "eg", "sd", "ly", "tn", "dz", "ma", "mr", "so", "dj", "km", "ng", "ne",
        "td", "ml", "sn", "gm", "gw", "gn", "sl", "ci", "bf", "cm", "ug", "ga",
        // Europe (3)
        "ba", "al", "xk"
    )

    val citiesByCountryId: Map<String, List<CityCoordEntry>> = mapOf(
        "sa" to listOf(
            CityCoordEntry("الرياض", "Riyadh", 24.7136, 46.6753),
            CityCoordEntry("مكة المكرمة", "Makkah", 21.3891, 39.8579),
            CityCoordEntry("المدينة المنورة", "Madinah", 24.5247, 39.5692),
            CityCoordEntry("جدة", "Jeddah", 21.4858, 39.1925),
            CityCoordEntry("الدمام", "Dammam", 26.4207, 50.0888),
            CityCoordEntry("الخبر", "Khobar", 26.2172, 50.1971),
            CityCoordEntry("الأحساء", "Al-Ahsa", 25.3800, 49.5888),
            CityCoordEntry("الجبيل", "Jubail", 27.0174, 49.6225),
            CityCoordEntry("الطائف", "Taif", 21.2703, 40.4158),
            CityCoordEntry("تبوك", "Tabuk", 28.3835, 36.5662),
            CityCoordEntry("أبها", "Abha", 18.2164, 42.5053),
            CityCoordEntry("خميس مشيط", "Khamis Mushait", 18.3093, 42.7662),
            CityCoordEntry("بريدة", "Buraidah", 26.3260, 43.9750),
            CityCoordEntry("عنيزة", "Unaizah", 26.0840, 43.9935),
            CityCoordEntry("حائل", "Hail", 27.5114, 41.7208),
            CityCoordEntry("نجران", "Najran", 17.5656, 44.2289),
            CityCoordEntry("جازان", "Jazan", 16.8894, 42.5706),
            CityCoordEntry("ينبع", "Yanbu", 24.0232, 38.1900),
            CityCoordEntry("الباحة", "Al-Baha", 20.0129, 41.4677),
            CityCoordEntry("سكاكا", "Sakaka", 29.9697, 40.2064),
            CityCoordEntry("عرعر", "Arar", 30.9753, 41.0381)
        ),
        "ae" to listOf(
            CityCoordEntry("أبوظبي", "Abu Dhabi", 24.4539, 54.3773),
            CityCoordEntry("دبي", "Dubai", 25.2048, 55.2708),
            CityCoordEntry("الشارقة", "Sharjah", 25.3463, 55.4209),
            CityCoordEntry("العين", "Al Ain", 24.1302, 55.8023),
            CityCoordEntry("عجمان", "Ajman", 25.4052, 55.5136),
            CityCoordEntry("رأس الخيمة", "Ras Al Khaimah", 25.7895, 55.9432),
            CityCoordEntry("الفجيرة", "Fujairah", 25.1288, 56.3265),
            CityCoordEntry("أم القيوين", "Umm Al Quwain", 25.5647, 55.5552),
            CityCoordEntry("خورفكان", "Khor Fakkan", 25.3313, 56.3420)
        ),
        "qa" to listOf(
            CityCoordEntry("الدوحة", "Doha", 25.2854, 51.5310),
            CityCoordEntry("الريان", "Al Rayyan", 25.2919, 51.4244),
            CityCoordEntry("الوكرة", "Al Wakrah", 25.1715, 51.6034),
            CityCoordEntry("الخور", "Al Khor", 25.6804, 51.4969),
            CityCoordEntry("الشحانية", "Al Shahaniya", 25.3708, 51.2226),
            CityCoordEntry("مسيعيد", "Mesaieed", 24.9912, 51.5504),
            CityCoordEntry("دخان", "Dukhan", 25.4241, 50.7850),
            CityCoordEntry("الشمال", "Madinat ash Shamal", 26.1293, 51.2009)
        ),
        "kw" to listOf(
            CityCoordEntry("مدينة الكويت", "Kuwait City", 29.3759, 47.9774),
            CityCoordEntry("حولي", "Hawalli", 29.3328, 48.0286),
            CityCoordEntry("السالمية", "Salmiya", 29.3339, 48.0761),
            CityCoordEntry("الفروانية", "Farwaniya", 29.2775, 47.9586),
            CityCoordEntry("الأحمدي", "Ahmadi", 29.0769, 48.0839),
            CityCoordEntry("الجهراء", "Jahra", 29.3375, 47.6581),
            CityCoordEntry("مبارك الكبير", "Mubarak Al-Kabeer", 29.2058, 48.0828),
            CityCoordEntry("الفحيحيل", "Fahaheel", 29.0825, 48.1303)
        ),
        "bh" to listOf(
            CityCoordEntry("المنامة", "Manama", 26.2285, 50.5860),
            CityCoordEntry("المحرق", "Muharraq", 26.2572, 50.6119),
            CityCoordEntry("الرفاع", "Riffa", 26.1300, 50.5550),
            CityCoordEntry("مدينة حمد", "Hamad Town", 26.1153, 50.5069),
            CityCoordEntry("مدينة عيسى", "Isa Town", 26.1736, 50.5478),
            CityCoordEntry("سترة", "Sitra", 26.1547, 50.6206),
            CityCoordEntry("الحد", "Hidd", 26.2456, 50.6542),
            CityCoordEntry("عوالي", "Awali", 26.0853, 50.5503)
        ),
        "om" to listOf(
            CityCoordEntry("مسقط", "Muscat", 23.5880, 58.3829),
            CityCoordEntry("صلالة", "Salalah", 17.0151, 54.0924),
            CityCoordEntry("صحار", "Sohar", 24.3461, 56.7075),
            CityCoordEntry("نزوى", "Nizwa", 22.9333, 57.5333),
            CityCoordEntry("صور", "Sur", 22.5667, 59.5289),
            CityCoordEntry("عبري", "Ibri", 23.2257, 56.5157),
            CityCoordEntry("البريمي", "Buraimi", 24.2509, 55.7931),
            CityCoordEntry("الرستاق", "Rustaq", 23.3908, 57.4244),
            CityCoordEntry("خصب", "Khasab", 26.1799, 56.2477)
        ),
        "ye" to listOf(
            CityCoordEntry("صنعاء", "Sanaa", 15.3694, 44.1910),
            CityCoordEntry("عدن", "Aden", 12.7855, 45.0187),
            CityCoordEntry("تعز", "Taiz", 13.5795, 44.0209),
            CityCoordEntry("الحديدة", "Hudaydah", 14.7978, 42.9545),
            CityCoordEntry("المكلا", "Mukalla", 14.5425, 49.1242),
            CityCoordEntry("إب", "Ibb", 13.9667, 44.1833),
            CityCoordEntry("ذمار", "Dhamar", 14.5426, 44.4051),
            CityCoordEntry("مأرب", "Marib", 15.4622, 45.3258),
            CityCoordEntry("سيئون", "Seiyun", 15.9433, 48.7872)
        ),
        "jo" to listOf(
            CityCoordEntry("عمّان", "Amman", 31.9454, 35.9284),
            CityCoordEntry("إربد", "Irbid", 32.5568, 35.8469),
            CityCoordEntry("الزرقاء", "Zarqa", 32.0728, 36.0880),
            CityCoordEntry("العقبة", "Aqaba", 29.5321, 35.0063),
            CityCoordEntry("السلط", "Salt", 32.0392, 35.7272),
            CityCoordEntry("مأدبا", "Madaba", 31.7160, 35.7939),
            CityCoordEntry("الكرك", "Karak", 31.1853, 35.7048),
            CityCoordEntry("جرش", "Jerash", 32.2747, 35.8961),
            CityCoordEntry("معان", "Ma'an", 30.1927, 35.7342)
        ),
        "ps" to listOf(
            CityCoordEntry("القدس الشريف", "Jerusalem", 31.7683, 35.2137),
            CityCoordEntry("غزة", "Gaza", 31.5017, 34.4668),
            CityCoordEntry("الخليل", "Hebron", 31.5326, 35.0998),
            CityCoordEntry("نابلس", "Nablus", 32.2211, 35.2544),
            CityCoordEntry("رام الله", "Ramallah", 31.9038, 35.2034),
            CityCoordEntry("بيت لحم", "Bethlehem", 31.7054, 35.2024),
            CityCoordEntry("جنين", "Jenin", 32.4607, 35.2974),
            CityCoordEntry("طولكرم", "Tulkarm", 32.3104, 35.0286),
            CityCoordEntry("أريحا", "Jericho", 31.8667, 35.4500),
            CityCoordEntry("خان يونس", "Khan Yunis", 31.3462, 34.3063),
            CityCoordEntry("رفح", "Rafah", 31.2969, 34.2435)
        ),
        "lb" to listOf(
            CityCoordEntry("بيروت", "Beirut", 33.8938, 35.5018),
            CityCoordEntry("طرابلس", "Tripoli", 34.4333, 35.8333),
            CityCoordEntry("صيدا", "Sidon", 33.5572, 35.3729),
            CityCoordEntry("صور", "Tyre", 33.2705, 35.2038),
            CityCoordEntry("زحلة", "Zahle", 33.8463, 35.9020),
            CityCoordEntry("بعلبك", "Baalbek", 34.0058, 36.2181),
            CityCoordEntry("جبيل", "Byblos", 34.1230, 35.6519),
            CityCoordEntry("النبطية", "Nabatieh", 33.3779, 35.4836)
        ),
        "sy" to listOf(
            CityCoordEntry("دمشق", "Damascus", 33.5138, 36.2765),
            CityCoordEntry("حلب", "Aleppo", 36.2021, 37.1343),
            CityCoordEntry("حمص", "Homs", 34.7324, 36.7137),
            CityCoordEntry("حماة", "Hama", 35.1318, 36.7578),
            CityCoordEntry("اللاذقية", "Latakia", 35.5317, 35.7918),
            CityCoordEntry("طرطوس", "Tartus", 34.8890, 35.8866),
            CityCoordEntry("دير الزور", "Deir ez-Zor", 35.3359, 40.1408),
            CityCoordEntry("الرقة", "Raqqa", 35.9594, 39.0094),
            CityCoordEntry("درعا", "Daraa", 32.6189, 36.1021),
            CityCoordEntry("إدلب", "Idlib", 35.9306, 36.6339)
        ),
        "iq" to listOf(
            CityCoordEntry("بغداد", "Baghdad", 33.3152, 44.3661),
            CityCoordEntry("البصرة", "Basra", 30.5085, 47.7804),
            CityCoordEntry("الموصل", "Mosul", 36.3350, 43.1189),
            CityCoordEntry("أربيل", "Erbil", 36.1901, 43.9930),
            CityCoordEntry("النجف", "Najaf", 32.0000, 44.3333),
            CityCoordEntry("كربلاء", "Karbala", 32.6160, 44.0249),
            CityCoordEntry("السليمانية", "Sulaymaniyah", 35.5613, 45.4309),
            CityCoordEntry("كركوك", "Kirkuk", 35.4681, 44.3922),
            CityCoordEntry("الفلوجة", "Fallujah", 33.3491, 43.7859),
            CityCoordEntry("الحلة", "Hillah", 32.4637, 44.4196),
            CityCoordEntry("الناصرية", "Nasiriyah", 31.0439, 46.2573)
        ),
        "tr" to listOf(
            CityCoordEntry("أنقرة", "Ankara", 39.9334, 32.8597),
            CityCoordEntry("إسطنبول", "Istanbul", 41.0082, 28.9784),
            CityCoordEntry("إزمير", "Izmir", 38.4237, 27.1428),
            CityCoordEntry("بورصة", "Bursa", 40.1885, 29.0610),
            CityCoordEntry("أنطاليا", "Antalya", 36.8969, 30.7133),
            CityCoordEntry("قونية", "Konya", 37.8746, 32.4932),
            CityCoordEntry("غازي عنتاب", "Gaziantep", 37.0662, 37.3833),
            CityCoordEntry("طرابزون", "Trabzon", 41.0027, 39.7168),
            CityCoordEntry("أضنة", "Adana", 37.0000, 35.3213),
            CityCoordEntry("شانلي أورفا", "Sanliurfa", 37.1674, 38.7955)
        ),
        "ir" to listOf(
            CityCoordEntry("طهران", "Tehran", 35.6892, 51.3890),
            CityCoordEntry("مشهد", "Mashhad", 36.2605, 59.6168),
            CityCoordEntry("أصفهان", "Isfahan", 32.6539, 51.6660),
            CityCoordEntry("شيراز", "Shiraz", 29.5926, 52.5836),
            CityCoordEntry("تبريز", "Tabriz", 38.0962, 46.2738),
            CityCoordEntry("الأهواز", "Ahvaz", 31.3183, 48.6706),
            CityCoordEntry("قم", "Qom", 34.6416, 50.8746),
            CityCoordEntry("كرمانشاه", "Kermanshah", 34.3142, 47.0650)
        ),
        "af" to listOf(
            CityCoordEntry("كابل", "Kabul", 34.5553, 69.2075),
            CityCoordEntry("قندهار", "Kandahar", 31.6289, 65.7372),
            CityCoordEntry("هرات", "Herat", 34.3529, 62.2040),
            CityCoordEntry("مزار شريف", "Mazar-i-Sharif", 36.7090, 67.1109),
            CityCoordEntry("جلال آباد", "Jalalabad", 34.4265, 70.4515),
            CityCoordEntry("قندوز", "Kunduz", 36.7286, 68.8681),
            CityCoordEntry("غزنة", "Ghazni", 33.5451, 68.4174),
            CityCoordEntry("باميان", "Bamyan", 34.8100, 67.8212)
        ),
        "pk" to listOf(
            CityCoordEntry("إسلام آباد", "Islamabad", 33.6844, 73.0479),
            CityCoordEntry("كراتشي", "Karachi", 24.8607, 67.0011),
            CityCoordEntry("لاهور", "Lahore", 31.5204, 74.3587),
            CityCoordEntry("راولبندي", "Rawalpindi", 33.5651, 73.0169),
            CityCoordEntry("فيصل آباد", "Faisalabad", 31.4504, 73.1350),
            CityCoordEntry("ملتان", "Multan", 30.1575, 71.5249),
            CityCoordEntry("بيشاور", "Peshawar", 34.0151, 71.5249),
            CityCoordEntry("كويتا", "Quetta", 30.1798, 66.9750),
            CityCoordEntry("سيالكوت", "Sialkot", 32.4945, 74.5229)
        ),
        "bd" to listOf(
            CityCoordEntry("دكا", "Dhaka", 23.8103, 90.4125),
            CityCoordEntry("شيتاغونغ", "Chittagong", 22.3569, 91.7832),
            CityCoordEntry("خولنا", "Khulna", 22.8456, 89.5403),
            CityCoordEntry("راجشاهي", "Rajshahi", 24.3745, 88.6042),
            CityCoordEntry("سيلهت", "Sylhet", 24.8949, 91.8687),
            CityCoordEntry("كوميلا", "Comilla", 23.4607, 91.1809),
            CityCoordEntry("رانغبور", "Rangpur", 25.7439, 89.2752),
            CityCoordEntry("باريسال", "Barisal", 22.7010, 90.3535)
        ),
        "mv" to listOf(
            CityCoordEntry("ماليه", "Male", 4.1755, 73.5093),
            CityCoordEntry("أدو سيتي", "Addu City", -0.6300, 73.1586),
            CityCoordEntry("فوملك", "Fuvahmulah", -0.2988, 73.4240),
            CityCoordEntry("كولهودوفوشي", "Kulhudhuffushi", 6.6221, 73.0700),
            CityCoordEntry("تينادو", "Thinadhoo", 0.5306, 72.9997),
            CityCoordEntry("نايفارو", "Naifaru", 5.4444, 73.3657),
            CityCoordEntry("هولوماليه", "Hulhumale", 4.2129, 73.5400)
        ),
        "kz" to listOf(
            CityCoordEntry("أستانا", "Astana", 51.1694, 71.4491),
            CityCoordEntry("ألماتي", "Almaty", 43.2220, 76.8512),
            CityCoordEntry("شيمكنت", "Shymkent", 42.3417, 69.5901),
            CityCoordEntry("كاراغاندا", "Karaganda", 49.8047, 73.1094),
            CityCoordEntry("أكتوبي", "Aktobe", 50.2839, 57.1670),
            CityCoordEntry("تركستان", "Turkistan", 43.2973, 68.2518),
            CityCoordEntry("أتيراو", "Atyrau", 47.1164, 51.8833),
            CityCoordEntry("بافلودار", "Pavlodar", 52.2873, 76.9674)
        ),
        "uz" to listOf(
            CityCoordEntry("طشقند", "Tashkent", 41.2995, 69.2401),
            CityCoordEntry("سمرقند", "Samarkand", 39.6542, 66.9597),
            CityCoordEntry("بخارى", "Bukhara", 39.7747, 64.4286),
            CityCoordEntry("نمنكان", "Namangan", 41.0011, 71.6683),
            CityCoordEntry("أنديجان", "Andijan", 40.7821, 72.3442),
            CityCoordEntry("فرغانة", "Fergana", 40.3842, 71.7843),
            CityCoordEntry("خيوة", "Khiva", 41.3775, 60.3619),
            CityCoordEntry("ترمذ", "Termez", 37.2242, 67.2783)
        ),
        "tm" to listOf(
            CityCoordEntry("عشق آباد", "Ashgabat", 37.9601, 58.3261),
            CityCoordEntry("تركمن أباد", "Turkmenabat", 39.0733, 63.5786),
            CityCoordEntry("داشوغوز", "Dashoguz", 41.8363, 59.9666),
            CityCoordEntry("ماري (مرو)", "Mary", 37.5938, 61.8303),
            CityCoordEntry("تركمانباشي", "Turkmenbashi", 40.0222, 52.9552),
            CityCoordEntry("بلقان أباد", "Balkanabat", 39.5108, 54.3671),
            CityCoordEntry("أركاداغ", "Arkadag", 38.0600, 58.0700)
        ),
        "kg" to listOf(
            CityCoordEntry("بشكيك", "Bishkek", 42.8746, 74.5698),
            CityCoordEntry("أوش", "Osh", 40.5140, 72.8161),
            CityCoordEntry("جلال آباد", "Jalal-Abad", 40.9333, 73.0000),
            CityCoordEntry("كاراكول", "Karakol", 42.4907, 78.3936),
            CityCoordEntry("توكموك", "Tokmok", 42.8419, 75.3015),
            CityCoordEntry("أوزغين", "Uzgen", 40.7699, 73.3007),
            CityCoordEntry("نارين", "Naryn", 41.4287, 75.9911)
        ),
        "tj" to listOf(
            CityCoordEntry("دوشنبه", "Dushanbe", 38.5598, 68.7870),
            CityCoordEntry("خوجند", "Khujand", 40.2826, 69.6222),
            CityCoordEntry("بختار", "Bokhtar", 37.8364, 68.7803),
            CityCoordEntry("كولاب", "Kulob", 37.9146, 69.7845),
            CityCoordEntry("إسترافشان", "Istaravshan", 39.9142, 69.0033),
            CityCoordEntry("تورسونزودا", "Tursunzoda", 38.5127, 68.2316),
            CityCoordEntry("بنجكنت", "Panjakent", 39.4952, 67.6093)
        ),
        "az" to listOf(
            CityCoordEntry("باكو", "Baku", 40.4093, 49.8671),
            CityCoordEntry("كنجه", "Ganja", 40.6828, 46.3606),
            CityCoordEntry("سومقاييت", "Sumqayit", 40.5855, 49.6317),
            CityCoordEntry("لنكران", "Lankaran", 38.7529, 48.8511),
            CityCoordEntry("شكي", "Shaki", 41.1919, 47.1706),
            CityCoordEntry("نخجوان", "Nakhchivan", 39.2089, 45.4122),
            CityCoordEntry("شوشا", "Shusha", 39.7575, 46.7489),
            CityCoordEntry("قوبا", "Quba", 41.3611, 48.5134)
        ),
        "my" to listOf(
            CityCoordEntry("كوالالمبور", "Kuala Lumpur", 3.1390, 101.6869),
            CityCoordEntry("بوتراجايا", "Putrajaya", 2.9264, 101.6964),
            CityCoordEntry("جورج تاون (بينانغ)", "George Town", 5.4141, 100.3288),
            CityCoordEntry("جوهور بهرو", "Johor Bahru", 1.4927, 103.7414),
            CityCoordEntry("إيبوه", "Ipoh", 4.5975, 101.0901),
            CityCoordEntry("كوتشينغ", "Kuching", 1.5533, 110.3592),
            CityCoordEntry("كوتا كينابالو", "Kota Kinabalu", 5.9804, 116.0735),
            CityCoordEntry("ملقا", "Malacca", 2.1896, 102.2501),
            CityCoordEntry("كوتا بهارو", "Kota Bharu", 6.1254, 102.2381)
        ),
        "id" to listOf(
            CityCoordEntry("جاكرتا", "Jakarta", -6.2088, 106.8456),
            CityCoordEntry("سورابايا", "Surabaya", -7.2575, 112.7521),
            CityCoordEntry("باندونغ", "Bandung", -6.9175, 107.6191),
            CityCoordEntry("ميدان", "Medan", 3.5952, 98.6722),
            CityCoordEntry("سمارانغ", "Semarang", -6.9667, 110.4167),
            CityCoordEntry("ماكاسار", "Makassar", -5.1477, 119.4327),
            CityCoordEntry("باليمبانغ", "Palembang", -2.9761, 104.7754),
            CityCoordEntry("يوجياكارتا", "Yogyakarta", -7.7956, 110.3695),
            CityCoordEntry("باندا آتشيه", "Banda Aceh", 5.5483, 95.3238),
            CityCoordEntry("بالي (دينباسار)", "Denpasar", -8.6705, 115.2126)
        ),
        "bn" to listOf(
            CityCoordEntry("بندر سري بكاوان", "Bandar Seri Begawan", 4.9031, 114.9398),
            CityCoordEntry("كوالا بيلايت", "Kuala Belait", 4.5836, 114.2312),
            CityCoordEntry("سيريا", "Seria", 4.6064, 114.3248),
            CityCoordEntry("توتونغ", "Tutong", 4.8028, 114.6492),
            CityCoordEntry("بانغار", "Bangar", 4.7086, 115.0717),
            CityCoordEntry("جيرودونغ", "Jerudong", 4.9410, 114.8410),
            CityCoordEntry("مورا", "Muara", 5.0258, 115.0725)
        ),
        // Africa 24
        "eg" to listOf(
            CityCoordEntry("القاهرة", "Cairo", 30.0444, 31.2357),
            CityCoordEntry("الإسكندرية", "Alexandria", 31.2001, 29.9187),
            CityCoordEntry("الجيزة", "Giza", 30.0131, 31.2089),
            CityCoordEntry("المنصورة", "Mansoura", 31.0409, 31.3785),
            CityCoordEntry("طنطا", "Tanta", 30.7865, 31.0004),
            CityCoordEntry("الزقازيق", "Zagazig", 30.5877, 31.5020),
            CityCoordEntry("بورسعيد", "Port Said", 31.2653, 32.3019),
            CityCoordEntry("الإسماعيلية", "Ismailia", 30.5965, 32.2715),
            CityCoordEntry("السويس", "Suez", 29.9668, 32.5498),
            CityCoordEntry("الفيوم", "Faiyum", 29.3084, 30.8428),
            CityCoordEntry("المنيا", "Minya", 28.0871, 30.7618),
            CityCoordEntry("أسيوط", "Asyut", 27.1809, 31.1837),
            CityCoordEntry("سوهاج", "Sohag", 26.5591, 31.6957),
            CityCoordEntry("الأقصر", "Luxor", 25.6872, 32.6396),
            CityCoordEntry("أسوان", "Aswan", 24.0889, 32.8998),
            CityCoordEntry("شرم الشيخ", "Sharm El Sheikh", 27.9158, 34.3300),
            CityCoordEntry("الغردقة", "Hurghada", 27.2579, 33.8116),
            CityCoordEntry("مطروح", "Marsa Matruh", 31.3543, 27.2373)
        ),
        "sd" to listOf(
            CityCoordEntry("الخرطوم", "Khartoum", 15.5007, 32.5599),
            CityCoordEntry("أم درمان", "Omdurman", 15.6445, 32.4777),
            CityCoordEntry("بورتسودان", "Port Sudan", 19.6158, 37.2164),
            CityCoordEntry("ود مدني", "Wad Madani", 14.4012, 33.5199),
            CityCoordEntry("الأبيض", "El Obeid", 13.1842, 30.2167),
            CityCoordEntry("نيالا", "Nyala", 12.0489, 24.8807),
            CityCoordEntry("كسلا", "Kassala", 15.4510, 36.4000),
            CityCoordEntry("القضارف", "Gedaref", 14.0349, 35.3834),
            CityCoordEntry("عطبرة", "Atbara", 17.7022, 33.9864)
        ),
        "ly" to listOf(
            CityCoordEntry("طرابلس", "Tripoli", 32.8872, 13.1913),
            CityCoordEntry("بنغازي", "Benghazi", 32.1194, 20.0868),
            CityCoordEntry("مصراتة", "Misrata", 32.3754, 15.0925),
            CityCoordEntry("الزاوية", "Zawiya", 32.7522, 12.7278),
            CityCoordEntry("البيضاء", "Bayda", 32.7627, 21.7551),
            CityCoordEntry("طبرق", "Tobruk", 32.0836, 23.9764),
            CityCoordEntry("سبها", "Sabha", 27.0377, 14.4283),
            CityCoordEntry("درنة", "Derna", 32.7648, 22.6367),
            CityCoordEntry("سرت", "Sirte", 31.2089, 16.5887)
        ),
        "tn" to listOf(
            CityCoordEntry("تونس", "Tunis", 36.8065, 10.1815),
            CityCoordEntry("صفاقس", "Sfax", 34.7406, 10.7603),
            CityCoordEntry("سوسة", "Sousse", 35.8256, 10.6084),
            CityCoordEntry("القيروان", "Kairouan", 35.6781, 10.0963),
            CityCoordEntry("بنزرت", "Bizerte", 37.2744, 9.8739),
            CityCoordEntry("قابس", "Gabes", 33.8815, 10.0982),
            CityCoordEntry("نابل", "Nabeul", 36.4561, 10.7376),
            CityCoordEntry("المنستير", "Monastir", 35.7643, 10.8113),
            CityCoordEntry("قفصة", "Gafsa", 34.4250, 8.7842),
            CityCoordEntry("توزر", "Tozeur", 33.9197, 8.1335)
        ),
        "dz" to listOf(
            CityCoordEntry("الجزائر", "Algiers", 36.7538, 3.0588),
            CityCoordEntry("وهران", "Oran", 35.6971, -0.6308),
            CityCoordEntry("قسنطينة", "Constantine", 36.3650, 6.6147),
            CityCoordEntry("عنابة", "Annaba", 36.9000, 7.7667),
            CityCoordEntry("البليدة", "Blida", 36.4700, 2.8277),
            CityCoordEntry("باتنة", "Batna", 35.5560, 6.1741),
            CityCoordEntry("سطيف", "Setif", 36.1911, 5.4137),
            CityCoordEntry("تلمسان", "Tlemcen", 34.8783, -1.3150),
            CityCoordEntry("بجاية", "Bejaia", 36.7509, 5.0567),
            CityCoordEntry("بسكرة", "Biskra", 34.8504, 5.7280),
            CityCoordEntry("غرداية", "Ghardaia", 32.4909, 3.6735),
            CityCoordEntry("ورقلة", "Ouargla", 31.9493, 5.3250),
            CityCoordEntry("تمنراست", "Tamanrasset", 22.7850, 5.5228)
        ),
        "ma" to listOf(
            CityCoordEntry("الرباط", "Rabat", 34.0209, -6.8416),
            CityCoordEntry("الدار البيضاء", "Casablanca", 33.5731, -7.5898),
            CityCoordEntry("فاس", "Fez", 34.0181, -5.0078),
            CityCoordEntry("مراكش", "Marrakech", 31.6295, -7.9811),
            CityCoordEntry("طنجة", "Tangier", 35.7595, -5.8340),
            CityCoordEntry("أكادير", "Agadir", 30.4278, -9.5981),
            CityCoordEntry("مكناس", "Meknes", 33.8935, -5.5473),
            CityCoordEntry("وجدة", "Oujda", 34.6814, -1.9086),
            CityCoordEntry("القنيطرة", "Kenitra", 34.2610, -6.5802),
            CityCoordEntry("تطوان", "Tetouan", 35.5889, -5.3626),
            CityCoordEntry("آسفي", "Safi", 32.2994, -9.2372),
            CityCoordEntry("العيون", "Laayoune", 27.1536, -13.2033)
        ),
        "mr" to listOf(
            CityCoordEntry("نواكشوط", "Nouakchott", 18.0735, -15.9582),
            CityCoordEntry("نواذيبو", "Nouadhibou", 20.9310, -17.0347),
            CityCoordEntry("كيفة", "Kiffa", 16.6166, -11.4045),
            CityCoordEntry("روصو", "Rosso", 16.5138, -15.8050),
            CityCoordEntry("كيهيدي", "Kaedi", 16.1503, -13.5037),
            CityCoordEntry("أطار", "Atar", 20.5169, -13.0499),
            CityCoordEntry("شنقيط", "Chinguetti", 20.4631, -12.3622),
            CityCoordEntry("الزويرات", "Zouerate", 22.7354, -12.4713)
        ),
        "so" to listOf(
            CityCoordEntry("مقديشو", "Mogadishu", 2.0469, 45.3182),
            CityCoordEntry("هرجيسا", "Hargeisa", 9.5600, 44.0650),
            CityCoordEntry("بوساسو", "Bosaso", 11.2842, 49.1816),
            CityCoordEntry("كيسمايو", "Kismayo", -0.3582, 42.5454),
            CityCoordEntry("بيدوا", "Baidoa", 3.1138, 43.6498),
            CityCoordEntry("بربرة", "Berbera", 10.4396, 45.0143),
            CityCoordEntry("جروي", "Garowe", 8.4021, 48.4845),
            CityCoordEntry("بلدوين", "Beledweyne", 4.7358, 45.2036)
        ),
        "dj" to listOf(
            CityCoordEntry("جيبوتي", "Djibouti City", 11.5721, 43.1456),
            CityCoordEntry("علي صبيح", "Ali Sabieh", 11.1558, 42.7125),
            CityCoordEntry("تاجورة", "Tadjoura", 11.7853, 42.8844),
            CityCoordEntry("أوبوك", "Obock", 11.9631, 43.2906),
            CityCoordEntry("دخيل", "Dikhil", 11.1086, 42.3739),
            CityCoordEntry("أرتا", "Arta", 11.5222, 42.8419)
        ),
        "km" to listOf(
            CityCoordEntry("موروني", "Moroni", -11.7172, 43.2473),
            CityCoordEntry("موتسامودو", "Mutsamudu", -12.1667, 44.4000),
            CityCoordEntry("فومبوني", "Fomboni", -12.2800, 43.7425),
            CityCoordEntry("دوموني", "Domoni", -12.2569, 44.5319),
            CityCoordEntry("ميتساميولي", "Mitsamiouli", -11.3847, 43.2844),
            CityCoordEntry("أوواني", "Ouani", -12.1356, 44.4247)
        ),
        "ng" to listOf(
            CityCoordEntry("أبوجا", "Abuja", 9.0765, 7.3986),
            CityCoordEntry("لاغوس", "Lagos", 6.5244, 3.3792),
            CityCoordEntry("كانو", "Kano", 12.0022, 8.5920),
            CityCoordEntry("إيبادان", "Ibadan", 7.3775, 3.9470),
            CityCoordEntry("كادونا", "Kaduna", 10.5105, 7.4165),
            CityCoordEntry("صكتو", "Sokoto", 13.0059, 5.2476),
            CityCoordEntry("مايدوغوري", "Maiduguri", 11.8311, 13.1510),
            CityCoordEntry("بورت هاركورت", "Port Harcourt", 4.8156, 7.0498),
            CityCoordEntry("زاريا", "Zaria", 11.0855, 7.7199)
        ),
        "ne" to listOf(
            CityCoordEntry("نيامي", "Niamey", 13.5116, 2.1254),
            CityCoordEntry("زيندر", "Zinder", 13.8072, 8.9881),
            CityCoordEntry("مارادي", "Maradi", 13.5000, 7.1017),
            CityCoordEntry("أغاديز", "Agadez", 16.9733, 7.9911),
            CityCoordEntry("تاهوا", "Tahoua", 14.8888, 5.2692),
            CityCoordEntry("دوسو", "Dosso", 13.0490, 3.1937),
            CityCoordEntry("تيلابيري", "Tillaberi", 14.2117, 1.4531)
        ),
        "td" to listOf(
            CityCoordEntry("انجمينا", "N'Djamena", 12.1348, 15.0557),
            CityCoordEntry("موندو", "Moundou", 8.5667, 16.0833),
            CityCoordEntry("سارة", "Sarh", 9.1429, 18.3923),
            CityCoordEntry("أبشي", "Abeche", 13.8292, 20.8324),
            CityCoordEntry("كيلي", "Kelo", 9.3086, 15.8066),
            CityCoordEntry("أم تيمان", "Am Timan", 11.0297, 20.2827),
            CityCoordEntry("ماو", "Mao", 14.1212, 15.3103)
        ),
        "ml" to listOf(
            CityCoordEntry("باماكو", "Bamako", 12.6392, -8.0029),
            CityCoordEntry("سيكاسو", "Sikasso", 11.3176, -5.6665),
            CityCoordEntry("موبتي", "Mopti", 14.4843, -4.1829),
            CityCoordEntry("تمبكتو", "Timbuktu", 16.7666, -3.0026),
            CityCoordEntry("سيغو", "Segou", 13.4317, -6.2157),
            CityCoordEntry("غاو", "Gao", 16.2667, -0.0500),
            CityCoordEntry("كايس", "Kayes", 14.4469, -11.4445)
        ),
        "sn" to listOf(
            CityCoordEntry("داكار", "Dakar", 14.7167, -17.4677),
            CityCoordEntry("طوبى", "Touba", 14.8500, -15.8833),
            CityCoordEntry("تييس", "Thies", 14.7910, -16.9359),
            CityCoordEntry("كاولاك", "Kaolack", 14.1520, -16.0726),
            CityCoordEntry("سانت لويس", "Saint-Louis", 16.0179, -16.4896),
            CityCoordEntry("زيغينشور", "Ziguinchor", 12.5680, -16.2719),
            CityCoordEntry("مبور", "Mbour", 14.4167, -16.9667)
        ),
        "gm" to listOf(
            CityCoordEntry("بانجول", "Banjul", 13.4549, -16.5790),
            CityCoordEntry("سيريكوندا", "Serekunda", 13.4383, -16.6781),
            CityCoordEntry("بريكاما", "Brikama", 13.2714, -16.6494),
            CityCoordEntry("باكاو", "Bakau", 13.4781, -16.6819),
            CityCoordEntry("فارافيني", "Farafenni", 13.5667, -15.6000),
            CityCoordEntry("باسي", "Basse Santa Su", 13.3167, -14.2167)
        ),
        "gw" to listOf(
            CityCoordEntry("بيساو", "Bissau", 11.8817, -15.6178),
            CityCoordEntry("بافاتا", "Bafata", 12.1658, -14.6617),
            CityCoordEntry("غابو", "Gabu", 12.2800, -14.2222),
            CityCoordEntry("بيسورا", "Bissora", 12.2231, -15.4475),
            CityCoordEntry("كاتيو", "Catio", 11.2833, -15.2500),
            CityCoordEntry("كاتشيونغو", "Cacheu", 12.2744, -16.1653)
        ),
        "gn" to listOf(
            CityCoordEntry("كوناكري", "Conakry", 9.6412, -13.5784),
            CityCoordEntry("نزيريكوري", "Nzerekore", 7.7562, -8.8179),
            CityCoordEntry("كانكان", "Kankan", 10.3854, -9.3057),
            CityCoordEntry("كينديا", "Kindia", 10.0569, -12.8658),
            CityCoordEntry("لابي", "Labe", 11.3182, -12.2833),
            CityCoordEntry("مامو", "Mamou", 10.3755, -12.0915),
            CityCoordEntry("بوكي", "Boke", 10.9409, -14.2967)
        ),
        "sl" to listOf(
            CityCoordEntry("فريتاون", "Freetown", 8.4657, -13.2317),
            CityCoordEntry("بو", "Bo", 7.9647, -11.7383),
            CityCoordEntry("كينيما", "Kenema", 7.8769, -11.1902),
            CityCoordEntry("ماكيني", "Makeni", 8.8860, -12.0442),
            CityCoordEntry("كويدو", "Koidu", 8.6439, -10.9714),
            CityCoordEntry("وترلو", "Waterloo", 8.3389, -13.0709)
        ),
        "ci" to listOf(
            CityCoordEntry("ياموسوكرو", "Yamoussoukro", 6.8276, -5.2893),
            CityCoordEntry("أبيدجان", "Abidjan", 5.3600, -4.0083),
            CityCoordEntry("بواكي", "Bouake", 7.6939, -5.0303),
            CityCoordEntry("دالوا", "Daloa", 6.8774, -6.4502),
            CityCoordEntry("كورهوغو", "Korhogo", 9.4580, -5.6296),
            CityCoordEntry("سان بيدرو", "San-Pedro", 4.7485, -6.6363),
            CityCoordEntry("مان", "Man", 7.4125, -7.5538)
        ),
        "bf" to listOf(
            CityCoordEntry("واغادوغو", "Ouagadougou", 12.3714, -1.5197),
            CityCoordEntry("بوبو ديولاسو", "Bobo-Dioulasso", 11.1771, -4.2979),
            CityCoordEntry("كودوغو", "Koudougou", 12.2526, -2.3627),
            CityCoordEntry("واهيغويا", "Ouahigouya", 13.5828, -2.4216),
            CityCoordEntry("بانفورا", "Banfora", 10.6333, -4.7667),
            CityCoordEntry("كايا", "Kaya", 13.0917, -1.0844),
            CityCoordEntry("فادا نغورما", "Fada N'gourma", 12.0616, 0.3584)
        ),
        "cm" to listOf(
            CityCoordEntry("ياوندي", "Yaounde", 3.8480, 11.5021),
            CityCoordEntry("دوالا", "Douala", 4.0511, 9.7679),
            CityCoordEntry("غاروا", "Garoua", 9.3000, 13.4000),
            CityCoordEntry("ماروا", "Maroua", 10.5910, 14.3159),
            CityCoordEntry("باميندا", "Bamenda", 5.9597, 10.1460),
            CityCoordEntry("بافوسام", "Bafoussam", 5.4737, 10.4179),
            CityCoordEntry("نغاونديري", "Ngaoundere", 7.3167, 13.5833)
        ),
        "ug" to listOf(
            CityCoordEntry("كمبالا", "Kampala", 0.3476, 32.5825),
            CityCoordEntry("غولو", "Gulu", 2.7724, 32.2881),
            CityCoordEntry("ليرا", "Lira", 2.2499, 32.8998),
            CityCoordEntry("مبارارا", "Mbarara", -0.6072, 30.6545),
            CityCoordEntry("جينجا", "Jinja", 0.4479, 33.2026),
            CityCoordEntry("مبالي", "Mbale", 1.0821, 34.1750),
            CityCoordEntry("عنتيبي", "Entebbe", 0.0512, 32.4637)
        ),
        "ga" to listOf(
            CityCoordEntry("ليبرفيل", "Libreville", 0.4162, 9.4673),
            CityCoordEntry("بورت جنتيل", "Port-Gentil", -0.7193, 8.7815),
            CityCoordEntry("فرانسفيل", "Franceville", -1.6333, 13.5836),
            CityCoordEntry("أويم", "Oyem", 1.5995, 11.5793),
            CityCoordEntry("مواندا", "Moanda", -1.5665, 13.1987),
            CityCoordEntry("لامباريني", "Lambarene", -0.7001, 10.2406)
        ),
        // Europe 3
        "ba" to listOf(
            CityCoordEntry("سراييفو", "Sarajevo", 43.8563, 18.4131),
            CityCoordEntry("توزلا", "Tuzla", 44.5384, 18.6671),
            CityCoordEntry("زينيتسا", "Zenica", 44.2017, 17.9040),
            CityCoordEntry("موستار", "Mostar", 43.3438, 17.8078),
            CityCoordEntry("بانيا لوكا", "Banja Luka", 44.7722, 17.1910),
            CityCoordEntry("بيهاق", "Bihac", 44.8120, 15.8708),
            CityCoordEntry("ترافنيك", "Travnik", 44.2264, 17.6658)
        ),
        "al" to listOf(
            CityCoordEntry("تيرانا", "Tirana", 41.3275, 19.8187),
            CityCoordEntry("دوريس", "Durres", 41.3246, 19.4565),
            CityCoordEntry("فلوره", "Vlore", 40.4667, 19.4897),
            CityCoordEntry("إلباسان", "Elbasan", 41.1125, 20.0822),
            CityCoordEntry("شكودرا", "Shkoder", 42.0683, 19.5126),
            CityCoordEntry("كورتشا", "Korce", 40.6186, 20.7808),
            CityCoordEntry("بيرات", "Berat", 40.7058, 19.9522)
        ),
        "xk" to listOf(
            CityCoordEntry("بريشتينا", "Pristina", 42.6629, 21.1655),
            CityCoordEntry("بريزرن", "Prizren", 42.2153, 20.7415),
            CityCoordEntry("بيجا", "Peja", 42.6591, 20.2883),
            CityCoordEntry("جياكوفا", "Gjakova", 42.3803, 20.4308),
            CityCoordEntry("ميتروفيتشا", "Mitrovica", 42.8914, 20.8660),
            CityCoordEntry("فيريزاي", "Ferizaj", 42.3706, 21.1553),
            CityCoordEntry("جيلان", "Gjilan", 42.4605, 21.4694)
        )
    )
}
