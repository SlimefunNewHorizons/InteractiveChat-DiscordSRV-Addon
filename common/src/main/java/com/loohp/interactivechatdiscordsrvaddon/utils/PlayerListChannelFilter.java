/*
 * This file is part of InteractiveChatDiscordSrvAddon2.
 *
 * Copyright (C) 2020 - 2025. LoohpJames <jamesloohp@gmail.com>
 * Copyright (C) 2020 - 2025. Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.loohp.interactivechatdiscordsrvaddon.utils;

import com.loohp.interactivechat.config.Config;
import com.loohp.interactivechat.objectholders.ICPlayerFactory;
import com.loohp.interactivechat.utils.ChatColorUtils;
import com.loohp.interactivechat.utils.PlaceholderParser;
import com.loohp.interactivechatdiscordsrvaddon.InteractiveChatDiscordSrvAddon;
import org.bukkit.OfflinePlayer;

import java.util.Map;
import java.util.function.Function;

/**
 * Limits the player list to the players that belong to the Discord channel it was requested in.
 */
public class PlayerListChannelFilter {

    public static final String GLOBAL_CHANNEL = "global";

    /**
     * Removes the players whose channel placeholder does not match the DiscordSRV channel name.
     */
    public static void apply(Map<OfflinePlayer, Integer> players, String channel) {
        String placeholder = Config.getConfig(InteractiveChatDiscordSrvAddon.CONFIG_ID).getConfiguration().getString("DiscordCommands.PlayerList.ChannelPlaceholder");
        apply(players, channel, placeholder, player -> PlaceholderParser.parse(ICPlayerFactory.getUnsafe().getOfflineICPPlayerWithoutInitialization(player.getUniqueId()), placeholder));
    }

    static void apply(Map<OfflinePlayer, Integer> players, String channel, String placeholder, Function<OfflinePlayer, String> resolver) {
        if (placeholder == null || placeholder.trim().isEmpty() || GLOBAL_CHANNEL.equalsIgnoreCase(channel)) {
            return;
        }
        players.keySet().removeIf(player -> {
            String value = resolver.apply(player);
            // An unresolved placeholder must not hide everyone
            return !placeholder.equals(value) && !channel.equalsIgnoreCase(value == null ? "" : ChatColorUtils.stripColor(value).trim());
        });
    }

}
