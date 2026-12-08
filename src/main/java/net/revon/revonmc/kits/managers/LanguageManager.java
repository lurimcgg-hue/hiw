package net.revon.revonmc.kits.managers;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import net.revon.revonmc.kits.RevonKits;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Per-player language of the kits system (Arabic / English).
 * The choice is saved in plugins/RevonMC/kits-system/languages.yml, so it survives restarts
 * and works the same with the YAML and the MySQL player data modes.
 */
public class LanguageManager {

    public static final String EN = "en";
    public static final String AR = "ar";

    private final RevonKits plugin;
    private final Map<UUID, String> languages = new ConcurrentHashMap<>();

    public LanguageManager(RevonKits plugin) {
        this.plugin = plugin;
        load();
    }

    private File file() {
        return new File(plugin.getKitsFolder(), "languages.yml");
    }

    public void load() {
        languages.clear();
        File file = file();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (String key : yaml.getKeys(false)) {
            try {
                String lang = normalize(yaml.getString(key));
                if (lang != null) {
                    languages.put(UUID.fromString(key), lang);
                }
            } catch (IllegalArgumentException ignored) {
                // not a UUID, skip the line
            }
        }
    }

    public synchronized void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, String> entry : languages.entrySet()) {
            yaml.set(entry.getKey().toString(), entry.getValue());
        }
        try {
            File file = file();
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().log(Level.WARNING, "Could not save languages.yml", ex);
        }
    }

    /** "ar" / "en" from what a player typed (ar, arabic, عربي ... / en, english, انكليزي ...), or null if unknown. */
    public static String normalize(String input) {
        if (input == null) {
            return null;
        }
        String value = input.trim().toLowerCase(Locale.ROOT);
        switch (value) {
            case "ar":
            case "arabic":
            case "arab":
            case "عربي":
            case "عربى":
            case "عربية":
            case "العربية":
                return AR;
            case "en":
            case "eng":
            case "english":
            case "انكليزي":
            case "انجليزي":
            case "إنجليزي":
            case "انكليزية":
            case "انجليزية":
            case "الانجليزية":
            case "الإنجليزية":
                return EN;
            default:
                return null;
        }
    }

    /** Language used when a player never chose one (default_language in kits-system/config.yml). */
    public String getDefaultLanguage() {
        String configured = null;
        if (plugin.getConfigsManager() != null && plugin.getConfigsManager().getMainConfigManager() != null) {
            configured = plugin.getConfigsManager().getMainConfigManager().getConfig().getString("default_language", EN);
        }
        String lang = normalize(configured);
        return lang != null ? lang : EN;
    }

    public String getLanguage(CommandSender sender) {
        if (sender instanceof Player player) {
            return languages.getOrDefault(player.getUniqueId(), getDefaultLanguage());
        }
        return getDefaultLanguage();
    }

    public boolean isArabic(CommandSender sender) {
        return AR.equals(getLanguage(sender));
    }

    public void setLanguage(Player player, String lang) {
        languages.put(player.getUniqueId(), lang);
        save();
    }

    /** Switches between Arabic and English and returns the new language. */
    public String toggle(Player player) {
        String next = isArabic(player) ? EN : AR;
        setLanguage(player, next);
        return next;
    }

    /**
     * Translates one line of the GUI (item name, lore line, inventory title) into the language of the player.
     * The Arabic lines come from the "translations" list of messages_ar.yml; a line without translation is kept as is.
     */
    public String translate(CommandSender sender, String text) {
        if (text == null || text.isEmpty() || plugin.getConfigsManager() == null) {
            return text;
        }
        return plugin.getConfigsManager().getMessagesConfigManager().translate(getLanguage(sender), text);
    }
}
