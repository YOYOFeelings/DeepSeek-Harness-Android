package com.yoyo.dshmobile.shell.ui.screen

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 版本比较是更新入口的门槛逻辑：非法版本不得误判为「有更新」。 */
class UpdateManagerTest {

  @Test
  fun `应该识别带 v 前缀的更高版本`() {
    assertTrue(UpdateManager.isNewer("v1.3.0", "1.2.9"))
  }

  @Test
  fun `应该忽略预发布后缀只比较数字部分`() {
    assertFalse(UpdateManager.isNewer("v1.2.0-beta", "1.2.0"))
    assertFalse(UpdateManager.isNewer("1.2.0-rc1", "1.2.0"))
    assertTrue(UpdateManager.isNewer("v1.2.1-beta", "1.2.0"))
  }

  @Test
  fun `应该按缺失段补零比较版本`() {
    assertFalse(UpdateManager.isNewer("1.2", "1.2.0"))
    assertTrue(UpdateManager.isNewer("1.2.0.1", "1.2"))
  }

  @Test
  fun `应该拒绝空远程版本`() {
    assertFalse(UpdateManager.isNewer(null, "1.2.0"))
    assertFalse(UpdateManager.isNewer("", "1.2.0"))
  }

  @Test
  fun `应该拒绝含非数字段的非法版本`() {
    assertFalse(UpdateManager.isNewer("v1.x.0", "1.2.0"))
    assertFalse(UpdateManager.isNewer("1.9.x", "1.2.0"))
  }
}
