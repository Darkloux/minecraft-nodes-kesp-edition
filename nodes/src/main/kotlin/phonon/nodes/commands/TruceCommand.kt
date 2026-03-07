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
import phonon.nodes.Config
import phonon.nodes.Message
import phonon.nodes.Nodes
import phonon.nodes.objects.Town
import phonon.nodes.utils.string.filterTown
import phonon.nodes.war.Truce

/**
 * @command /truce
 * Print list of player's town's truces and list of times
 */
public class TruceCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[TruceCommand] Executing: /truce ${args.joinToString(" ")} | Sender: ${sender.name}")

            // no args, use sender's town
            if ( args.size == 0 ) {
                Nodes.logger?.info("[TruceCommand] No arguments, showing sender's town truces")
                
                if ( !(sender is Player) ) {
                    Nodes.logger?.warning("[TruceCommand] Non-player sender tried to use /truce with no arguments")
                    return true
                }
        
                val player: Player = sender
                val resident = Nodes.getResident(player)
                if ( resident == null ) {
                    Nodes.logger?.warning("[TruceCommand] Player ${player.name} has no resident data")
                    return true
                }
                
                val town = resident.town
                if ( town == null ) {
                    Nodes.logger?.info("[TruceCommand] Player ${player.name} has no town")
                    Message.error(player, "You have no town")
                    return true
                }

                Nodes.logger?.info("[TruceCommand] Printing truces for town ${town.name}")
                printTownTruces(player, town)
            }
            // parse town name
            else if ( args.size >= 1 ) {
                val townName = args[0]
                Nodes.logger?.info("[TruceCommand] Looking up town: $townName")
                
                val town = Nodes.getTownFromName(townName)
                if ( town !== null ) {
                    Nodes.logger?.info("[TruceCommand] Printing truces for town ${town.name}")
                    printTownTruces(sender, town)

                    if ( sender is Player ) {
                        Message.print(sender, "Use \"/peace ${townName}\" to negotiate a treaty.")
                    }
                }
                else {
                    Nodes.logger?.warning("[TruceCommand] Town $townName does not exist")
                    Message.error(sender, "Town \"${townName}\" does not exist")
                }
            }

            Nodes.logger?.info("[TruceCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[TruceCommand] EXCEPTION executing /truce ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[TruceCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[TruceCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[TruceCommand] Stack trace:")
            e.printStackTrace()
            
            // Notify sender of error
            sender.sendMessage("${ChatColor.RED}[Nodes] Internal error executing command: ${e.message}")
            sender.sendMessage("${ChatColor.RED}[Nodes] Check server logs for details")
            
            return false
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<String>): List<String> {
        if ( args.size == 1 ) {
            return filterTown(args[0])
        }
        
        return listOf()
    }

    // print truce list to sender
    private fun printTownTruces(sender: CommandSender, town: Town) {
        val time = System.currentTimeMillis()

        Message.print(sender, "Truces with ${town.name}:")

        // get truce list
        val truceList = Truce.get(town)
        for ( townPair in truceList ) {
            val startTime = Truce.truces.get(townPair)
            if ( startTime !== null ) {
                val remainingTime = Config.trucePeriod - (time - startTime)
                
                val remainingTimeString = if ( remainingTime > 0 ) {
                    val hour: Long = remainingTime/3600000L
                    val min: Long = 1L + (remainingTime - hour * 3600000L)/60000L
                    "${hour}hr ${min}min"
                }
                else {
                    "0hr 0min"
                }

                val otherTownName = if ( town === townPair.town1 ) {
                    townPair.town2.name
                } else {
                    townPair.town1.name
                }

                Message.print(sender, "- ${otherTownName}${ChatColor.WHITE}: ${remainingTimeString}")
            }
        }
    }
}