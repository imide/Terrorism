package com.earthpol.terrorism.command.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Name
import co.aikar.commands.annotation.Optional
import co.aikar.commands.annotation.Subcommand
import co.aikar.commands.annotation.Syntax
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.command.CommandSender
import org.koin.core.annotation.Single

@Suppress("Unused")
@Single
@CommandAlias("tactics")
@CommandPermission("com.earthpol.terrorism.use")
class TacticsCommand(
    val plugin: Terrorism
) : BaseCommand() {
    private var tacticsList: List<Tactic> = plugin.tactics.getAllTactics()

    @Description("Lists all registered tactics")
    @Default
    fun handle(sender: CommandSender, @Optional page: Int?) {
        val tactics = tacticsList

        if (tacticsList.isEmpty()) {
            sender.sendMessage(
                Component.text("No tactics are currently registered.", NamedTextColor.RED)
            )
            return
        }
        if (page == null) {
            showPaginatedList(sender, tactics, 1)
        } else {
            showPaginatedList(sender, tactics, page)
        }
    }

    @Subcommand("info")
    @CommandCompletion("@tactics")
    @Description("get detailed info about a specific tactic")
    @Syntax("<tactic>")
    fun handle(sender: CommandSender, @Name("tactic") tacticName: String) {
        val tactic = tacticsList.find { it.name == tacticName }
        if (tactic == null) {
            sender.sendMessage(
                Component.text("Tactic '", NamedTextColor.RED)
                    .append(Component.text(tacticName, NamedTextColor.YELLOW))
                    .append(Component.text("' not found!", NamedTextColor.RED))
            )
            return
        }

        sender.sendMessage(
            Component.text("=== Tactic Info ===", NamedTextColor.GOLD, TextDecoration.BOLD)
        )
        sender.sendMessage(
            Component.text("Name: ", NamedTextColor.GRAY)
                .append(Component.text(tactic.name, NamedTextColor.WHITE, TextDecoration.BOLD))
        )
        sender.sendMessage(
            Component.text("Description: ", NamedTextColor.GRAY)
                .append(Component.text(tactic.desc, NamedTextColor.WHITE))
        )
        sender.sendMessage(
            Component.text("Usage: ", NamedTextColor.GRAY)
                .append(Component.text("/terrorize <player> ${tactic.name}", NamedTextColor.WHITE))
        )
    }

    private fun showPaginatedList(sender: CommandSender, tactics: List<Tactic>, page: Int) {
        val sortedTactics = tactics.sortedBy { it.name }
        val totalPages = (sortedTactics.size + MAX_TACTICS_PER_PAGE - 1) / MAX_TACTICS_PER_PAGE
        val actualPage = page.coerceIn(1, totalPages)

        val startIndex = (actualPage - 1) * MAX_TACTICS_PER_PAGE
        val endIndex = (startIndex + MAX_TACTICS_PER_PAGE).coerceAtMost(sortedTactics.size)
        val tacticsOnPage = sortedTactics.subList(startIndex, endIndex)

        // main
        sender.sendMessage(
            Component.text("=== Registered Tactics ===", NamedTextColor.GOLD, TextDecoration.BOLD)
        )
        sender.sendMessage(
            Component.text("Page ", NamedTextColor.GRAY)
                .append(Component.text(actualPage.toString(), NamedTextColor.GREEN))
                .append(Component.text(" of ", NamedTextColor.GRAY))
                .append(Component.text(totalPages.toString(), NamedTextColor.GREEN))
                .append(Component.text(" | Total: ", NamedTextColor.GRAY))
                .append(Component.text(sortedTactics.size.toString(), NamedTextColor.GREEN))
                .append(Component.text(" tactics", NamedTextColor.GRAY))
        )
        sender.sendMessage(Component.empty())

        // tactic list
        tacticsOnPage.forEachIndexed { index, tactic ->
            val globalIndex = startIndex + index + 1
            sender.sendMessage(
                Component.text("$globalIndex. ", NamedTextColor.GREEN)
                    .append(
                        Component.text(tactic.name, NamedTextColor.WHITE, TextDecoration.BOLD)
                            .clickEvent(ClickEvent.runCommand("/tactics info ${tactic.name}"))
                            .hoverEvent(
                                HoverEvent.showText(
                                    Component.text("Click for more info", NamedTextColor.GRAY)
                                )
                            )
                    )
            )
            sender.sendMessage(
                Component.text("   ", NamedTextColor.GRAY)
                    .append(Component.text(tactic.desc, NamedTextColor.GRAY))
            )

            if (index < tacticsOnPage.size - 1) {
                sender.sendMessage(Component.empty())
            }
        }

        sender.sendMessage(Component.empty())

        showNav(actualPage, totalPages)

        // usage info
        sender.sendMessage(Component.empty())
        sender.sendMessage(
            Component.text("Usage: ", NamedTextColor.GRAY)
                .append(Component.text("/terrorize <player> <tactic>", NamedTextColor.WHITE))
        )

        sender.sendMessage(Component.text("Click tactic names for more info", NamedTextColor.DARK_GRAY))
    }

    private fun showNav(currentPage: Int, totalPages: Int) {
        val navigation = Component.text("[ ", NamedTextColor.GRAY)

        if (currentPage > 1) {
            navigation.append(
                Component.text("← Previous", NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand("/tactics ${currentPage - 1}"))
                    .hoverEvent(
                        HoverEvent.showText(Component.text("Go to page ${currentPage - 1}", NamedTextColor.GRAY))
                    )
            )
        } else {
            navigation.append(Component.text("← Previous", NamedTextColor.DARK_GRAY))
        }

        navigation.append(Component.text(" | ", NamedTextColor.GRAY))

        // page numbers
        val pageRange = getPageRange(currentPage, totalPages)
        pageRange.forEachIndexed { index, pageNum ->
            if (index > 0) {
                navigation.append(Component.text(" ", NamedTextColor.GRAY))
            }

            if (pageNum == currentPage) {
                navigation.append(
                    Component.text(pageNum.toString(), NamedTextColor.YELLOW, TextDecoration.BOLD)
                )
            } else {
                navigation.append()
            }
        }
    }
    private fun getPageRange(currentPage: Int, totalPages: Int): List<Int> {
        return when {
            totalPages <= MAX_TACTICS_PER_PAGE -> (1..totalPages).toList()
            currentPage <= 3 -> (1..4).toList() + listOf(totalPages)
            currentPage >= totalPages - 2 -> listOf(1) + ((totalPages - 3)..totalPages).toList()
            else -> listOf(1, currentPage - 1, currentPage, currentPage + 1, totalPages)
        }
    }

    companion object {
        private const val MAX_TACTICS_PER_PAGE = 5
    }
}
