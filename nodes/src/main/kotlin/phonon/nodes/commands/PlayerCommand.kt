/**
 * Commands for viewing town's truces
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
import phonon.nodes.utils.string.filterResident

/**
 * @command /truce
 * Print list of player's town's truces and list of times
 */
public class PlayerCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[PlayerCommand] Executing: /player ${args.joinToString(" ")} | Sender: ${sender.name}")

            // no args, use sender's town
            if ( args.size == 0 ) {
                Nodes.logger?.info("[PlayerCommand] No arguments, showing sender's player info")
                
                if ( sender is Player ) {
                    val resident = Nodes.getResident(sender)
                    if (resident != null) {
                        Nodes.logger?.info("[PlayerCommand] Printing info for player ${sender.name}")
                        resident.printInfo(sender)
                    } else {
                        Nodes.logger?.warning("[PlayerCommand] Player ${sender.name} has no resident data")
                    }
                } else {
                    Nodes.logger?.warning("[PlayerCommand] Non-player sender tried to use /player with no arguments")
                    Message.error(sender, "Usage: \"/player name\" to print player info")
                }
            }
            // parse player name
            else if ( args.size >= 1 ) {
                val playerName = args[0]
                Nodes.logger?.info("[PlayerCommand] Looking up player: $playerName")
                
                val resident = Nodes.getResidentFromName(playerName)
                if ( resident != null ) {
                    Nodes.logger?.info("[PlayerCommand] Printing info for player $playerName")
                    resident.printInfo(sender)
                }
                else {
                    Nodes.logger?.warning("[PlayerCommand] Invalid player name: $playerName")
                    Message.error(sender, "Invalid player name \"${args[0]}\"")
                }
            }

            Nodes.logger?.info("[PlayerCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[PlayerCommand] EXCEPTION executing /player ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[PlayerCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[PlayerCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[PlayerCommand] Stack trace:")
            e.printStackTrace()
            
            // Notify sender of error
            sender.sendMessage("${ChatColor.RED}[Nodes] Internal error executing command: ${e.message}")
            sender.sendMessage("${ChatColor.RED}[Nodes] Check server logs for details")
            
            return false
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<String>): List<String> {
        if ( args.size == 1 ) {
            return filterResident(args[0])
        }
        
        return listOf()
    }

}