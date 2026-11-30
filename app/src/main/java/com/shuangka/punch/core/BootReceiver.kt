package com.shuangka.punch.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val ctx = context.applicationContext
            KeepAlive.beat(ctx, "开机")
            // 开机把闹钟重排一遍；省电模式下不拉常驻服务，等闹钟把自己叫醒
            KeepAlive.applyMode(ctx)
        }
    }
}
