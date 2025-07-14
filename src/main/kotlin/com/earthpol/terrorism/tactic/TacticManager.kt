package com.earthpol.terrorism.tactic

import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.tactics.BatTrickTactic
import com.earthpol.terrorism.tactic.tactics.FakeCreeperTactic
import com.earthpol.terrorism.tactic.tactics.FakeLevitationTactic
import com.earthpol.terrorism.tactic.tactics.SalmonTactic
import com.earthpol.terrorism.tactic.tactics.WolfRainTactic
import org.koin.core.annotation.Single

@Single
class TacticManager(
    private val plugin: Terrorism,
) {
    private val tactics = mutableMapOf<String, Tactic>()
    fun register() {
        registerTactic(WolfRainTactic(plugin))
        registerTactic(BatTrickTactic(plugin))
        registerTactic(FakeLevitationTactic(plugin))
        registerTactic(FakeCreeperTactic(plugin))
        registerTactic(SalmonTactic(plugin))
        // TODO: add jh's 360 crossbow firework thing as a tactic
    }

    private fun registerTactic(tactic: Tactic) {
        tactics[tactic.name] = tactic
        plugin.logger.info { "Registered Tactic ${tactic.name}" }
    }

    fun getTactic(name: String): Tactic {
        return tactics[name]!!
    }

    fun getAllTactics(): List<Tactic> {
        return tactics.values.toList()
    }

    fun getRandomTactic(): Tactic {
        return tactics.values.random()
    }
}
