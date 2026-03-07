/**
 * Contains all command executors to join/leave
 * ingame chat channels
 */

package phonon.nodes.commands

import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import phonon.nodes.Nodes
import phonon.nodes.Message
import phonon.nodes.objects.Resident
import phonon.nodes.chat.*
import phonon.nodes.utils.string.*

// toggle chat mode then print message
private fun toggleChatMode(player: Player, resident: Resident, chatMode: ChatMode) {

    val newChatMode = Nodes.toggleChatMode(resident, chatMode)
    
    when ( newChatMode ) {
        ChatMode.GLOBAL -> Message.print(player, "${ChatColor.BOLD}Now talking in global chat")
        ChatMode.TOWN -> Message.print(player, "${ChatColor.DARK_AQUA}${ChatColor.BOLD}Now talking in town chat")
        ChatMode.NATION -> Message.print(player, "${ChatColor.GOLD}${ChatColor.BOLD}Now talking in nation chat")
        ChatMode.ALLY -> Message.print(player, "${ChatColor.GREEN}${ChatColor.BOLD}Now talking in ally chat")
    }

}

// list of /gc subcommands, used for onTabComplete
private val globalChatSubcommands: List<String> = listOf(
    "join",
    "unmute",
    "mute",
    "leave"
)

/**
 * @command /globalchat (or /gc)
 * Set chat to global
 * 
 * @subcommand /globalchat mute
 * Mute global chat
 * 
 * @subcommand /globalchat unmute
 * Enable global chat
 */
public class GlobalChatCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[GlobalChatCommand] Executing: /globalchat ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            if ( !(sender is Player) ) {
                Nodes.logger?.warning("[GlobalChatCommand] Non-player sender tried to use /globalchat")
                return true
            }

            val player: Player = sender
            val resident = Nodes.getResident(player)
            if ( resident == null ) {
                Nodes.logger?.warning("[GlobalChatCommand] Player ${player.name} has no resident data")
                return true
            }

            // no args, toggle chat mode
            if ( args.size == 0 ) {
                Nodes.logger?.info("[GlobalChatCommand] Toggling chat mode to GLOBAL for ${player.name}")
                toggleChatMode(player, resident, ChatMode.GLOBAL)
            }
            else {
                val subcommand = args[0].lowercase()
                Nodes.logger?.info("[GlobalChatCommand] Executing subcommand: $subcommand")
                
                // parse subcommand
                when ( subcommand ) {
                    "join" -> enableChannel(sender)
                    "unmute" -> enableChannel(sender)
                    "leave" -> disableChannel(sender)
                    "mute" -> disableChannel(sender)
                    else -> {
                        Nodes.logger?.warning("[GlobalChatCommand] Invalid subcommand: $subcommand")
                        Message.error(player, "Invalid command")
                    }
                }
            }

            Nodes.logger?.info("[GlobalChatCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[GlobalChatCommand] EXCEPTION executing /globalchat ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[GlobalChatCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[GlobalChatCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[GlobalChatCommand] Stack trace:")
            e.printStackTrace()
            
            // Notify sender of error
            sender.sendMessage("${ChatColor.RED}[Nodes] Internal error executing command: ${e.message}")
            sender.sendMessage("${ChatColor.RED}[Nodes] Check server logs for details")
            
            return false
        }
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<String>): List<String> {
        if ( args.size == 1 ) {
            return filterByStart(globalChatSubcommands, args[0])
        }

        return listOf()
    }

    private fun enableChannel(player: Player) {
        Chat.enableGlobalChat(player)
        Message.print(player, "Enabled global chat")
    }

    private fun disableChannel(player: Player) {
        Chat.disableGlobalChat(player)
        Message.print(player, "Muted global chat")
    }
}

/**
 * @command /townchat (or /tc)
 * Set chat to town members only
 */
