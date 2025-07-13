package com.earthpol.terrorism.tactic.tactics

import com.cjcrafter.foliascheduler.TaskImplementation
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType

class FakeLevitationTactic(override val plugin: Terrorism) : Tactic {
    private val scheduler = plugin.scheduler

    override val name = "levitation"
    override val desc = "Fakes max levitation for a few seconds"

    override fun execute(sender: CommandSender, target: Player) {
        // store the original location so we can safely tp the player back
        val location = target.location

        // execute max levitation
        target.addPotionEffect(
            PotionEffect(
                PotionEffectType.LEVITATION,
                80,
                255 // 4 seconds
            )
        )

        scheduler.region(location).runDelayed({ task: TaskImplementation<Void?>? ->
            target.clearActivePotionEffects()

            target.teleportAsync(location)

            target.sendMessage(
                Component.text("jk lol", NamedTextColor.GREEN)
            )
        }, 2 * 20L)
    }
}
