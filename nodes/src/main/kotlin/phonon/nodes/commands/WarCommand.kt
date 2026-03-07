/**
 * Commands for declaring war on other towns, nations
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
import phonon.nodes.objects.Nation
import phonon.nodes.objects.Town
import phonon.nodes.utils.string.filterTownOrNation
import phonon.nodes.war.Truce

/**
 * @command /war
 * Declare war on a town or nation
 * 
 * @subcommand /war [town]
 * Declares war on a town
 * 
 * @subcommand /war [nation]
 * Declares war on a nation
 */
public class WarCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, cmd: Command, commandLabel: String, args: Array<String>): Boolean {
        try {
            // Log command entry
            Nodes.logger?.info("[WarCommand] Executing: /war ${args.joinToString(" ")} | Sender: ${sender.name}")
            
            // no args, print help
            if ( args.size == 0 ) {
                Nodes.logger?.info("[WarCommand] No arguments, printing war info and help")
                Nodes.war.printInfo(sender, false)
                printHelp(sender)
                return true
            }

            if ( !(sender is Player) ) {
                Nodes.logger?.warning("[WarCommand] Non-player sender tried to declare war")
                return true
            }

            val player: Player = sender
            val resident = Nodes.getResident(player)
            if ( resident == null ) {
                Nodes.logger?.warning("[WarCommand] Player ${player.name} has no resident data")
                return true
            }

            val town = resident.town
            if ( town == null ) {
                Nodes.logger?.info("[WarCommand] Player ${player.name} has no town")
                Message.error(player, "You do not belong to a town")
                return true
            }

            val nation = town.nation
            if ( nation !== null && town !== nation.capital ) {
                Nodes.logger?.info("[WarCommand] Town ${town.name} is not capital of nation ${nation.name}")
                Message.error(player, "Only the nation's capital town can declare war")
                return true
            }

            if ( resident !== town.leader && !town.officers.contains(resident) ) {
                Nodes.logger?.info("[WarCommand] Player ${player.name} is not leader/officer of town ${town.name}")
                Message.error(player, "Only the leader and officers can declare war")
                return true
            }

            // parse target
            Nodes.logger?.info("[WarCommand] Parsing war target: ${args.joinToString(" ")}")
            parseTownOrNationName(player, args, town, nation)

            Nodes.logger?.info("[WarCommand] Command completed successfully")
            return true
            
        } catch (e: Exception) {
            // Log full error with stack trace
            Nodes.logger?.severe("[WarCommand] EXCEPTION executing /war ${args.joinToString(" ")} by ${sender.name}")
            Nodes.logger?.severe("[WarCommand] Error class: ${e.javaClass.name}")
            Nodes.logger?.severe("[WarCommand] Error message: ${e.message}")
            Nodes.logger?.severe("[WarCommand] Stack trace:")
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
        Message.print(sender, "${ChatColor.BOLD}[Nodes] War commands:")
        Message.print(sender, "/war [town]${ChatColor.WHITE}: Declare war on a town")
        Message.print(sender, "/war [nation]${ChatColor.WHITE}: Declare war on a nation")
        return
    }

    private fun parseTownOrNationName(player: Player, args: Array<String>, town: Town, townNation: Nation?) {
        val target = args[0]

        // 1. try war on nation
        var enemyNation = Nodes.nations.get(target)
        if ( enemyNation !== null ) {
            declareWar(player, town, enemyNation.capital, townNation, enemyNation)
            return
        }

        // 2. try war on town
        //    if town has nation, auto declare war on nation
        val enemyTown = Nodes.towns.get(target)
        if ( enemyTown !== null ) {
            if ( enemyTown === town ) {
                Message.error(player, "You cannot declare war on yourself")
                return
            }

            enemyNation = enemyTown.nation
            if ( enemyNation !== null ) {
                declareWar(player, town, enemyNation.capital, townNation, enemyNation)
            }
            else {
                declareWar(player, town, enemyTown, townNation, enemyNation)
            }
            return
        }
        
        Message.error(player, "Town or nation \"${target}\" does not exist")
    }

    // tries to declare war on another town
    private fun declareWar(player: Player, town: Town, enemy: Town, townNation: Nation?, enemyNation: Nation?) {
        // cannot declare war on self
        if ( town === enemy ) {
            Message.error(player, "You cannot declare war on yourself")
            return
        }

        // cannot war allies or truce
        if ( town.allies.contains(enemy) || enemy.allies.contains(town) ) {
            Message.error(player, "You cannot declare war on an ally")
            return
        }
        if ( Truce.contains(town, enemy) ) {
            Message.error(player, "You are in a truce with ${enemy.name}")
            return
        }

        // check if already in war
        if ( town.enemies.contains(enemy) || enemy.enemies.contains(town) ) {
            Message.error(player, "You are already at war with ${enemy.name}")
            return
        }

        // make enemies
        val result = Nodes.addEnemy(town, enemy)
        if ( result.isSuccess ) {
            if ( townNation !== null ) {
                if ( enemyNation !== null ) {
                    if ( townNation === enemyNation ) {
                        Message.broadcast("${ChatColor.DARK_RED}${ChatColor.BOLD}${town.name} has declared war on ${enemy.name}!")
                    }
                    else {
                        Message.broadcast("${ChatColor.DARK_RED}${ChatColor.BOLD}${townNation.name} has declared war on ${enemyNation.name}!")
                    }
                }
                else {
                    Message.broadcast("${ChatColor.DARK_RED}${ChatColor.BOLD}${townNation.name} has declared war on ${enemy.name}!")
                }
            }
            else {
                if ( enemyNation !== null ) {
                    Message.broadcast("${ChatColor.DARK_RED}${ChatColor.BOLD}${town.name} has declared war on ${enemyNation.name}!")
                }
                else {
                    Message.broadcast("${ChatColor.DARK_RED}${ChatColor.BOLD}${town.name} has declared war on ${enemy.name}!")
                }
            }
        }

    }

}