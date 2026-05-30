package com.neltra.neltracratecore;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

/**
 * PlaceholderAPI Expansion cho NeltraCrateCore.
 *
 * Placeholder: %neltracratecore_<apiName>%
 * Ví dụ:       %neltracratecore_common%    -> "5"
 *              %neltracratecore_legendary% -> "0"
 */
public class CratePlaceholder extends PlaceholderExpansion {

    private final NeltraCrateCore plugin;

    public CratePlaceholder(NeltraCrateCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "neltracratecore";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Neltra";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        // Giữ expansion sau khi PlaceholderAPI reload
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "0";

        // params = phần sau "neltracratecore_"
        // Ví dụ: %neltracratecore_common% -> params = "common"
        String apiName = params.toLowerCase();

        int amount = plugin.getCrateManager().getBalance(player.getUniqueId(), apiName);
        return String.valueOf(amount);
    }
}
