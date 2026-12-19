package com.yoyo.dshmobile.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EngineProcessTokenTest {

  private val tokenPattern = Regex("dsh web:\\s+\\S*[?&]token=([A-Za-z0-9_-]+)")

  private fun parse(line: String): String? =
    tokenPattern.find(line)?.groupValues?.get(1)?.takeIf { it.isNotEmpty() }

  @Test
  fun extractsTokenFromStartupLine() {
    val line = "proc: dsh web: http://127.0.0.1:3080/?token=AbC-123_XyZ"
    assertEquals("AbC-123_XyZ", parse(line))
  }

  @Test
  fun noTokenReturnsNull() {
    assertNull(parse("proc: dsh web: opening the default browser; pass --no-open to disable"))
  }

  @Test
  fun probeUrlAppendsTokenQuery() {
    assertEquals(
      "http://127.0.0.1:3080/?token=AbC-123_XyZ",
      EngineProcess.probeUrl("AbC-123_XyZ"),
    )
  }

  @Test
  fun probeUrlWithoutTokenFallsBackToRoot() {
    assertEquals("http://127.0.0.1:3080/", EngineProcess.probeUrl(null))
    assertEquals("http://127.0.0.1:3080/", EngineProcess.probeUrl(""))
  }

  @Test
  fun probeUrlEncodesToken() {
    assertEquals(
      "http://127.0.0.1:3080/?token=a%2Bb%2Fc%3D",
      EngineProcess.probeUrl("a+b/c="),
    )
  }

  @Test
  fun isDsh02xIsWhitespaceTolerantAndVersionScoped() {
    val dir = kotlin.io.path.createTempDirectory("dsh-pkg").toFile()
    val pkgJson = File(dir, "package.json")
    assertTrue(EngineProcess.isDsh02x(pkgJson.apply { writeText("""{"version" : "0.2.2-rc.5"}""") }))
    assertFalse(EngineProcess.isDsh02x(pkgJson.apply { writeText("""{"version":"0.1.0-rc.6"}""") }))
    assertFalse(EngineProcess.isDsh02x(pkgJson.apply { writeText("""{"name":"x"}""") }))
  }

  @Test
  fun sessionUrl01xLoadsBareUrlWithoutToken() {
    assertEquals("http://127.0.0.1:3080/", EngineProcess.sessionUrl(false, null))
    assertEquals("http://127.0.0.1:3080/", EngineProcess.sessionUrl(false, "any-token"))
  }

  @Test
  fun sessionUrl02xNeedsTokenAndEncodesIt() {
    assertNull(EngineProcess.sessionUrl(true, null))
    assertNull(EngineProcess.sessionUrl(true, ""))
    assertEquals(
      "http://127.0.0.1:3080/?token=a%2Bb%2Fc%3D",
      EngineProcess.sessionUrl(true, "a+b/c="),
    )
  }

  @Test
  fun isInstalledDsh02xReadsInstalledPackageJson() {
    val rootfs = kotlin.io.path.createTempDirectory("dsh-rootfs").toFile()
    val pkgJson = File(rootfs, "usr/lib/node_modules/@deepseek-ai/dsh/package.json")
    pkgJson.parentFile.mkdirs()
    assertFalse("未装 dsh 时按 0.1.x 处理", EngineProcess.isInstalledDsh02x(rootfs))
    pkgJson.writeText("""{"version":"0.1.0-rc.6"}""")
    assertFalse(EngineProcess.isInstalledDsh02x(rootfs))
    pkgJson.writeText("""{"version":"0.2.2-rc.5"}""")
    assertTrue(EngineProcess.isInstalledDsh02x(rootfs))
    pkgJson.writeText("""{"name":"x"}""")
    assertTrue("版本不可解析时保守按 0.2.x", EngineProcess.isInstalledDsh02x(rootfs))
  }
}
