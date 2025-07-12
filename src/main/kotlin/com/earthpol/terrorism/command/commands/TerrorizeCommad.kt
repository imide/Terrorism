package com.earthpol.terrorism.command.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.HelpCommand
import co.aikar.commands.annotation.Name
import co.aikar.commands.annotation.Optional
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.koin.core.annotation.Single

@Suppress("Unused")
@CommandAlias("terror|terrorize")
@CommandPermission("terrorism.use")
@Description("Beings to 'terrorize' another player. Picks a random tactic if none is specified.")
@Single
class TerrorizeCommand(
    val plugin: Terrorism
) : BaseCommand() {
    private var tacticsList: List<Tactic> = plugin.tactics.getAllTactics()
    private var tacticsNameList: List<String> = tacticsList.map { it.name }

    @Default
    @CommandCompletion("@players @tactics")
    private fun handle(
        sender: CommandSender,
        target: Player,
        @Optional tacticName: String?
    ) {
        var tacticToExecute: Tactic

        if (tacticName != null && tacticsNameList.contains(tacticName)) {
            tacticToExecute = plugin.tactics.getTactic(tacticName)
        } else {
            tacticToExecute = plugin.tactics.getRandomTactic()
        }

        tacticToExecute.execute(sender, target)
        sender.sendMessage(
            Component.text(
                "Successfully executed tactic '${tacticToExecute.name}' on ${target.name}.",
                NamedTextColor.GREEN
            )
        )
        return
    }

    @CommandAlias("tactics|tactics list|list")
    @CommandPermission("terrorism.use")
    @Description("Lists all registered tactics")
    private fun handle(sender: CommandSender, @Optional @Name("page") page: Int = 1) {
        val tactics = tacticsList
    }

}
