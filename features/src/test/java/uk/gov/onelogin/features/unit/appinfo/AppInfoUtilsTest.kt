package uk.gov.onelogin.features.unit.appinfo

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import uk.gov.onelogin.features.appinfo.AppInfoUtils
import uk.gov.onelogin.features.appinfo.AppInfoUtilsImpl

class AppInfoUtilsTest {
    private val incorrectVersion = ""
    private val appInfoUtils = AppInfoUtilsImpl()

    @ParameterizedTest
    @ValueSource(
        strings = [
            "v1.0.0",
            "1729695540-1.0.0",
            "1.0.0",
            "1.0.0+build.12345.sha.ab1234f",
            "1.0.0-alpha+build.12345.sha.ab1234f",
            "1.0.0-rc+build.12345.sha.ab1234f",
        ],
    )
    fun `check conventional correct version format`(version: String) {
        val result = appInfoUtils.getComparableAppVersion(version)

        assertEquals(listOf(1, 0, 0), result)
    }

    @Test
    fun `conventional commits violation - empty version`() {
        assertThrows<AppInfoUtils.AppError.IllegalVersionFormat> {
            appInfoUtils.getComparableAppVersion(incorrectVersion)
        }
    }
}
