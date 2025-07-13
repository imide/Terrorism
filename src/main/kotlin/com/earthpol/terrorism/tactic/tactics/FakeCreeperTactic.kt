package com.earthpol.terrorism.tactic.tactics

import com.cjcrafter.foliascheduler.TaskImplementation
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import org.bukkit.command.CommandSender
import org.bukkit.entity.Creeper
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player

class FakeCreeperTactic(override val plugin: Terrorism) : Tactic {
    override val name = "fakecreeper"
    override val desc = "spawns a charged creeper for 3 seconds so it doesnt blow up"

    private val scheduler = plugin.scheduler

    override fun execute(sender: CommandSender, target: Player) {
        val location = target.location

        val creeper: Creeper = location.world.spawnEntity(location, EntityType.CREEPER).apply {
            if (this is Creeper) isPowered = true
        } as Creeper

        scheduler.entity(creeper).runDelayed({ task: TaskImplementation<Void?>? ->
            if (!creeper.isDead) creeper.remove()
        }, 20)
    }
}
