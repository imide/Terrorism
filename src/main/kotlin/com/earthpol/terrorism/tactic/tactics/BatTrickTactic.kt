package com.earthpol.terrorism.tactic.tactics

import com.cjcrafter.foliascheduler.TaskImplementation
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import org.bukkit.Sound
import org.bukkit.command.CommandSender
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player

class BatTrickTactic(override val plugin: Terrorism) : Tactic {
    private val scheduler = plugin.scheduler

    override val name = "battrick"
    override val desc = "spawns a bunch of bats"

    override fun execute(sender: CommandSender, target: Player) {
        val location = target.location

        // play weird noise
        target.playSound(location, Sound.BLOCK_ANVIL_FALL, 1.0f, 0.5f)

        val bats: MutableList<Entity> = ArrayList()

        repeat(10) {
            bats.add(location.world.spawnEntity(location.add(0.0, 1.0, 0.0), EntityType.BAT))
        }

        for (bat in bats) {
            scheduler.entity(bat).runDelayed({ task: TaskImplementation<Void?>? ->
                if (bat.isValid && !bat.isDead) bat.remove()
            }, 10 * 20L)
        }
    }
}
