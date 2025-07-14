package com.earthpol.terrorism.tactic.tactics

import com.cjcrafter.foliascheduler.TaskImplementation
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import org.bukkit.command.CommandSender
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player

class SalmonTactic(override val plugin: Terrorism) : Tactic {
    override val name = "salmon"
    override val desc = "spawns a bunch of salmon"

    private val scheduler = plugin.scheduler

    override fun execute(sender: CommandSender, target: Player) {
        val location = target.location

        val salmonSpawned: MutableList<Entity> = ArrayList()

        repeat(15) {
            salmonSpawned.add(location.world.spawnEntity(location, EntityType.SALMON))
        }

        for (salmon in salmonSpawned) {
            scheduler.entity(salmon).runDelayed({ task: TaskImplementation<Void?>? ->
                if (salmon.isValid && !salmon.isDead) salmon.remove()
            }, 15 * 20L)
        }
    }
}
