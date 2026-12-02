package com.taqvo.app.widget

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import com.taqvo.app.quran.QuranRepository
import com.taqvo.app.quran.QuranRepositoryDbTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private fun realRepository() = QuranRepository(
    driverFactory = { JdbcSqliteDriver("jdbc:sqlite:" + QuranRepositoryDbTest.dbFile().absolutePath) },
    io = Dispatchers.Unconfined,
)

/**
 * Guards [AyahPool.REFS] against the real bundled `quran.db` (design spec §3): every reference
 * must exist, and every ayah must fit what a 4×3 widget cell can draw with the Arabic at ≥ 17 sp
 * — at most 24 Arabic words and 245 characters of Saheeh International. Lives in
 * `androidHostTest` for the same reason [QuranRepositoryDbTest] does: it needs the JDBC SQLite
 * driver, which is JVM-only.
 */
class AyahPoolDbTest {

    private val repo = realRepository()

    @Test fun everyPoolReferenceExistsInTheDatabase() = runTest {
        for ((surah, ayah) in AyahPool.REFS) {
            assertNotNull(repo.ayahText(surah, ayah), "surah $surah ayah $ayah is missing from the database")
        }
    }

    @Test fun everyPoolAyahHoldsToTheArabicWordBudget() = runTest {
        for ((surah, ayah) in AyahPool.REFS) {
            val text = repo.ayahText(surah, ayah)!!
            val words = text.trim().split(' ').filter { it.isNotBlank() }.size
            assertTrue(words <= 24, "surah $surah ayah $ayah has $words Arabic words, over the budget of 24")
        }
    }

    @Test fun everyPoolAyahHoldsToTheSaheehCharacterBudget() = runTest {
        for ((surah, ayah) in AyahPool.REFS) {
            val translation = repo.translationText("en.sahih", surah, ayah)
            assertNotNull(translation, "surah $surah ayah $ayah has no en.sahih translation")
            assertTrue(
                translation.length <= 245,
                "surah $surah ayah $ayah's en.sahih translation is ${translation.length} characters, over the budget of 245",
            )
        }
    }

    @Test fun thePoolHasNoDuplicateReferences() {
        assertEquals(AyahPool.REFS.size, AyahPool.REFS.distinct().size)
    }
}
