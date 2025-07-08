package com.earthpol.terrorism.tactics

import com.earthpol.terrorism.Terrorism
import org.bukkit.command.CommandSender
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player

class WolfRainTactic(val plugin: Terrorism) : Tactic {
    override val name: String = "wolfrain"
    override val desc: String = "rain down wolves"

    override fun execute(sender: CommandSender, target: Player) {
        val world = target.world


        for (i in 1..10) { // TODO: Custom amounts maybe?
            val spawnLocation = target.location.add(0.0, 25.0, 0.0)
            world.spawnEntity(spawnLocation, EntityType.WOLF)
        }
    }
}
