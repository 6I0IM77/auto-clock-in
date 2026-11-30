package com.shuangka.punch.core

import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.shuangka.punch.R

/**
 * 控制中心（快捷设置）磁贴：点一下就把常驻服务重新拉起来 + 重排闹钟。
 * 被杀之后不用找 App 图标，下拉开关面板点一下就回来了（GKD 也是这个思路）。
 */
class PunchTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        render()
    }

    override fun onClick() {
        super.onClick()
        KeepAlive.beat(this, "磁贴点击")
        try {
            startService(
                Intent(this, PunchService::class.java)
                    .setAction(PunchService.ACTION_KEEPALIVE)
            )
        } catch (e: Exception) {
            // 被系统限制就在下面用调度兜底
        }
        PunchScheduler.scheduleAll(this)
        // 按当前模式复活：省电模式只补闹钟，常驻模式才拉前台服务
        KeepAlive.applyMode(this)
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        // 按需唤醒模式下不常驻也照样能到点干活，只要通道在就算「已就绪」
        val armed = com.shuangka.punch.data.PunchConfig.leanMode() ||
            KeepAlive.serviceAlive(this) || KeepAlive.accessibilityAlive(this)
        tile.label = "自动打卡"
        tile.subtitle = KeepAlive.statusText(this)
        tile.state = if (armed) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile)
        tile.updateTile()
    }
}
