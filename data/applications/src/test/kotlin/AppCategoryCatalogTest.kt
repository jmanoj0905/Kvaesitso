package de.mm20.launcher2.applications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream

class AppCategoryCatalogTest {
    @Test fun parsesValidCatalogAndStableCategoryIds() {
        val parsed = AppCategoryCatalog.parseCatalog(
            """{"version":1,"categories":{"org.example.app":"SOCIAL","com.example.game":"GAMES"}}"""
        )
        assertEquals(mapOf("org.example.app" to AppCategory.SOCIAL, "com.example.game" to AppCategory.GAMES), parsed)
    }

    @Test fun rejectsUnsupportedVersionUnknownCategoryAndInvalidPackage() {
        assertNull(AppCategoryCatalog.parseCatalog("""{"version":2,"categories":{}}"""))
        assertNull(AppCategoryCatalog.parseCatalog("""{"version":1,"categories":{"org.example.app":"UNRECOGNIZED"}}"""))
        assertNull(AppCategoryCatalog.parseCatalog("""{"version":1,"categories":{"bad":"SOCIAL"}}"""))
        assertNull(AppCategoryCatalog.parseCatalog("not json"))
    }

    @Test fun rejectsOversizedPayloadBeforeDecode() {
        assertNull(AppCategoryCatalog.parseCatalog(" ".repeat(AppCategoryCatalog.MAX_DECODED_BYTES + 1)))
    }

    @Test fun catalogCapsMatchDocumentedBounds() {
        assertTrue(AppCategoryCatalog.MAX_TRANSFER_BYTES == 512 * 1024)
        assertTrue(AppCategoryCatalog.MAX_DECODED_BYTES == 2 * 1024 * 1024)
    }

    @Test fun detectsGzipPayloadEvenWhenHostOmitsContentEncodingHeader() {
        val expected = """{"version":1,"categories":{"org.example.app":"SOCIAL"}}""".toByteArray()
        val compressed = ByteArrayOutputStream().also { output ->
            GZIPOutputStream(output).use { it.write(expected) }
        }.toByteArray()
        val decoded = AppCategoryCatalog.decodeCatalogStream(ByteArrayInputStream(compressed), null)
        assertEquals(String(expected), String(decoded))
        assertEquals(AppCategory.SOCIAL, AppCategoryCatalog.parseCatalog(String(decoded))?.get("org.example.app"))
    }

    @Test fun rejectsTransferAndDecodedPayloadsOverTheirSeparateLimits() {
        assertDecodeRejected(ByteArray(AppCategoryCatalog.MAX_TRANSFER_BYTES + 1), null)
        val oversizedDecoded = ByteArray(AppCategoryCatalog.MAX_DECODED_BYTES + 1) { ' '.code.toByte() }
        val compressed = ByteArrayOutputStream().also { output ->
            GZIPOutputStream(output).use { it.write(oversizedDecoded) }
        }.toByteArray()
        assertDecodeRejected(compressed, "gzip")
    }

    private fun assertDecodeRejected(payload: ByteArray, encoding: String?) {
        try {
            AppCategoryCatalog.decodeCatalogStream(ByteArrayInputStream(payload), encoding)
            fail("Expected oversized payload rejection")
        } catch (_: IllegalArgumentException) {
            // Expected bounded stream rejection.
        }
    }
}
