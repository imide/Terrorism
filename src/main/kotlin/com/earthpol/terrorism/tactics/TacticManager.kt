package com.earthpol.terrorism.tactics

import com.earthpol.terrorism.Terrorism
import org.koin.core.annotation.Single
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

@Single
class TacticManager(val plugin: Terrorism) {
    private val tactics: MutableMap<String, Tactic> = mutableMapOf()

    init {
        loadKoinModules(
            module {
                single { this@TacticManager }
            }
        )

        registerTactics()
    }

    private fun registerTactics() {
        setOf(
            WolfRainTactic(plugin)
        ).forEach { tactic ->
            tactics.put(tactic.name, tactic)
            plugin.logger.info("Registered Tactic ${tactic.name}")
        }
    }

    fun getTactic(name: String): Tactic? = tactics[name.lowercase()]

    fun getTacticNames(): List<String> = tactics.keys.toList()

    fun getRandomTactic(): Tactic? {
        if (tactics.isEmpty()) {
            return null // i dont know how the fuck but whatever
        }

        return tactics.values.random()
    }
}
