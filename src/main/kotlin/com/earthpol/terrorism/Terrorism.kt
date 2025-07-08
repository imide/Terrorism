package com.earthpol.terrorism

import com.earthpol.terrorism.commands.Commands
import com.earthpol.terrorism.tactics.TacticManager
import org.bukkit.plugin.java.JavaPlugin
import org.koin.core.component.KoinComponent
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class Terrorism :
    JavaPlugin(),
    KoinComponent {
    companion object {
        lateinit var instance: JavaPlugin
        private lateinit var commands: Commands

        private lateinit var tactics: TacticManager
    }

    override fun onEnable() {
        instance = this

        config.addDefault("enabled", true)
        config.options().copyDefaults(true)
        saveConfig()

        if (!config.getBoolean("enabled")) {
            logger.warning("Plugin disabled via config, shutting down...")
            instance.server.pluginManager.disablePlugin(this)
        }

        val module = module {
            single { this@Terrorism }
            single { this@Terrorism.logger }
        }

        startKoin {
            modules(module)
        }

        commands = Commands(this)
        tactics = TacticManager(this)
    }

    override fun onDisable() {
        stopKoin()
    }
}
