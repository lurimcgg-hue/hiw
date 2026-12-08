package net.revon.revonmc.kits.configs;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import net.revon.revonmc.kits.RevonKits;
import net.revon.revonmc.kits.configs.model.CommonConfig;
import net.revon.revonmc.kits.managers.LanguageManager;
import net.revon.revonmc.kits.managers.MessagesManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessagesConfigManager {

    private RevonKits plugin;
    private CommonConfig configFile;
    private CommonConfig configFileAr;
    private final Map<String,String> translationsAr = new HashMap<>();

    public MessagesConfigManager(RevonKits plugin){
        this.plugin = plugin;
        this.configFile = new CommonConfig("messages.yml",plugin,null, false);
        this.configFile.registerConfig();
        this.configFileAr = new CommonConfig("messages_ar.yml",plugin,null, false);
        this.configFileAr.registerConfig();
        checkUpdate();
    }

    public void configure(){
        FileConfiguration config = configFile.getConfig();

        //Configure messages
        MessagesManager msgManager = new MessagesManager();
        msgManager.setTimeSeconds(config.getString("seconds"));
        msgManager.setTimeMinutes(config.getString("minutes"));
        msgManager.setTimeHours(config.getString("hours"));
        msgManager.setTimeDays(config.getString("days"));
        msgManager.setPrefix(config.getString("prefix"));
        msgManager.setRequirementsMessageStatusSymbolTrue(config.getString("requirementsMessageStatusSymbolTrue"));
        msgManager.setRequirementsMessageStatusSymbolFalse(config.getString("requirementsMessageStatusSymbolFalse"));
        msgManager.setCooldownPlaceholderReady(config.getString("cooldownPlaceholderReady"));

        this.plugin.setMessagesManager(msgManager);

        loadTranslations();
    }

    /** Reads the "translations" list of messages_ar.yml (from: original GUI text, to: Arabic text). */
    private void loadTranslations(){
        translationsAr.clear();
        List<Map<?,?>> list = getConfig(LanguageManager.AR).getMapList("translations");
        for(Map<?,?> entry : list){
            Object from = entry.get("from");
            Object to = entry.get("to");
            if(from != null && to != null){
                translationsAr.put(from.toString(),to.toString());
            }
        }
    }

    /** Translation of one GUI line for a language, or the same text if there is none. */
    public String translate(String lang,String text){
        if(LanguageManager.AR.equals(lang)){
            String translated = translationsAr.get(text);
            if(translated != null){
                return translated;
            }
        }
        return text;
    }

    public void saveConfig(){
        configFile.saveConfig();
    }

    public boolean reloadConfig(){
        if(!configFile.reloadConfig() || !configFileAr.reloadConfig()){
            return false;
        }
        configure();
        return true;
    }

    /** Default (English) messages. */
    public FileConfiguration getConfig(){
        return configFile.getConfig();
    }

    /** Messages in the language of this player. A key missing from messages_ar.yml falls back to messages.yml. */
    public FileConfiguration getConfig(CommandSender sender){
        LanguageManager languageManager = plugin.getLanguageManager();
        return getConfig(languageManager != null ? languageManager.getLanguage(sender) : LanguageManager.EN);
    }

    public FileConfiguration getConfig(String lang){
        if(LanguageManager.AR.equals(lang)){
            FileConfiguration arabic = configFileAr.getConfig();
            arabic.setDefaults(configFile.getConfig());
            return arabic;
        }
        return configFile.getConfig();
    }

    public void checkUpdate(){
        Path pathConfig = Paths.get(configFile.getRoute());
        try{
            String text = new String(Files.readAllBytes(pathConfig));
            if(!text.contains("commandPreviewOtherCorrect:")){
                getConfig().set("onlyPlayerCommand", "&cOnly a player can use this command.");
                getConfig().set("commandPreviewOtherCorrect", "&aPreviewing kit &7%kit% &ato &e%player%&a.");
                saveConfig();
            }
            if(!text.contains("kitResetCorrectAll:")){
                getConfig().set("kitResetCorrectAll", "&aKit &7%kit% &areset for &7all players&a!");
                saveConfig();
            }
            if(!text.contains("commandOpenError:")){
                getConfig().set("commandOpenError", "&cYou need to use: &7/kit open <inventory> <player>");
                getConfig().set("inventoryNotExists", "&cThat inventory doesn't exists.");
                saveConfig();
            }
            if(!text.contains("commandPreviewError:")){
                getConfig().set("commandPreviewError", "&cYou need to use: &7/kit preview <kit>");
                getConfig().set("kitPreviewDisabled", "&cKit preview is disabled.");
                saveConfig();
            }
            if(!text.contains("languageChanged:")){
                getConfig().set("languageChanged", "&aLanguage changed to &eEnglish&a.");
                getConfig().set("languageInvalid", "&cYou need to use: &e/kit lang <en|ar>");
                saveConfig();
            }
            if(!text.contains("pluginCriticalErrors:")){
                getConfig().set("pluginCriticalErrors", "&cThe plugin has detected some errors. Check them using &7/kit verify");
                saveConfig();
            }

        }catch(IOException e){
            e.printStackTrace();
        }
    }
}
