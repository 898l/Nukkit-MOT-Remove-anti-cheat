package cn.nukkit.command.defaults;

import cn.nukkit.Player;
import cn.nukkit.cheat.CheatWhitelist;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.ConsoleCommandSender;
import cn.nukkit.command.data.CommandParamType;
import cn.nukkit.command.data.CommandParameter;
import cn.nukkit.form.element.ElementButton;
import cn.nukkit.form.response.FormResponseSimple;
import cn.nukkit.form.window.FormWindowSimple;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * /cheat - cheat whitelist. Anyone may query their own permissions (GUI);
 * OPs and console may grant/revoke per-feature permissions.
 */
public class CheatCommand extends Command {

    public CheatCommand(String name) {
        super(name, "开挂白名单：查询/管理开挂权限", "/cheat [gui|info [玩家]|grant <玩家> <权限>|revoke <玩家> <权限>|list|reload]");
        this.commandParameters.clear();
        this.commandParameters.put("default", new CommandParameter[]{
                new CommandParameter("action", CommandParamType.STRING, true),
                new CommandParameter("player", CommandParamType.STRING, true),
                new CommandParameter("permission", CommandParamType.STRING, true)
        });
    }

    private static boolean isAdmin(CommandSender sender) {
        return sender instanceof ConsoleCommandSender
                || (sender instanceof Player player && player.isOp());
    }

    private static String describe(String name, boolean isOp) {
        if (isOp) {
            return name + "：OP，全部权限（fly/noclip/speed/reach/nbt）";
        }
        Set<String> perms = CheatWhitelist.get(name);
        if (perms.isEmpty()) {
            return name + "：不在开挂白名单，无开挂权限";
        }
        StringBuilder out = new StringBuilder(name).append("：");
        for (String perm : CheatWhitelist.PERMISSIONS) {
            out.append("\n  ").append(CheatWhitelist.LABELS.get(perm)).append(" (").append(perm).append(")：")
                    .append(perms.contains(CheatWhitelist.ALL) || perms.contains(perm) ? "§a开" : "§c关").append("§r");
        }
        if (perms.contains(CheatWhitelist.ALL)) {
            out.append("\n  （all 全部）");
        }
        return out.toString();
    }

    private void openSelfGui(Player player) {
        StringBuilder content = new StringBuilder();
        if (player.isOp()) {
            content.append("你是 OP，全部开挂权限开启，且可以管理白名单。");
        } else {
            Set<String> perms = CheatWhitelist.get(player.getName());
            for (String perm : CheatWhitelist.PERMISSIONS) {
                content.append(CheatWhitelist.LABELS.get(perm)).append(" (").append(perm).append(")：")
                        .append(perms.contains(CheatWhitelist.ALL) || perms.contains(perm) ? "§a开" : "§c关").append("§r\n");
            }
            if (perms.isEmpty()) {
                content.append("\n你不在开挂白名单里。");
            }
        }
        FormWindowSimple form = new FormWindowSimple("开挂权限", content.toString());
        if (player.isOp()) {
            form.addButton(new ElementButton("管理白名单（选玩家）"));
            form.addHandler((p, formId) -> {
                FormResponseSimple simple = form.getResponse();
                if (simple != null && simple.getClickedButtonId() == 0) {
                    openAdminGui(p);
                }
            });
        }
        form.addButton(new ElementButton("关闭"));
        player.showFormWindow(form);
    }

    private void openAdminGui(Player admin) {
        List<Player> online = new ArrayList<>(admin.getServer().getOnlinePlayers().values());
        FormWindowSimple form = new FormWindowSimple("开挂白名单管理", "选择要管理的在线玩家：");
        for (Player target : online) {
            form.addButton(new ElementButton(target.getName() + (target.isOp() ? " (OP)" : "")));
        }
        form.addHandler((p, formId) -> {
            FormResponseSimple simple = form.getResponse();
            if (simple != null
                    && simple.getClickedButtonId() >= 0 && simple.getClickedButtonId() < online.size()) {
                openPlayerGui(p, online.get(simple.getClickedButtonId()).getName());
            }
        });
        admin.showFormWindow(form);
    }

