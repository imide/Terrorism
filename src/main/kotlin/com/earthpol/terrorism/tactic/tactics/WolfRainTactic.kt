package com.earthpol.terrorism.tactic.tactics

import com.earthpol.terrorism.tactic.Tactic
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class WolfRainTactic : Tactic {
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

    override val name: String = "wolfrain"
    override val desc: String = "rain down wolves"

    override fun execute(sender: CommandSender, target: Player) {
        // Play weird sound (sound tbd)

        // store the spawned dogs
        val wolves: MutableList<Entity?> = ArrayList()

        for (ignored in 0..10) {
            // Follow the player
            val location: Location = target.location
            wolves.add(location.world.spawnEntity(location.add(0.0, 20.0, 0.0), EntityType.WOLF))
        }

        scheduler.schedule({
            for (wolf in wolves) {
                if (wolf != null && !wolf.isDead) {
                    wolf.remove()
                }
            }
        }, 12, TimeUnit.SECONDS)
    }
}
