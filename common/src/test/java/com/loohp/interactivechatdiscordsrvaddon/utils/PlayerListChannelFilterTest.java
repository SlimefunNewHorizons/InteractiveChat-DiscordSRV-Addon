package com.loohp.interactivechatdiscordsrvaddon.utils;

import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerListChannelFilterTest {

    private static final String PLACEHOLDER = "%mode%";

    private static OfflinePlayer player() {
        return (OfflinePlayer) Proxy.newProxyInstance(PlayerListChannelFilterTest.class.getClassLoader(), new Class<?>[] {OfflinePlayer.class}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        });
    }

    private static int listed(String channel, String placeholder, String... modes) {
        Map<OfflinePlayer, Integer> players = new HashMap<>();
        Map<OfflinePlayer, String> values = new HashMap<>();
        for (String mode : modes) {
            OfflinePlayer player = player();
            players.put(player, 0);
            values.put(player, mode);
        }
        Function<OfflinePlayer, String> resolver = values::get;
        PlayerListChannelFilter.apply(players, channel, placeholder, resolver);
        return players.size();
    }

    @Test
    void channelOnlyListsItsOwnPlayers() {
        assertEquals(1, listed("skyblock", PLACEHOLDER, "survival", "SkyBlock", ""));
        assertEquals(0, listed("skyblock", PLACEHOLDER, "survival"));
    }

    @Test
    void globalAndUnconfiguredListEveryone() {
        assertEquals(2, listed("global", PLACEHOLDER, "survival", "skyblock"));
        assertEquals(2, listed("skyblock", "", "survival", "skyblock"));
        assertEquals(2, listed("skyblock", null, "survival", "skyblock"));
    }

    @Test
    void unresolvedPlaceholderDoesNotHideAnyone() {
        assertEquals(1, listed("skyblock", PLACEHOLDER, PLACEHOLDER));
    }

}
