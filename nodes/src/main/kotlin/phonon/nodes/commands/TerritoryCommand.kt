/**
 * Commands for viewing territory, alias of /nodes territory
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
import phonon.nodes.objects.TerritoryId

/**
 * @command /territory
 * View territory info
 * 
 * @subcommand /territory [id]
 * View info about territory from id
 */
public class TerritoryCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[TerritoryCommand] Executing: /territory ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            // if command sender was player, print territory info of current location
            val territory = if ( args.size < 1 ) {
                Nodes.logger?.info("[TerritoryCommand] No arguments, looking up territory at player location")
                
                val player = if ( sender is Player ) sender else null
                if ( player != null ) {
                    val loc = player.getLocation()
                    val getTerritory = Nodes.getTerritoryFromBlock(loc.x.toInt(), loc.z.toInt())

                    Nodes.logger?.info("[TerritoryCommand] Player at (${loc.x.toInt()}, ${loc.z.toInt()})")
                    Message.print(sender, "Territory at current location:")
                    Message.print(sender, "(Other usage: \"/territory [id]\")")

                    if ( getTerritory == null ) {
                        Nodes.logger?.info("[TerritoryCommand] No territory at location (${loc.x.toInt()}, ${loc.z.toInt()})")
                        Message.error(sender, "No territory at current location")
                        return true
                    }

                    Nodes.logger?.info("[TerritoryCommand] Found territory ${getTerritory.id} at player location")
                    getTerritory
                }
                // console user, just print territory count
                else {
                    Nodes.logger?.info("[TerritoryCommand] Console sender, printing territory count")
                    Message.print(sender, "Territories: ${Nodes.getTerritoryCount()}")
                    Message.print(sender, "Usage: \"/territory [id]\"")
                    Message.print(sender, "(This is intended to only be used ingame)")
                    return true
                }
            }
            else {
                // parse input as id
                val territoryId = args[0]
                Nodes.logger?.info("[TerritoryCommand] Looking up territory by id: $territoryId")
                
                val getTerritory = args[0].toIntOrNull()?.let { id -> Nodes.territories[TerritoryId(id)] }
                if ( getTerritory == null ) {
                    Nodes.logger?.warning("[TerritoryCommand] Invalid territory id: $territoryId")
                    Message.error(sender, "Invalid territory id \"${args[0]}\"")
                    return true
                }

                Nodes.logger?.info("[TerritoryCommand] Found territory ${getTerritory.id}")
                getTerritory
            }

            // print territory info
            Nodes.logger?.info("[TerritoryCommand] Printing info for territory ${territory.id}")
            territory.printInfo(sender)
            territory.printResources(sender)

            Nodes.logger?.info("[TerritoryCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[TerritoryCommand] EXCEPTION executing /territory ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[TerritoryCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[TerritoryCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[TerritoryCommand] Stack trace:")
            e.printStackTrace()
            
            // Notify sender of error
            sender.sendMessage("${ChatColor.RED}[Nodes] Internal error executing command: ${e.message}")
            sender.sendMessage("${ChatColor.RED}[Nodes] Check server logs for details")
            
            return false
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<String>): List<String> {      
        return listOf()
    }
}