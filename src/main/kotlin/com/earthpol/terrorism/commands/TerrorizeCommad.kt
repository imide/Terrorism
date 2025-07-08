package com.earthpol.terrorism.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Optional
import co.aikar.commands.annotation.Syntax
import com.earthpol.terrorism.tactics.TacticManager
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
@Suppress("Unused")
@CommandAlias("terror|terrorize")
@CommandPermission("terrorism.use")
@Description("Beings to 'terrorize' another player. Picks a random tactic if none is specified.")
class TerrorizeCommand : BaseCommand(), KoinComponent {

    val tacticManager: TacticManager by inject()

    @Default
    @CommandCompletion("@players @tactics")
    private fun handle(
        sender: CommandSender,
        target: Player,
        @Optional tacticName: String?
    ) {
        val tacticToExecute =
            if (tacticName == null || tacticName.isEmpty()) {
                // getting random tactic
                tacticManager.getRandomTactic()
            } else {
                tacticManager.getTactic(tacticName)
            }

        if (tacticToExecute == null) {
            sender.sendMessage(Component.text("There is no tactic to execute."))
            return
        }

        tacticToExecute.execute(sender, target)
        sender.sendMessage(
            Component.text(
                "Successfully executed tactic '${tacticToExecute.name} on ${target.name}.",
                NamedTextColor.GREEN
            )
        )
        return
    }
}
