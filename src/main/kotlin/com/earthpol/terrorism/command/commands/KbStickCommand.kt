package com.earthpol.terrorism.command.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

@Suppress("Unused")
@CommandAlias("kbstick|knockbackstick")
@CommandPermission("com.earthpol.terrorism.use")
class KbStickCommand : BaseCommand() {
    @Default
    fun handle(sender: CommandSender) {
        if (sender !is Player) {
            sender.sendMessage(Component.text("You cannot run this command from console."))
            return
        }
        val player = sender

        val kbStick = ItemStack(Material.STICK)
        kbStick.addUnsafeEnchantment(Enchantment.KNOCKBACK, 255)

        kbStick.editMeta { meta ->
            meta.displayName(
                Component.text("funny stick")
            )
        }

        player.inventory.addItem(kbStick)
        player.sendMessage(Component.text("Gave you a knockback stick. have fun"))

        return
    }
}