    private void openPlayerGui(Player admin, String targetName) {
        Set<String> perms = CheatWhitelist.get(targetName);
        FormWindowSimple form = new FormWindowSimple("管理 " + targetName, "点击切换权限：");
        for (String perm : CheatWhitelist.PERMISSIONS) {
            boolean on = perms.contains(CheatWhitelist.ALL) || perms.contains(perm);
            form.addButton(new ElementButton((on ? "§a开 " : "§c关 ") + CheatWhitelist.LABELS.get(perm) + " (" + perm + ")"));
        }
        form.addButton(new ElementButton("全部开启 (all)"));
        form.addButton(new ElementButton("全部关闭"));
        form.addButton(new ElementButton("返回玩家列表"));
        form.addHandler((p, formId) -> {
            FormResponseSimple simple = form.getResponse();
            if (simple == null) {
                return;
            }
            int id = simple.getClickedButtonId();
            if (id >= 0 && id < CheatWhitelist.PERMISSIONS.size()) {
                String perm = CheatWhitelist.PERMISSIONS.get(id);
                boolean now = CheatWhitelist.toggle(targetName, perm);
                p.sendMessage("已" + (now ? "开启" : "关闭") + " " + targetName + " 的 " + perm);
                openPlayerGui(p, targetName);
            } else if (id == CheatWhitelist.PERMISSIONS.size()) {
                CheatWhitelist.grant(targetName, CheatWhitelist.ALL);
                p.sendMessage("已开启 " + targetName + " 的全部开挂权限");
                openPlayerGui(p, targetName);
            } else if (id == CheatWhitelist.PERMISSIONS.size() + 1) {
                CheatWhitelist.revoke(targetName, CheatWhitelist.ALL);
                p.sendMessage("已关闭 " + targetName + " 的全部开挂权限");
                openPlayerGui(p, targetName);
            } else if (id == CheatWhitelist.PERMISSIONS.size() + 2) {
                openAdminGui(p);
            }
        });
        admin.showFormWindow(form);
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        String action = args.length > 0 ? args[0].toLowerCase() : "gui";
        switch (action) {
            case "gui", "menu" -> {
                if (sender instanceof Player player) {
                    if (args.length > 1 && isAdmin(sender)) {
                        openPlayerGui(player, args[1]);
                    } else if (player.isOp() && args.length > 1 && args[1].equalsIgnoreCase("admin")) {
                        openAdminGui(player);
                    } else {
                        openSelfGui(player);
                    }
                } else {
                    sender.sendMessage(describe(sender.getName(), true));
                }
                return true;
            }
            case "info", "query", "check" -> {
                String target = args.length > 1 ? args[1] : sender.getName();
                boolean targetOp = sender.getServer().isOp(target);
                sender.sendMessage(describe(target, targetOp));
                return true;
            }
            case "list" -> {
                if (!isAdmin(sender)) {
                    sender.sendMessage("只有 OP/控制台可以查看白名单列表。用 /cheat 查自己。");
                    return true;
                }
                var all = CheatWhitelist.all();
                if (all.isEmpty()) {
                    sender.sendMessage("开挂白名单为空（OP 默认全开）。");
                } else {
                    all.forEach((name, perms) -> sender.sendMessage(name + ": " + String.join(", ", perms)));
                }
                return true;
            }
            case "grant", "add", "revoke", "remove", "reload", "enable", "disable", "on", "off" -> {
                if (!isAdmin(sender)) {
                    sender.sendMessage("只有 OP/控制台可以管理开挂白名单。");
                    return true;
                }
                if (action.equals("enable") || action.equals("on") || action.equals("disable") || action.equals("off")) {
                    boolean value = action.equals("enable") || action.equals("on");
                    CheatWhitelist.setEnabled(value);
                    sender.sendMessage(value ? "开挂白名单已启用：只有名单内玩家可以开挂" : "开挂白名单已关闭：所有人都可以开挂");
                    return true;
                }
                if (action.equals("reload")) {
                    CheatWhitelist.reload();
                    sender.sendMessage("已重新加载 cheat-whitelist.yml");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("用法：/cheat " + action + " <玩家> <fly|noclip|speed|reach|nbt|all>");
                    return true;
                }
                String perm = args[2].toLowerCase();
                if (!CheatWhitelist.PERMISSIONS.contains(perm) && !perm.equals(CheatWhitelist.ALL)) {
                    sender.sendMessage("未知权限 " + perm + "，可用：fly noclip speed reach nbt all");
                    return true;
                }
                boolean grant = action.equals("grant") || action.equals("add");
                boolean changed = grant ? CheatWhitelist.grant(args[1], perm) : CheatWhitelist.revoke(args[1], perm);
                sender.sendMessage(changed
                        ? "已" + (grant ? "授予" : "撤销") + " " + args[1] + " 的 " + perm + "（" + CheatWhitelist.LABELS.get(perm) + "）"
                        : args[1] + " 的 " + perm + " 本来就是" + (grant ? "开" : "关") + "的");
                return true;
            }
            default -> {
                sender.sendMessage("用法：/cheat [gui|info [玩家]|grant <玩家> <权限>|revoke <玩家> <权限>|list|reload]");
                sender.sendMessage("权限：fly 飞行 / noclip 穿墙 / speed 加速瞬移 / reach 远程 / nbt NBT刷物品 / all 全部");
                return true;
            }
        }
    }
}
