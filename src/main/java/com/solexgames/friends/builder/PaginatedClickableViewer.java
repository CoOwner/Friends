package com.solexgames.friends.builder;

import com.google.common.base.Preconditions;

import com.solexgames.friends.util.Clickable;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import rip.mine.pivot.util.CC;

import java.util.List;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

public class PaginatedClickableViewer {

    private final int resultsPerPage;
    private final String resultsFor;

    public PaginatedClickableViewer(int resultsPerPage, String resultsFor) {
        Preconditions.checkArgument(resultsPerPage > 0);

        this.resultsFor = resultsFor;
        this.resultsPerPage = resultsPerPage;
    }

    public void display(Player sender, int page, List<Clickable> results) {
        if (results.size() == 0) {
            sender.sendMessage(ChatColor.RED + "There aren't any results for " + ChatColor.YELLOW + this.resultsFor + ChatColor.RED + "!");
        } else {
            final int maxPages = results.size() / this.resultsPerPage + 1;

            if (page > 0 && page <= maxPages) {
                sender.sendMessage(CC.PRIMARY + "=== " + CC.SECONDARY + "Showing all " + CC.PRIMARY + this.resultsFor + CC.SECONDARY + ". " + CC.PRIMARY + "===");

                for (int i = this.resultsPerPage * (page - 1); i < this.resultsPerPage * page && i < results.size(); ++i) {
                    sender.spigot().sendMessage(results.get(i).asComponents());
                }

                sender.sendMessage(CC.SECONDARY + "Showing page " + CC.PRIMARY + page + CC.SECONDARY + " of " + CC.PRIMARY + maxPages + CC.SECONDARY + " (" + CC.PRIMARY + results.size() + CC.SECONDARY + " results).");
            } else {
                sender.sendMessage(ChatColor.RED + "Error: The page matching " + ChatColor.YELLOW + page + ChatColor.RED + " does not exist.");
            }
        }
    }
}
