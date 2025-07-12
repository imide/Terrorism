package com.earthpol.terrorism.tactic.tactics

import com.earthpol.terrorism.tactic.Tactic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class FakeLevitationTactic : Tactic {
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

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

        scheduler.schedule({
            target.clearActivePotionEffects()

            target.teleport(location)

            target.sendMessage(
                Component.text("jk lol", NamedTextColor.GREEN)
            )
        }, 2, TimeUnit.SECONDS)
    }
}