public class TownChatCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[TownChatCommand] Executing: /townchat ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            if ( !(sender is Player) ) {
                Nodes.logger?.warning("[TownChatCommand] Non-player sender tried to use /townchat")
                return true
            }

            val player: Player = sender
            val resident = Nodes.getResident(player)
            if ( resident == null ) {
                Nodes.logger?.warning("[TownChatCommand] Player ${player.name} has no resident data")
                return true
            }

            // no args, toggle chat mode
            if ( args.size == 0 ) {
                Nodes.logger?.info("[TownChatCommand] Toggling chat mode to TOWN for ${player.name}")
                toggleChatMode(player, resident, ChatMode.TOWN)
            }
            else {
                val subcommand = args[0].lowercase()
                Nodes.logger?.info("[TownChatCommand] Executing subcommand: $subcommand")
                
                // parse subcommand
                when ( subcommand ) {
                    "leave" -> leaveChannel(sender)
                    else -> {
                        Nodes.logger?.warning("[TownChatCommand] Invalid subcommand: $subcommand")
                        Message.error(player, "Invalid command")
                    }
                }
            }

            Nodes.logger?.info("[TownChatCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[TownChatCommand] EXCEPTION executing /townchat ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[TownChatCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[TownChatCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[TownChatCommand] Stack trace:")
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

    private fun leaveChannel(player: Player) {
        // TODO
    }
}

/**
 * @command /nationchat (or /nc)
 * Set chat to all members of nation.
 */
public class NationChatCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[NationChatCommand] Executing: /nationchat ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            if ( !(sender is Player) ) {
                Nodes.logger?.warning("[NationChatCommand] Non-player sender tried to use /nationchat")
                return true
            }

            val player: Player = sender
            val resident = Nodes.getResident(player)
            if ( resident == null ) {
                Nodes.logger?.warning("[NationChatCommand] Player ${player.name} has no resident data")
                return true
            }

            // no args, toggle chat mode
            if ( args.size == 0 ) {
                Nodes.logger?.info("[NationChatCommand] Toggling chat mode to NATION for ${player.name}")
                toggleChatMode(player, resident, ChatMode.NATION)
            }
            else {
                val subcommand = args[0].lowercase()
                Nodes.logger?.info("[NationChatCommand] Executing subcommand: $subcommand")
                
                // parse subcommand
                when ( subcommand ) {
                    "leave" -> leaveChannel(sender)
                    else -> {
                        Nodes.logger?.warning("[NationChatCommand] Invalid subcommand: $subcommand")
                        Message.error(player, "Invalid command")
                    }
                }
            }

            Nodes.logger?.info("[NationChatCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[NationChatCommand] EXCEPTION executing /nationchat ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[NationChatCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[NationChatCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[NationChatCommand] Stack trace:")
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

    private fun leaveChannel(player: Player) {
        // TODO
    }
}

/**
 * @command /allychat (or /ac)
 * Set chat to town and all allied towns.
 */
public class AllyChatCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[AllyChatCommand] Executing: /allychat ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            if ( !(sender is Player) ) {
                Nodes.logger?.warning("[AllyChatCommand] Non-player sender tried to use /allychat")
                return true
            }

            val player: Player = sender
            val resident = Nodes.getResident(player)
            if ( resident == null ) {
                Nodes.logger?.warning("[AllyChatCommand] Player ${player.name} has no resident data")
                return true
            }

            // no args, toggle chat mode
            if ( args.size == 0 ) {
                Nodes.logger?.info("[AllyChatCommand] Toggling chat mode to ALLY for ${player.name}")
                toggleChatMode(player, resident, ChatMode.ALLY)
            }
            else {
                val subcommand = args[0].lowercase()
                Nodes.logger?.info("[AllyChatCommand] Executing subcommand: $subcommand")
                
                // parse subcommand
                when ( subcommand ) {
                    "leave" -> leaveChannel(sender)
                    else -> {
                        Nodes.logger?.warning("[AllyChatCommand] Invalid subcommand: $subcommand")
                        Message.error(player, "Invalid command")
                    }
                }
            }

            Nodes.logger?.info("[AllyChatCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[AllyChatCommand] EXCEPTION executing /allychat ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[AllyChatCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[AllyChatCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[AllyChatCommand] Stack trace:")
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

    private fun leaveChannel(player: Player) {
        // TODO
    }
}
