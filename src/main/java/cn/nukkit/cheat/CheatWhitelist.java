package cn.nukkit.cheat;

import cn.nukkit.Player;
import cn.nukkit.Server;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-level cheat whitelist. Stored in cheat-whitelist.yml in the server
 * root directory. Only listed players may use the corresponding cheat;
 * everyone else is subject to the normal anti-cheat checks. OPs and the
 * console implicitly have every permission and may manage the list.
 */
public final class CheatWhitelist {

    public static final String FLY = "fly";
    public static final String NOCLIP = "noclip";
    public static final String SPEED = "speed";
    public static final String REACH = "reach";
    public static final String NBT = "nbt";
    public static final String ALL = "all";

    public static final List<String> PERMISSIONS = List.of(FLY, NOCLIP, SPEED, REACH, NBT);
    public static final Map<String, String> LABELS = Map.of(
            FLY, "飞行", NOCLIP, "穿墙", SPEED, "加速/瞬移", REACH, "远程交互/攻击", NBT, "NBT/刷物品", ALL, "全部");

    private static final Map<String, Set<String>> ENTRIES = new ConcurrentHashMap<>();
    private static volatile boolean loaded = false;
    private static volatile boolean enabled = true;

    private CheatWhitelist() {
    }

    private static File file() {
        String base = ".";
        try {
            Server server = Server.getInstance();
            if (server != null && server.getDataPath() != null) {
                base = server.getDataPath();
            }
        } catch (Exception ignored) {
        }
        return new File(base, "cheat-whitelist.yml");
    }

    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        File file = file();
        if (!file.exists()) {
            save();
            return;
        }
        try {
            String current = null;
            for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("enabled:")) {
                    enabled = !line.substring("enabled:".length()).trim().equalsIgnoreCase("false");
                    current = null;
                } else if (!raw.startsWith(" ") && !raw.startsWith("-") && line.endsWith(":")) {
                    current = line.substring(0, line.length() - 1).trim().toLowerCase(Locale.ROOT);
                    ENTRIES.putIfAbsent(current, ConcurrentHashMap.newKeySet());
                } else if (current != null) {
                    String value = line.replaceFirst("^-\\s*", "").trim().toLowerCase(Locale.ROOT);
                    if (PERMISSIONS.contains(value) || ALL.equals(value)) {
                        ENTRIES.get(current).add(value);
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static synchronized void save() {
        StringBuilder out = new StringBuilder();
        out.append("# 开挂白名单：只有名单内玩家可以开对应挂，其余人走正常反作弊\n");
        out.append("# 权限：fly 飞行 / noclip 穿墙 / speed 加速瞬移 / reach 远程交互攻击 / nbt NBT刷物品 / all 全部\n");
        out.append("# OP 默认全开。用 /cheat 指令或 GUI 管理，也可以直接改这个文件后 /cheat reload\n");
        out.append("enabled: ").append(enabled).append("\n");
        List<String> names = new ArrayList<>(ENTRIES.keySet());
        Collections.sort(names);
        for (String name : names) {
            Set<String> perms = ENTRIES.get(name);
            if (perms == null || perms.isEmpty()) {
                continue;
            }
            out.append(name).append(":\n");
            for (String perm : PERMISSIONS) {
                if (perms.contains(perm)) {
                    out.append("  - ").append(perm).append("\n");
                }
            }
            if (perms.contains(ALL)) {
                out.append("  - all\n");
            }
        }
        try {
            Files.writeString(file().toPath(), out.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public static synchronized void reload() {
        ENTRIES.clear();
        loaded = false;
        ensureLoaded();
    }

    public static boolean isEnabled() {
        ensureLoaded();
        return enabled;
    }

    public static synchronized void setEnabled(boolean value) {
        ensureLoaded();
        enabled = value;
        save();
    }

    public static boolean has(Player player, String permission) {
        if (player == null) {
            return false;
        }
        ensureLoaded();
        if (!enabled || player.isOp()) {
            return true;
        }
        Set<String> perms = ENTRIES.get(player.getName().toLowerCase(Locale.ROOT));
        return perms != null && (perms.contains(ALL) || perms.contains(permission));
    }

    public static Set<String> get(String name) {
        ensureLoaded();
        Set<String> perms = ENTRIES.get(name.toLowerCase(Locale.ROOT));
        return perms == null ? Set.of() : Set.copyOf(perms);
    }

    public static Map<String, Set<String>> all() {
        ensureLoaded();
        Map<String, Set<String>> copy = new TreeMap<>();
        ENTRIES.forEach((k, v) -> {
            if (!v.isEmpty()) copy.put(k, Set.copyOf(v));
        });
        return copy;
    }

    public static boolean grant(String name, String permission) {
        ensureLoaded();
        String key = name.toLowerCase(Locale.ROOT);
        Set<String> perms = ENTRIES.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet());
        boolean changed = perms.add(permission);
        if (changed) {
            save();
        }
        return changed;
    }

    public static boolean revoke(String name, String permission) {
        ensureLoaded();
        String key = name.toLowerCase(Locale.ROOT);
        Set<String> perms = ENTRIES.get(key);
        if (perms == null) {
            return false;
        }
        boolean changed;
        if (ALL.equals(permission)) {
            changed = !perms.isEmpty();
            perms.clear();
        } else {
            changed = perms.remove(permission);
            // Revoking one permission from an "all" entry expands it first.
            if (!changed && perms.contains(ALL)) {
                perms.remove(ALL);
                perms.addAll(PERMISSIONS);
                perms.remove(permission);
                changed = true;
            }
        }
        if (perms.isEmpty()) {
            ENTRIES.remove(key);
        }
        if (changed) {
            save();
        }
        return changed;
    }

    public static boolean toggle(String name, String permission) {
        if (get(name).contains(permission) || get(name).contains(ALL)) {
            revoke(name, permission);
            return false;
        }
        grant(name, permission);
        return true;
    }
}
