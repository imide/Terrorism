package com.earthpol.terrorism.command.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Optional
import co.aikar.commands.annotation.Syntax
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.koin.core.annotation.Single

@Suppress("Unused")
@CommandAlias("terror|terrorize")
@CommandPermission("com.earthpol.terrorism.use")
@Description("Beings to 'terrorize' another player. Picks a random tactic if none is specified.")
@Single
class TerrorizeCommand(
    val plugin: Terrorism
) : BaseCommand() {
    private var tacticsList: List<Tactic> = plugin.tactics.getAllTactics()
    private var tacticsNameList: List<String> = tacticsList.map { it.name }

    @Default
    @CommandCompletion("@players @tactics")
    @Syntax("<player> [tactic]")
    fun handle(
        target: String,
        @Optional tacticName: String?,
        sender: CommandSender
    ) {
        if (sender !is org.bukkit.entity.Player) {
            sender.sendMessage(Component.text("You cannot run this command from console."))
            return
        }

        val targetUser = plugin.server.getPlayer(target)

        if (targetUser == null) {
            sender.sendMessage(Component.text("Player '$target' not found!", NamedTextColor.RED))
            return
        }

        val tacticToExecute: Tactic = when {
            tacticName == null -> plugin.tactics.getRandomTactic()
            tacticsNameList.contains(tacticName) -> plugin.tactics.getTactic(tacticName)
            !tacticsNameList.contains(tacticName) -> {
                sender.sendMessage(
                    Component.text(
                        "Tactic '$tacticName' not found!",
                        NamedTextColor.RED
                    )
                )
                plugin.logger.warning("Tactic '$tacticName' not found! Sender: ${sender.name}, Target: $target")
                return
            }
            else -> return
        }

        tacticToExecute.execute(targetUser)
        sender.sendMessage(
            Component.text(
                "Successfully executed tactic '${tacticToExecute.name}' on $target.",
                NamedTextColor.GREEN
            )
        )
        return
    }
}
