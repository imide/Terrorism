package com.earthpol.terrorism

import com.earthpol.terrorism.command.Commands
import com.earthpol.terrorism.tactic.TacticManager
import com.github.Anon8281.universalScheduler.UniversalScheduler
import com.github.Anon8281.universalScheduler.scheduling.schedulers.TaskScheduler
import org.bukkit.plugin.java.JavaPlugin
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class Terrorism : JavaPlugin(), KoinComponent {
    private var scheduler: TaskScheduler? = null
    private lateinit var commands: Commands

    lateinit var tactics: TacticManager

    override fun onEnable() {
        scheduler = UniversalScheduler.getScheduler(this)

        config.addDefault("enabled", true)
        config.options().copyDefaults(true)
        saveConfig()

        if (!config.getBoolean("enabled")) {
            logger.warning("Plugin disabled via config, shutting down...")
            this.server.pluginManager.disablePlugin(this)
        }

        val module = module {
            single { this@Terrorism }
            single { this@Terrorism.logger }
            single { TacticManager(get()) }
        }

        startKoin {
            modules(module)
        }

        tactics = get<TacticManager>()

        tactics.register()
        commands = Commands(this)
    }

    override fun onDisable() {
        stopKoin()
    }
}
