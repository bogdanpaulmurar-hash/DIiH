package ro.diih.app

import android.app.Application
import ro.diih.app.notif.Notif
import ro.diih.app.work.Jobs

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Notif.createChannels(this)
        Jobs.schedulePeriodic(this)
    }
}
