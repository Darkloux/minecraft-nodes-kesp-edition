/**
 * Commands for breaking alliance with other towns, nations
 */

package phonon.nodes.commands

import org.bukkit.ChatColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player
import phonon.nodes.Message
import phonon.nodes.Nodes
import phonon.nodes.constants.ErrorNotAllies
import phonon.nodes.objects.Nation
import phonon.nodes.objects.Town
import phonon.nodes.utils.string.filterTownOrNation

/**
 * @command /unally
 * Break alliances with towns or nations
 * 
 * @subcommand /unally [town]
 * Break alliance with a town
 * 
 * @subcommand /unally [nation]
 * Break alliance with a nation
 */
public class UnallyCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[UnallyCommand] Executing: /unally ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            // no args, print help
            if ( args.size == 0 ) {
                Nodes.logger?.info("[UnallyCommand] No arguments, printing help")
                printHelp(sender)
                return true
            }

            if ( !(sender is Player) ) {
                Nodes.logger?.warning("[UnallyCommand] Non-player sender tried to use /unally")
                return true
            }

            val player: Player = sender
            val resident = Nodes.getResident(player)
            if ( resident == null ) {
                Nodes.logger?.warning("[UnallyCommand] Player ${player.name} has no resident data")
                return true
            }
            
            val town = resident.town
            if ( town == null ) {
                Nodes.logger?.info("[UnallyCommand] Player ${player.name} has no town")
                return true
            }

            val nation = town.nation
            if ( nation !== null && town !== nation.capital ) {
                Nodes.logger?.info("[UnallyCommand] Town ${town.name} is not capital of nation ${nation.name}")
                Message.error(player, "Only the nation's capital town can offer/accept alliances")
                return true
            }

            if ( resident !== town.leader && !town.officers.contains(resident) ) {
                Nodes.logger?.info("[UnallyCommand] Player ${player.name} is not leader/officer of town ${town.name}")
                Message.error(player, "Only the leader and officers can offer/accept alliances")
                return true
            }

            Nodes.logger?.info("[UnallyCommand] Parsing unally target: ${args.joinToString(" ")}")
            parseTownOrNationName(player, args, town, nation)

            Nodes.logger?.info("[UnallyCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[UnallyCommand] EXCEPTION executing /unally ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[UnallyCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[UnallyCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[UnallyCommand] Stack trace:")
            e.printStackTrace()
            
            // Notify sender of error
            sender.sendMessage("${ChatColor.RED}[Nodes] Internal error executing command: ${e.message}")
            sender.sendMessage("${ChatColor.RED}[Nodes] Check server logs for details")
            
            return false
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<String>): List<String> {
        if ( args.size > 0 ) {
            return filterTownOrNation(args[0])
        }
        
        return listOf()
    }

    private fun printHelp(sender: CommandSender) {
        Message.print(sender, "[Nodes] Ally commands:")
        Message.print(sender, "/ally [town]${ChatColor.WHITE}: Offer/accept alliance with town")
        Message.print(sender, "/ally [nation]${ChatColor.WHITE}: Offer/accept alliance with nation")
        Message.print(sender, "/unally [town]${ChatColor.WHITE}: Break alliance with town")
        Message.print(sender, "/unally [nation]${ChatColor.WHITE}: Break alliance with nation")
        return
    }

    private fun parseTownOrNationName(player: Player, args: Array<String>, town: Town, townNation: Nation?) {
        val target = args[0]

        // 1. try nation
        var otherNation = Nodes.nations.get(target)
        if ( otherNation !== null ) {
            breakAlliance(player, town, otherNation.capital, townNation, otherNation)
            return
        }

        // 2. try town
        //    if town has nation, use nation
        val otherTown = Nodes.towns.get(target)
        if ( otherTown !== null ) {
            otherNation = otherTown.nation
            if ( otherNation !== null ) {
                breakAlliance(player, town, otherNation.capital, townNation, otherNation)
            }
            else {
                breakAlliance(player, town, otherTown, townNation, otherNation)
            }
            return
        }
        
        Message.error(player, "Town or nation \"${target}\" does not exist")
    }

    // break alliance with other side
    private fun breakAlliance(player: Player, town: Town, other: Town, townNation: Nation?, otherNation: Nation?) {
        if ( town === other ) {
            Message.error(player, "You cannot make a peace treaty with yourself.")
            return
        }

        val result = Nodes.removeAlly(town, other)
        if ( result.isSuccess ) {
            // add truce period
            Nodes.addTruce(town, other)

            // broadcast message
            val thisSide = if ( townNation !== null ) {
                townNation.name
            } else {
                town.name
            }

            val otherSide = if ( otherNation !== null ) {
                otherNation.name
            } else {
                other.name
            }
            
            Message.print(player, "${ChatColor.DARK_RED}${ChatColor.BOLD}${thisSide} has ended its alliance with ${otherSide}")
        }
        else {
            when ( result.exceptionOrNull() ) {
                ErrorNotAllies -> Message.error(player, "You are not allied with this town or nation")
            }
        }
    }
    
}
