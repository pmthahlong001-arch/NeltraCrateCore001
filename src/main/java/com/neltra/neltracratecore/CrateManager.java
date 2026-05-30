package com.neltra.neltracratecore;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Quản lý tất cả crate types và số lượng crate của từng player.
 * Balance lưu tại: plugins/NeltraCrateCore/data/balances.yml
 *
 * Cấu trúc balances.yml:
 *   <UUID>:
 *     common: 5
 *     legendary: 2
 */
public class CrateManager {

    private final NeltraCrateCore plugin;

    // API name (lowercase) -> display name
    private final Map<String, String> registeredCrates = new LinkedHashMap<>();

    // UUID -> (apiName -> amount)
    private final Map<String, Map<String, Integer>> playerBalances = new HashMap<>();

    private File balancesFile;
    private FileConfiguration balancesConfig;

    public CrateManager(NeltraCrateCore plugin) {
        this.plugin = plugin;
        reload();
    }

    // ─────────────────────────────────────────────────
    //  RELOAD
    // ─────────────────────────────────────────────────

    public void reload() {
        loadCratesFromConfig();
        loadBalances();
    }

    private void loadCratesFromConfig() {
        registeredCrates.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("crates");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            String display = section.getString(key + ".display-name", "&f" + key);
            registeredCrates.put(key.toLowerCase(), display);
        }
        plugin.getLogger().info("Đã load " + registeredCrates.size() + " crate type(s): " + registeredCrates.keySet());
    }

    private void loadBalances() {
        balancesFile = new File(plugin.getDataFolder(), "data/balances.yml");
        if (!balancesFile.exists()) {
            balancesFile.getParentFile().mkdirs();
            try { balancesFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        balancesConfig = YamlConfiguration.loadConfiguration(balancesFile);
        playerBalances.clear();

        for (String uuid : balancesConfig.getKeys(false)) {
            ConfigurationSection uuidSec = balancesConfig.getConfigurationSection(uuid);
            if (uuidSec == null) continue;
            Map<String, Integer> map = new HashMap<>();
            for (String crate : uuidSec.getKeys(false)) {
                map.put(crate.toLowerCase(), uuidSec.getInt(crate, 0));
            }
            playerBalances.put(uuid, map);
        }
    }

    public void saveBalances() {
        if (balancesConfig == null) return;
        for (String key : balancesConfig.getKeys(false)) balancesConfig.set(key, null);
        for (Map.Entry<String, Map<String, Integer>> entry : playerBalances.entrySet()) {
            for (Map.Entry<String, Integer> crate : entry.getValue().entrySet()) {
                balancesConfig.set(entry.getKey() + "." + crate.getKey(), crate.getValue());
            }
        }
        try { balancesConfig.save(balancesFile); } catch (IOException e) { e.printStackTrace(); }
    }

    // ─────────────────────────────────────────────────
    //  ĐĂNG KÝ CRATE (API cho plugin khác dùng)
    // ─────────────────────────────────────────────────

    /**
     * Đăng ký một loại crate mới bằng API.
     * Dùng bởi plugin khác: CrateManager.registerCrate("vote", "&eVote Crate");
     */
    public void registerCrate(String apiName, String displayName) {
        registeredCrates.putIfAbsent(apiName.toLowerCase(), displayName);
    }

    public boolean isCrateRegistered(String apiName) {
        return registeredCrates.containsKey(apiName.toLowerCase());
    }

    public String getDisplayName(String apiName) {
        return registeredCrates.getOrDefault(apiName.toLowerCase(), apiName);
    }

    public Set<String> getAllCrateNames() {
        return Collections.unmodifiableSet(registeredCrates.keySet());
    }

    // ─────────────────────────────────────────────────
    //  BALANCE
    // ─────────────────────────────────────────────────

    /**
     * Lấy số lượng crate của player theo API name.
     * Dùng cho: %neltracratecore_<apiName>%
     */
    public int getBalance(UUID playerUUID, String apiName) {
        Map<String, Integer> map = playerBalances.get(playerUUID.toString());
        if (map == null) return 0;
        return map.getOrDefault(apiName.toLowerCase(), 0);
    }

    /**
     * Cho crate: /neltracratecore give <api> <player> <amount>
     */
    public void giveCrate(UUID playerUUID, String apiName, int amount) {
        if (amount <= 0) return;
        playerBalances
            .computeIfAbsent(playerUUID.toString(), k -> new HashMap<>())
            .merge(apiName.toLowerCase(), amount, Integer::sum);
        saveBalances();
    }

    /**
     * Trừ crate (dùng khi player mở crate).
     * Trả về true nếu thành công, false nếu không đủ.
     */
    public boolean takeCrate(UUID playerUUID, String apiName, int amount) {
        if (amount <= 0) return false;
        int current = getBalance(playerUUID, apiName);
        if (current < amount) return false;
        playerBalances
            .computeIfAbsent(playerUUID.toString(), k -> new HashMap<>())
            .put(apiName.toLowerCase(), current - amount);
        saveBalances();
        return true;
    }

    /**
     * Set balance thẳng.
     */
    public void setBalance(UUID playerUUID, String apiName, int amount) {
        playerBalances
            .computeIfAbsent(playerUUID.toString(), k -> new HashMap<>())
            .put(apiName.toLowerCase(), Math.max(0, amount));
        saveBalances();
    }
}
