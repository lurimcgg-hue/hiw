package net.revon.revonmc;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /combat test [player]  - shows the combat mark (action bar) so staff can check how it looks.
 * /combat status         - tells if you are in combat.
 */
public final class CombatCommand implements CommandExecutor, TabCompleter {

    private static final String PERM_TEST = "revon.combat.test";
    private static final String PERM_TEST_OTHERS = "revon.combat.test.others";

    private final RevonMC plugin;

    public CombatCommand(RevonMC plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "test" -> test(sender, args);
            case "status" -> status(sender);
            default -> plugin.send(sender, "combat-test-usage");
        }
        return true;
    }

    private void test(CommandSender sender, String[] args) {
        if (!sender.hasPermission(PERM_TEST)) {
            plugin.send(sender, "no-permission");
            return;
        }
        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission(PERM_TEST_OTHERS)) {
                plugin.send(sender, "no-permission-others");
                return;
            }
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                plugin.send(sender, "combat-test-offline", "{player}", args[1]);
                return;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            plugin.send(sender, "combat-test-usage");
            return;
        }
        if (!plugin.combat().startTest(target)) {
            plugin.send(sender, "combat-disabled");
            return;
        }
        plugin.send(sender, "combat-test-started",
                "{player}", target.getName(), "{time}", String.valueOf(plugin.combat().getCombatTime()));
    }

    private void status(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.send(sender, "combat-test-usage");
            return;
        }
        plugin.send(sender, plugin.combat().isTagged(player) ? "combat-status-in" : "combat-status-out");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String typed = args[0].toLowerCase(Locale.ROOT);
            if (sender.hasPermission(PERM_TEST) && "test".startsWith(typed)) {
                out.add("test");
            }
            if ("status".startsWith(typed)) {
                out.add("status");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("test") && sender.hasPermission(PERM_TEST_OTHERS)) {
            String typed = args[1].toLowerCase(Locale.ROOT);
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.getName().toLowerCase(Locale.ROOT).startsWith(typed)) {
                    out.add(online.getName());
                }
            }
        }
        return out;
    }
}
