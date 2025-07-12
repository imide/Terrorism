package com.earthpol.terrorism.command.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Name
import co.aikar.commands.annotation.Optional
import co.aikar.commands.annotation.Syntax
import com.earthpol.terrorism.Terrorism
import com.earthpol.terrorism.tactic.Tactic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.command.CommandSender

class TacticsCommand(
    val plugin: Terrorism
) : BaseCommand() {
    private var tacticsList: List<Tactic> = plugin.tactics.getAllTactics()

    @CommandAlias("tactics|tactics list|list")
    @CommandPermission("terrorism.use")
    @CommandCompletion("range:1-10")
    @Syntax("[page]")
    @Description("Lists all registered tactics")
    private fun handle(sender: CommandSender, @Optional @Name("page") page: Int = 1) {
        val tactics = tacticsList

        if (tacticsList.isEmpty()) {
            sender.sendMessage(
                Component.text("No tactics are currently registered.", NamedTextColor.RED)
            )
            return
        }

        showPaginatedList(sender, tactics, page)
    }

    private fun showPaginatedList(sender: CommandSender, tactics: List<Tactic>, page: Int) {
        val sortedTactics = tactics.sortedBy { it.name }
        val totalPages = (sortedTactics.size + 5 - 1) / 5
        val actualPage = page.coerceIn(1, totalPages)

        val startIndex = (actualPage - 1) * 5
        val endIndex = (startIndex + 5).coerceAtMost(sortedTactics.size)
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
                            ))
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
    }

    private fun showNav(sender: CommandSender, currentPage: Int, totalPages: Int) {
        val navigation = Component.text("[ ", NamedTextColor.GRAY)

        if (currentPage > 1) {
            navigation.append(
                Component.text("← Previous", NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand("/tactics ${currentPage - 1}"))
                    .hoverEvent(HoverEvent.showText(Component.text("Go to page ${currentPage - 1}", NamedTextColor.GRAY)))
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
            totalPages <= 5 -> (1..totalPages).toList()
            currentPage <= 3 -> (1..4).toList() + listOf(totalPages)
            currentPage >= totalPages - 2 -> listOf(1) + ((totalPages - 3)..totalPages).toList()
            else -> listOf(1, currentPage - 1, currentPage, currentPage + 1, totalPages)
        }
    }
}