package com.swordfish.lemuroid.app.shared.startup

import android.content.Context
import androidx.startup.Initializer
import androidx.work.WorkManager
import androidx.work.WorkManagerInitializer
import com.swordfish.lemuroid.app.shared.library.LibraryIndexScheduler
import timber.log.Timber

class MainProcessInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.i("Requested initialization of main process tasks")

        // 纯单机：清除旧版本残留的所有联网后台任务。
        // 带网络约束的任务在联网时会触发 WorkManager 的网络状态跟踪，
        // 而本版本不声明网络权限，正是联网闪退的根因。
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork("SaveSyncWorkPeriodic")
        workManager.cancelUniqueWork("SaveSyncWork")
        workManager.cancelUniqueWork(LibraryIndexScheduler.CORE_UPDATE_WORK_ID)
        LibraryIndexScheduler.cancelCoreUpdate(context)
        LibraryIndexScheduler.scheduleCoreUpdate(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> =
        listOf(WorkManagerInitializer::class.java, DebugInitializer::class.java)
}
