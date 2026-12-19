package com.example.data.local

import com.example.data.model.ZikrCategory
import com.example.data.model.ZikrItem

/**
 * Authentic Azkar, Quranic Duas, Prophetic Duas, and Ruqyah from verified Quranic & Hadith sources.
 */
object AzkarData {
    val allItems: List<ZikrItem> = listOf(
        // أذكار الصباح
        ZikrItem(
            id = "morning_kursi",
            category = ZikrCategory.MORNING,
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            reference = "سورة البقرة: ٢٥٥ • صحيح النسائي",
            virtue = "من قالها حين يصبح أُجير من الجن حتى يمسي.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "morning_sayyid_istighfar",
            category = ZikrCategory.MORNING,
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            reference = "رواه البخاري (٦٣٠٦)",
            virtue = "سيد الاستغفار: من قالها موقناً بها فمات من يومه دخل الجنة.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "morning_asbahna",
            category = ZikrCategory.MORNING,
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ.",
            reference = "رواه مسلم (٢٧٢٣)",
            virtue = "افتتاح اليوم بتفويض الأمر لله وطلب خيره.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "morning_bismillah",
            category = ZikrCategory.MORNING,
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            reference = "رواه أبو داود والترمذي • صحيح",
            virtue = "من قالها ثلاثاً لم يضره شيء.",
            repeatCount = 3
        ),
        ZikrItem(
            id = "morning_raditu",
            category = ZikrCategory.MORNING,
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            reference = "رواه أبو داود وأحمد",
            virtue = "كان حقاً على الله أن يرضيه يوم القيامة.",
            repeatCount = 3
        ),
        ZikrItem(
            id = "morning_hasbi",
            category = ZikrCategory.MORNING,
            text = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            reference = "سورة التوبة: ١٢٩ • رواه أبو داود",
            virtue = "كفاه الله ما أهمه من أمر الدنيا والآخرة.",
            repeatCount = 7
        ),
        ZikrItem(
            id = "morning_subhanallah",
            category = ZikrCategory.MORNING,
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            reference = "رواه مسلم (٢٦٩٢)",
            virtue = "من قالها مائة مرة حطت خطاياه وإن كانت مثل زبد البحر.",
            repeatCount = 100
        ),

        // أذكار المساء
        ZikrItem(
            id = "evening_amsayna",
            category = ZikrCategory.EVENING,
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا.",
            reference = "رواه مسلم (٢٧٢٣)",
            virtue = "حفظ وبركة في الليل.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "evening_muawwidhat",
            category = ZikrCategory.EVENING,
            text = "قُلْ هُوَ اللَّهُ أَحَدٌ، وَقُلْ أَعُوذُ بِرَبِّ الْفَلَقِ، وَقُلْ أَعُوذُ بِرَبِّ النَّاسِ.",
            reference = "رواه أبو داود والترمذي",
            virtue = "من قرأها ثلاثاً حين يمسي وحين يصبح كفته من كل شيء.",
            repeatCount = 3
        ),
        ZikrItem(
            id = "evening_bismillah",
            category = ZikrCategory.EVENING,
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            reference = "رواه أبو داود والترمذي",
            virtue = "حفظ من كل ضرر وسوء.",
            repeatCount = 3
        ),
        ZikrItem(
            id = "evening_kalimat",
            category = ZikrCategory.EVENING,
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            reference = "رواه مسلم (٢٧٠٩)",
            virtue = "تحصين من شر المخلوقات في المساء.",
            repeatCount = 3
        ),
        ZikrItem(
            id = "evening_hayyu_qayyum",
            category = ZikrCategory.EVENING,
            text = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ.",
            reference = "رواه النسائي والحاكم • صحيح",
            virtue = "طلب العون والتوفيق من الله في الشأن كله.",
            repeatCount = 1
        ),

        // أذكار النوم
        ZikrItem(
            id = "sleep_bismika",
            category = ZikrCategory.SLEEP,
            text = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            reference = "رواه البخاري (٦٣٢٤)",
            virtue = "الذكر المأثور عند وضع الجنب للنوم.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "sleep_last_baqarah",
            category = ZikrCategory.SLEEP,
            text = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ...",
            reference = "سورة البقرة: ٢٨٥-٢٨٦ • رواه البخاري ومسلم",
            virtue = "الآيتان من آخر سورة البقرة من قرأهما في ليلة كفتاه.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "sleep_tasbih",
            category = ZikrCategory.SLEEP,
            text = "سُبْحَانَ اللَّهِ (٣٣)، وَالْحَمْدُ لِلَّهِ (٣٣)، وَاللَّهُ أَكْبَرُ (٣٤).",
            reference = "رواه البخاري ومسلم",
            virtue = "تُغني عن خادم وتورث النشاط والقوة بإذن الله.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "sleep_qini_adhabak",
            category = ZikrCategory.SLEEP,
            text = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            reference = "رواه أبو داود والترمذي",
            virtue = "دعاء النبي صلى الله عليه وسلم إذا أراد أن يرقد.",
            repeatCount = 3
        ),

        // أذكار الاستيقاظ
        ZikrItem(
            id = "wakeup_hamd",
            category = ZikrCategory.WAKEUP,
            text = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            reference = "رواه البخاري (٦٣١٢)",
            virtue = "شكر الله على نعمة الحياة الجديدة كل صباح.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "wakeup_afani",
            category = ZikrCategory.WAKEUP,
            text = "الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ.",
            reference = "رواه الترمذي (٣٤٠١)",
            virtue = "حمد الله على العافية والتمكن من الطاعة.",
            repeatCount = 1
        ),

        // أذكار بعد الصلاة
        ZikrItem(
            id = "after_prayer_istighfar",
            category = ZikrCategory.AFTER_PRAYER,
            text = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            reference = "رواه مسلم (٥٩١)",
            virtue = "أول ما يقوله المصلي بعد التسليم من الفريضة.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "after_prayer_subhan",
            category = ZikrCategory.AFTER_PRAYER,
            text = "سُبْحَانَ اللَّهِ (٣٣)، وَالْحَمْدُ لِلَّهِ (٣٣)، وَاللَّهُ أَكْبَرُ (٣٣)، ثُمَّ تَمَامُ الْمِائَةِ: لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            reference = "رواه مسلم (٥٩٧)",
            virtue = "غُفرت خطاياه وإن كانت مثل زبد البحر.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "after_prayer_kursi",
            category = ZikrCategory.AFTER_PRAYER,
            text = "قراءة آية الكرسي دبر كل صلاة مكتوبة.",
            reference = "رواه النسائي • صحيح",
            virtue = "من قرأها دبر كل صلاة لم يمنعه من دخول الجنة إلا أن يموت.",
            repeatCount = 1
        ),

        // الدخول والخروج
        ZikrItem(
            id = "entry_home_exit",
            category = ZikrCategory.ENTRY_EXIT,
            text = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            reference = "رواه أبو داود والترمذي",
            virtue = "دعاء الخروج من المنزل: يُقال له هُديت وكُفيت ووُقيت.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "entry_masjid",
            category = ZikrCategory.ENTRY_EXIT,
            text = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ.",
            reference = "رواه مسلم (٧١٣)",
            virtue = "الدعاء المشروع عند دخول المسجد.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "exit_masjid",
            category = ZikrCategory.ENTRY_EXIT,
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ.",
            reference = "رواه مسلم (٧١٣)",
            virtue = "الدعاء المشروع عند الخروج من المسجد.",
            repeatCount = 1
        ),

        // أدعية قرآنية
        ZikrItem(
            id = "quran_dua_hasana",
            category = ZikrCategory.QURANIC_DUAS,
            text = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
            reference = "سورة البقرة: ٢٠١",
            virtue = "من أكثر أدعية النبي صلى الله عليه وسلم الجامعة.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "quran_dua_qalb",
            category = ZikrCategory.QURANIC_DUAS,
            text = "﴿رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ﴾",
            reference = "سورة آل عمران: ٨",
            virtue = "دعاء الثبات على الهداية وطلب الرحمة.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "quran_dua_yunus",
            category = ZikrCategory.QURANIC_DUAS,
            text = "﴿لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ﴾",
            reference = "سورة الأنبياء: ٨٧",
            virtue = "دعوة ذي النون؛ لم يدع بها مسلم في شيء قط إلا استجاب الله له.",
            repeatCount = 3
        ),

        // أدعية نبوية
        ZikrItem(
            id = "prophetic_dua_qulub",
            category = ZikrCategory.PROPHETIC_DUAS,
            text = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ.",
            reference = "رواه الترمذي (٢١٤٠)",
            virtue = "سؤال الثبات على الإيمان.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "prophetic_dua_afiya",
            category = ZikrCategory.PROPHETIC_DUAS,
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى.",
            reference = "رواه مسلم (٢٧٢١)",
            virtue = "دعاء جامع لخير الدنيا والآخرة.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "prophetic_dua_jawami",
            category = ZikrCategory.PROPHETIC_DUAS,
            text = "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي.",
            reference = "رواه مسلم (٢٧٢٠)",
            virtue = "جامع صلاح الدين والدنيا والآخرة.",
            repeatCount = 1
        ),

        // الرقية الشرعية
        ZikrItem(
            id = "ruqyah_fatiha",
            category = ZikrCategory.RUQYAH,
            text = "قراءة سورة الفاتحة: ﴿الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...﴾",
            reference = "سورة الفاتحة • متفق عليه",
            virtue = "أم القرآن والشافية بإذن الله.",
            repeatCount = 1
        ),
        ZikrItem(
            id = "ruqyah_adhhib_albas",
            category = ZikrCategory.RUQYAH,
            text = "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَأْسَ، اشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا.",
            reference = "رواه البخاري (٥٦٧٥) ومسلم",
            virtue = "رقية النبي صلى الله عليه وسلم للمريض.",
            repeatCount = 3
        ),
        ZikrItem(
            id = "ruqyah_jibril",
            category = ZikrCategory.RUQYAH,
            text = "بِسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ اللَّهُ يَشْفِيكَ، بِسْمِ اللَّهِ أَرْقِيكَ.",
            reference = "رواه مسلم (٢١٨٦)",
            virtue = "رقية جبريل عليه السلام للنبي صلى الله عليه وسلم.",
            repeatCount = 3
        )
    )

    val tasbihPresets: List<String> = listOf(
        "سبحان الله",
        "الحمد لله",
        "لا إله إلا الله",
        "الله أكبر",
        "سبحان الله وبحمده، سبحان الله العظيم",
        "أستغفر الله العظيم وأتوب إليه",
        "اللهم صلِّ وسلم على نبينا محمد",
        "لا حول ولا قوة إلا بالله"
    )
}
