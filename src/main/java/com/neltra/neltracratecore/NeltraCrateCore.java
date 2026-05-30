package com.neltra.neltracratecore;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class NeltraCrateCore extends JavaPlugin {

    private static NeltraCrateCore instance;
    private CrateManager crateManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        crateManager = new CrateManager(this);

        // Đăng ký PlaceholderAPI nếu có
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new CratePlaceholder(this).register();
            getLogger().info("Đã kết nối PlaceholderAPI! Dùng %neltracratecore_<api>%");
        }

        getLogger().info("=================================");
        getLogger().info(" NeltraCrateCore v1.0.0 enabled!");
        getLogger().info(" Crates: " + crateManager.getAllCrateNames());
        getLogger().info("=================================");
    }

    @Override
    public void onDisable() {
        if (crateManager != null) crateManager.saveBalances();
        getLogger().info("NeltraCrateCore disabled.");
    }

    // ─────────────────────────────────────────────────
    //  COMMAND: /neltracratecore give <api> <player> <amount>
    // ─────────────────────────────────────────────────

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("neltracratecore")) return false;

        if (!sender.hasPermission("neltracratecore.admin")) {
            sender.sendMessage(color(getConfig().getString("messages.no-permission",
                "&c[NeltraCrateCore] Bạn không có quyền dùng lệnh này!")));
            return true;
        }

        // /ncc reload
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            crateManager.reload();
            sender.sendMessage("§a[NeltraCrateCore] §fĐã reload config!");
            return true;
        }

        // /ncc give <api> <player> <amount>
        if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            String apiName   = args[1].toLowerCase();
            String playerName = args[2];
            String amountStr  = args[3];

            // Kiểm tra crate tồn tại
            if (!crateManager.isCrateRegistered(apiName)) {
                sender.sendMessage(color(getConfig().getString("messages.crate-not-found",
                    "&c[NeltraCrateCore] Crate API '{api}' không tồn tại.")
                    .replace("{api}", apiName)));
                return true;
            }

            // Kiểm tra số lượng
            int amount;
            try {
                amount = Integer.parseInt(amountStr);
                if (amount <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                sender.sendMessage(color(getConfig().getString("messages.invalid-amount",
                    "&c[NeltraCrateCore] Số lượng phải là số nguyên dương.")));
                return true;
            }

            // Kiểm tra player
            Player target = Bukkit.getPlayer(playerName);
            if (target == null) {
                sender.sendMessage(color(getConfig().getString("messages.player-not-found",
                    "&c[NeltraCrateCore] Không tìm thấy player '{player}'.")
                    .replace("{player}", playerName)));
                return true;
            }

            // Give crate
            crateManager.giveCrate(target.getUniqueId(), apiName, amount);

            // Thông báo cho admin
            sender.sendMessage(color(getConfig().getString("messages.give-success",
                "&a[NeltraCrateCore] &fĐã cho &e{player} &fx&e{amount} &fcrate &e{api}&f.")
                .replace("{player}", target.getName())
                .replace("{amount}", String.valueOf(amount))
                .replace("{api}", apiName)));

            // Thông báo cho player nhận
            target.sendMessage(color(getConfig().getString("messages.give-notify",
                "&a[NeltraCrateCore] &fBạn nhận được &ex{amount} &fcrate &e{api}&f!")
                .replace("{amount}", String.valueOf(amount))
                .replace("{api}", apiName)));

            return true;
        }

        // Usage
        sender.sendMessage(color(getConfig().getString("messages.usage",
            "&c[NeltraCrateCore] Dùng: /neltracratecore give <api> <player> <amount>")));
        sender.sendMessage("§7  /ncc give <api> <player> <amount>");
        sender.sendMessage("§7  /ncc reload");
        sender.sendMessage("§7Crate APIs hiện tại: §e" + crateManager.getAllCrateNames());
        return true;
    }

    // ─────────────────────────────────────────────────
    //  UTILS
    // ─────────────────────────────────────────────────

    private String color(String s) {
        return s == null ? "" : s.replace("&", "§");
    }

    public static NeltraCrateCore getInstance() {
        return instance;
    }

    public CrateManager getCrateManager() {
        return crateManager;
    }
}
