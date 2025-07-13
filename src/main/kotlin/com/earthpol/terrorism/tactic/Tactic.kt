package com.earthpol.terrorism.tactic

import com.earthpol.terrorism.Terrorism
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

interface Tactic {

    val name: String

    val desc: String

    fun execute(sender: CommandSender, target: Player)

    val plugin: Terrorism
}
