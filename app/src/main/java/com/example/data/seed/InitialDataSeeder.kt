package com.example.data.seed

import com.example.data.model.BacaanCategory

data class SeedBacaanEntry(
    val docId: String,
    val category: BacaanCategory,
    val title: String,
    val subtitle: String,
    val orderIndex: Long,
    val arabicText: String,
    val latinText: String,
    val translationText: String
)

object InitialDataSeeder {
    const val DEFAULT_MAJELIS_NAME = "Majelis Ta'lim & Sholawat"
    const val DEFAULT_MAJELIS_SUBTITLE = "Kumpulan Maulid, Surah Pilihan & Do'a"
    const val DEFAULT_ADMIN_USERNAME = "Syair"

    // SHA-256 digest of salted initial admin credentials; plaintext password is never stored.
    const val INITIAL_ADMIN_CREDENTIAL_HASH =
        "6a9fb43ebe277bd8218841047db1a04551d505a2f89c8ed2578da0b2df6bd0db"

    val initialItems: List<SeedBacaanEntry> = listOf(
        // Menu 1: Kumpulan Maulid (1..6)
        SeedBacaanEntry(
            docId = "maulid_1_dibai",
            category = BacaanCategory.MAULID,
            title = "Maulid Diba'i",
            subtitle = "Al-Imam Abdurrahman Ad-Diba'i",
            orderIndex = 1L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nيَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ * يَا رَبِّ صَلِّ عَلَيْهِ وَسَلِّمْ",
            latinText = "Bismillahirrahmanirrahim\nYa Robbi sholli 'ala Muhammad, Ya Robbi sholli 'alaihi wa sallim",
            translationText = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Ya Tuhan kami, limpahkanlah sholawat dan salam kepada Nabi Muhammad."
        ),
        SeedBacaanEntry(
            docId = "maulid_2_simtudduror",
            category = BacaanCategory.MAULID,
            title = "Simtudduror",
            subtitle = "Al-Habib Ali bin Muhammad Al-Habsyi",
            orderIndex = 2L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nاَلْحَمْدُ لِلّٰهِ الْقَوِيِّ سُلْطَانُهُ * اَلْوَاضِحِ بُرْهَانُهُ",
            latinText = "Bismillahirrahmanirrahim\nAlhamdulillahil qowiyyi sulthonuh, al-wadhihi burhanuh",
            translationText = "Segala puji bagi Allah yang Maha Kuat kekuasaan-Nya, lagi Maha Jelas bukti kebesaran-Nya."
        ),
        SeedBacaanEntry(
            docId = "maulid_3_syarafil_anam",
            category = BacaanCategory.MAULID,
            title = "Maulid Syarafil Anam",
            subtitle = "Syaikh Syihabuddin Ahmad Al-Hariri",
            orderIndex = 3L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nاَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَيْهِ",
            latinText = "Bismillahirrahmanirrahim\nAllahumma sholli wa sallim wa barik 'alaih",
            translationText = "Ya Allah, limpahkanlah sholawat, salam, dan keberkahan kepada beliau (Nabi Muhammad SAW)."
        ),
        SeedBacaanEntry(
            docId = "maulid_4_azab",
            category = BacaanCategory.MAULID,
            title = "Maulid 'Azab",
            subtitle = "Syaikh Muhammad Al-'Azab",
            orderIndex = 4L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nصَلَّى اللّٰهُ عَلَى مُحَمَّدٍ * صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ",
            latinText = "Bismillahirrahmanirrahim\nShollallahu 'ala Muhammad, Shollallahu 'alaihi wa sallam",
            translationText = "Semoga rahmat dan salam Allah senantiasa tercurah kepada Nabi Muhammad SAW."
        ),
        SeedBacaanEntry(
            docId = "maulid_5_adl_dliyaul_lami",
            category = BacaanCategory.MAULID,
            title = "Adl-Dliyaul Lami",
            subtitle = "Al-Habib Umar bin Hafidz",
            orderIndex = 5L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nيَا رَبِّ صَلِّ عَلَى النَّبِيِّ مُحَمَّدٍ * خَيْرِ الْبَرِيَّةِ وَالْمَقَامِ الْأَرْفَعِ",
            latinText = "Bismillahirrahmanirrahim\nYa Robbi sholli 'alan-Nabiyyi Muhammadin, khoiril bariyyati wal maqomil arfa'i",
            translationText = "Ya Tuhanku, limpahkanlah sholawat atas Nabi Muhammad, sebaik-baik makhluk dengan kedudukan yang paling tinggi."
        ),
        SeedBacaanEntry(
            docId = "maulid_6_kumpulan_sholawat",
            category = BacaanCategory.MAULID,
            title = "Kumpulan Sholawat",
            subtitle = "Sholawat Thibbil Qulub, Nariyah, & Badar",
            orderIndex = 6L,
            arabicText = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوْبِ وَدَوَائِهَا * وَعَافِيَةِ الْأَبْدَانِ وَشِفَائِهَا",
            latinText = "Allahumma sholli 'ala Sayyidina Muhammadin thibbil qulubi wa dawa-iha, wa 'afiyatil abdani wa syifa-iha",
            translationText = "Ya Allah, limpahkan sholawat kepada junjungan kami Nabi Muhammad, penyembuh hati dan obatnya, kesehatan badan dan kesembuhannya."
        ),

        // Menu 2: Kumpulan Surah & Doa (1..7)
        SeedBacaanEntry(
            docId = "surah_1_yasin",
            category = BacaanCategory.SURAH_DOA,
            title = "Surah Yasin dan Do'a Yasin",
            subtitle = "Surah ke-36 & Do'a Setelah Membaca Yasin",
            orderIndex = 1L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nيٰسٓ ۝ وَالْقُرْاٰنِ الْحَكِيْمِ ۝",
            latinText = "Bismillahirrahmanirrahim\nYa-Sin. Wal-Qur'anil-hakim.",
            translationText = "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang. Ya Sin. Demi Al-Qur'an yang penuh hikmah."
        ),
        SeedBacaanEntry(
            docId = "surah_2_waqiah",
            category = BacaanCategory.SURAH_DOA,
            title = "Surah Al-Waqi'ah",
            subtitle = "Surah ke-56 (Pembuka Pintu Rezeki)",
            orderIndex = 2L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nاِذَا وَقَعَتِ الْوَاقِعَةُ ۝ لَيْسَ لِوَقْعَتِهَا كَاذِبَةٌ ۝",
            latinText = "Bismillahirrahmanirrahim\nIdza waqo'atil waqi'ah. Laisa liwaq'atiha kadzibah.",
            translationText = "Apabila terjadi hari kiamat, tidak ada seorang pun yang dapat mendustakan kejadiannya."
        ),
        SeedBacaanEntry(
            docId = "surah_3_mulk",
            category = BacaanCategory.SURAH_DOA,
            title = "Surah Al-Mulk",
            subtitle = "Surah ke-67 (Penyelamat Siksa Kubur)",
            orderIndex = 3L,
            arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ\nتَبٰرَكَ الَّذِيْ بِيَدِهِ الْمُلْكُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ ۝",
            latinText = "Bismillahirrahmanirrahim\nTabarakalladzi biyadihil mulku wa huwa 'ala kulli syai-in qodir.",
            translationText = "Maha Suci Allah yang di tangan-Nya segala kerajaan, dan Dia Maha Kuasa atas segala sesuatu."
        ),
        SeedBacaanEntry(
            docId = "surah_4_burdah",
            category = BacaanCategory.SURAH_DOA,
            title = "Qasidah Burdah",
            subtitle = "Al-Imam Syarafuddin Al-Bushiri",
            orderIndex = 4L,
            arabicText = "مَوْلَايَ صَلِّ وَسَلِّمْ دَائِمًا أَبَدًا * عَلَى حَبِيْبِكَ خَيْرِ الْخَلْقِ كُلِّهِمِ",
            latinText = "Maulaya sholli wa sallim da-iman abada, 'ala habibika khoiril kholqi kullihimi",
            translationText = "Wahai Tuhanku, limpahkanlah sholawat dan salam selamanya atas kekasih-Mu, sebaik-baik seluruh makhluk."
        ),
        SeedBacaanEntry(
            docId = "surah_5_doa_arwah",
            category = BacaanCategory.SURAH_DOA,
            title = "Do'a Arwah",
            subtitle = "Do'a Tahlil & Pengampunan Ahli Kubur",
            orderIndex = 5L,
            arabicText = "اَللّٰهُمَّ اغْفِرْ لَهُمْ وَارْحَمْهُمْ وَعَافِهِمْ وَاعْفُ عَنْهُمْ",
            latinText = "Allahummaghfir lahum warhamhum wa 'afihim wa'fu 'anhum",
            translationText = "Ya Allah, ampunilah mereka, rahmatilah mereka, sejahterakanlah mereka, dan maafkanlah kesalahan mereka."
        ),
        SeedBacaanEntry(
            docId = "surah_6_doa_haul",
            category = BacaanCategory.SURAH_DOA,
            title = "Do'a Haul",
            subtitle = "Do'a Peringatan Wafat Ulama & Orang Tua",
            orderIndex = 6L,
            arabicText = "اَللّٰهُمَّ اجْعَلْ قُبُوْرَهُمْ رَوْضَةً مِنْ رِيَاضِ الْجِنَانِ",
            latinText = "Allahummaj'al quburohum roudhotan min riyadhil jinan",
            translationText = "Ya Allah, jadikanlah kubur mereka sebagai taman di antara taman-taman surga."
        ),
        SeedBacaanEntry(
            docId = "surah_7_doa_selamat",
            category = BacaanCategory.SURAH_DOA,
            title = "Do'a Selamat",
            subtitle = "Do'a Keselamatan Dunia & Akhirat",
            orderIndex = 7L,
            arabicText = "اَللّٰهُمَّ إِنَّا نَسْأَلُكَ سَلَامَةً فِي الدِّيْنِ وَعَافِيَةً فِي الْجَسَدِ وَزِيَادَةً فِي الْعِلْمِ وَبَرَكَةً فِي الرِّزْقِ",
            latinText = "Allahumma inna nas-aluka salamatan fid-din, wa 'afiyatan fil jasad, wa ziyadatan fil 'ilmi, wa barokatan fir-rizqi",
            translationText = "Ya Allah, kami memohon kepada-Mu keselamatan dalam agama, kesehatan jasmani, tambahan ilmu, dan keberkahan rezeki."
        )
    )
}
