package com.earthpol.terrorism.tactics

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

interface Tactic {

    val name: String

    val desc: String

    fun execute(sender: CommandSender, target: Player)
}
