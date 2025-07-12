package com.earthpol.terrorism.tactic.tactics

import com.earthpol.terrorism.tactic.Tactic
import org.bukkit.Sound
import org.bukkit.command.CommandSender
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class BatTrickTactic : Tactic {
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

    override val name = "battrick"
    override val desc = "spawns a bunch of bats"

    override fun execute(sender: CommandSender, target: Player) {
        val location = target.location

        // play weird noise
        target.playSound(location, Sound.BLOCK_ANVIL_FALL, 1.0f, 0.5f)

        val bats: MutableList<Entity?> = ArrayList()

        repeat(10) {
            bats.add(location.world.spawnEntity(location.add(0.0, 1.0, 0.0), EntityType.BAT))
        }

        scheduler.schedule({
            for (bat in bats) {
                if (bat != null && !bat.isDead) {
                    bat.remove()
                }
            }
        }, 10, TimeUnit.SECONDS)
    }
}
