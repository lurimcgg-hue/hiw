package net.revon.revonmc.kits.utils;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import net.revon.revonmc.kits.RevonKits;
import net.revon.revonmc.kits.api.PlayerKitsAPI;
import net.revon.revonmc.kits.managers.MessagesManager;

import java.util.ArrayList;

public class OtherUtils {

    public static boolean isNew() {
        ServerVersion serverVersion = RevonKits.serverVersion;
        if(serverVersion.serverVersionGreaterEqualThan(serverVersion,ServerVersion.v1_16_R1)){
            return true;
        }
        return false;
    }

    public static boolean isLegacy() {
        ServerVersion serverVersion = RevonKits.serverVersion;
        if(serverVersion.serverVersionGreaterEqualThan(serverVersion,ServerVersion.v1_13_R1)) {
            return false;
        }
        return true;
    }

    // 1.20+
    public static boolean isTrimNew() {
        ServerVersion serverVersion = RevonKits.serverVersion;
        if(serverVersion.serverVersionGreaterEqualThan(serverVersion,ServerVersion.v1_20_R1)) {
            return true;
        }else {
            return false;
        }
    }

    /** Time text with the units (s/m/h/d) of the language of the player. */
    public static String getTime(long seconds, MessagesManager msgManager, CommandSender sender) {
        RevonKits plugin = PlayerKitsAPI.getPlugin();
        if(plugin != null && plugin.getConfigsManager() != null && plugin.getLanguageManager() != null){
            FileConfiguration messages = plugin.getConfigsManager().getMessagesConfigManager().getConfig(sender);
            return format(seconds,
                    messages.getString("seconds",msgManager.getTimeSeconds()),
                    messages.getString("minutes",msgManager.getTimeMinutes()),
                    messages.getString("hours",msgManager.getTimeHours()),
                    messages.getString("days",msgManager.getTimeDays()));
        }
        return getTime(seconds,msgManager);
    }

    public static String getTime(long seconds, MessagesManager msgManager) {
        return format(seconds,msgManager.getTimeSeconds(),msgManager.getTimeMinutes(),
                msgManager.getTimeHours(),msgManager.getTimeDays());
    }

    private static String format(long seconds, String unitSeconds, String unitMinutes, String unitHours, String unitDays) {
        long totalMinWait = seconds/60;
        long totalHourWait = totalMinWait/60;
        long totalDayWait = totalHourWait/24;
        String time = "";
        if(seconds > 59){
            seconds = seconds - 60*totalMinWait;
        }
        if(seconds > 0) {
            time = seconds+unitSeconds;
        }
        if(totalMinWait > 59){
            totalMinWait = totalMinWait - 60*totalHourWait;
        }
        if(totalMinWait > 0){
            time = totalMinWait+unitMinutes+" "+time;
        }
        if(totalHourWait > 23) {
            totalHourWait = totalHourWait - 24*totalDayWait;
        }
        if(totalHourWait > 0){
            time = totalHourWait+unitHours+" " + time;
        }
        if(totalDayWait > 0) {
            time = totalDayWait+unitDays+" " + time;
        }

        if(time.endsWith(" ")) {
            time = time.substring(0, time.length()-1);
        }

        return time;
    }

    public static Color getFireworkColorFromName(String colorName) {
        try {
            return (Color) Color.class.getDeclaredField(colorName).get(Color.class);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String replaceGlobalVariables(String text, Player player, RevonKits plugin) {
        if(player == null){
            return text;
        }
        text = text.replace("%player%",player.getName());
        if(plugin.getDependencyManager().isPlaceholderAPI()) {
            text = PlaceholderAPI.setPlaceholders(player, text);
        }

        return text;
    }

    public static void addRangeToList(int min,int max, ArrayList<Integer> list){
        for(int i=min;i<=max;i++){
            list.add(i);
        }
    }
}
