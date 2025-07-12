package com.earthpol.terrorism.command

import co.aikar.commands.PaperCommandManager
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.command.commands.KbStickCommand
import com.earthpol.terrorism.command.commands.TacticsCommand
import com.earthpol.terrorism.command.commands.TerrorizeCommand
import org.koin.core.annotation.Single
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
@Single
class Commands(
    private val plugin: Terrorism,
) {
    val commandManager: PaperCommandManager = PaperCommandManager(plugin)
    init {
        var tacticsNameList: List<String> = plugin.tactics.getAllTactics().map { it.name }

        commandManager.enableUnstableAPI("brigadier")
        commandManager.enableUnstableAPI("help")

        commandManager.commandCompletions.registerAsyncCompletion("tactics", {
            return@registerAsyncCompletion tacticsNameList
        })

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
            TerrorizeCommand(plugin),
            TacticsCommand(plugin),
//            ConfigCommands()
        ).forEach(commandManager::registerCommand)
    }
}
