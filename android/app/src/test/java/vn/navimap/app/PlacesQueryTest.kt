package vn.navimap.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlacesQueryTest {
    @Test
    fun normalizesVietnameseDiacritics() {
        assertEquals("ha noi", PlacesQuery.normalize("Hà Nội"))
        assertEquals("da lat", PlacesQuery.normalize("Đà Lạt"))
        assertEquals("bac ninh", PlacesQuery.normalize("BẮC NINH"))
        assertEquals("sai gon", PlacesQuery.normalize("Sài Gòn"))
        assertEquals("dao phu lam", PlacesQuery.normalize("Đảo Phú Lâm"))
    }

    @Test
    fun collapsesWhitespaceAndEmptyText() {
        assertEquals("bac ninh", PlacesQuery.normalize("  Bắc   Ninh  "))
        assertEquals("", PlacesQuery.normalize("   "))
    }

    @Test
    fun buildsSafeFtsPhrase() {
        assertEquals("\"ha noi\"", PlacesQuery.buildMatchQuery("Hà Nội"))
        assertNull(PlacesQuery.buildMatchQuery("   "))
        assertEquals("\"a1 b2\"", PlacesQuery.buildMatchQuery("a\"1 b2"))
    }

    @Test
    fun buildsLikePatternWithEscapedWildcards() {
        assertEquals("%ha noi%", PlacesQuery.buildLikePattern("Hà Nội"))
        assertEquals("%100\\%%", PlacesQuery.buildLikePattern("100%"))
        assertNull(PlacesQuery.buildLikePattern("  "))
    }
}
