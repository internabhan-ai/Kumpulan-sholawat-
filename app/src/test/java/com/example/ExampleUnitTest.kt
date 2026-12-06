package com.example

import com.example.data.model.BacaanCategory
import com.example.data.repository.MajelisRepository
import com.example.data.seed.InitialDataSeeder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun admin_credential_hash_matches_case_sensitive_credentials() {
        val validHash = MajelisRepository.hashAdminCredentials("Syair", "Kumpulan_syair")
        assertEquals(InitialDataSeeder.INITIAL_ADMIN_CREDENTIAL_HASH, validHash)

        // Case-sensitivity check for 'S' and 'K'
        val wrongCaseUser = MajelisRepository.hashAdminCredentials("syair", "Kumpulan_syair")
        val wrongCasePass = MajelisRepository.hashAdminCredentials("Syair", "kumpulan_syair")
        assertNotEquals(validHash, wrongCaseUser)
        assertNotEquals(validHash, wrongCasePass)
    }

    @Test
    fun initial_seed_contains_all_maulid_and_surah_doa_items() {
        val maulids = InitialDataSeeder.initialItems.filter { it.category == BacaanCategory.MAULID }
        val surahs = InitialDataSeeder.initialItems.filter { it.category == BacaanCategory.SURAH_DOA }

        assertEquals(6, maulids.size)
        assertEquals(7, surahs.size)
        assertEquals(
            listOf(
                "Maulid Diba'i",
                "Simtudduror",
                "Maulid Syarafil Anam",
                "Maulid 'Azab",
                "Adl-Dliyaul Lami",
                "Kumpulan Sholawat"
            ),
            maulids.map { it.title }
        )
        assertEquals(
            listOf(
                "Surah Yasin dan Do'a Yasin",
                "Surah Al-Waqi'ah",
                "Surah Al-Mulk",
                "Qasidah Burdah",
                "Do'a Arwah",
                "Do'a Haul",
                "Do'a Selamat"
            ),
            surahs.map { it.title }
        )
    }
}
