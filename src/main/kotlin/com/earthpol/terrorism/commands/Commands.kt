package com.earthpol.terrorism.commands

import co.aikar.commands.PaperCommandManager
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactics.TacticManager
import org.koin.core.annotation.Single
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
@Single
class Commands(val plugin: Terrorism) {

    val commandManager: PaperCommandManager = PaperCommandManager(plugin)
    init {
        commandManager.enableUnstableAPI("brigadier")
        commandManager.enableUnstableAPI("help")

        loadKoinModules(
            module {
                single { this@Commands }
            }
        )

        registerCommands()
    }

    private fun registerCommands() {
        setOf(
            KbStickCommand(),
            TerrorizeCommand(),
//            ConfigCommands()
        ).forEach(commandManager::registerCommand)
    }
}
