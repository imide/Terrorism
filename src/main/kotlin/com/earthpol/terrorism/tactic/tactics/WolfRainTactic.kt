package com.earthpol.terrorism.tactic.tactics

import com.cjcrafter.foliascheduler.TaskImplementation
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player

class WolfRainTactic(override val plugin: Terrorism) : Tactic {
    private val scheduler = plugin.scheduler

    override val name: String = "wolfrain"
    override val desc: String = "rain down wolves"

    override fun execute(sender: CommandSender, target: Player) {
        // Play weird sound (sound tbd)

        // store the spawned dogs
        val wolves: MutableList<Entity> = ArrayList()

        var location: Location = target.location

        for (ignored in 0..10) {
            // Follow the player
            location = target.location
            wolves.add(location.world.spawnEntity(location.add(0.0, 20.0, 0.0), EntityType.WOLF))
        }

        for (wolf in wolves) {
            scheduler.entity(wolf).runDelayed(
                { task: TaskImplementation<Void?>? ->
                    if (wolf.isValid && !wolf.isDead) {
                        wolf.remove()
                    }

                },
                12 * 20L
            )
        }
    }
}
