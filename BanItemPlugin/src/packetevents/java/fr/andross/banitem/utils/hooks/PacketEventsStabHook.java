/*
 * BanItem - Lightweight, powerful & configurable per world ban item plugin
 * Copyright (C) 2021 André Sustac
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your action) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package fr.andross.banitem.utils.hooks;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import fr.andross.banitem.BanItem;
import fr.andross.banitem.actions.BanAction;
import fr.andross.banitem.utils.Utils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * PacketEvents hook for the stab action (only in the packetevents build).
 * The spear jab is sent by the client as a player action packet (STAB), without any Bukkit event.
 * This hook cancels that packet for players holding a banned spear and sends the ban message.
 * <p>
 * Loaded by reflection from {@link fr.andross.banitem.BanListener}.
 */
public final class PacketEventsStabHook {

    private PacketEventsStabHook() {
    }

    /**
     * Register the packet listener.
     *
     * @param plugin the plugin instance
     * @param locked players currently holding a banned spear (updated every tick on the main thread)
     * @return a runnable that unregisters the listener
     */
    @NotNull
    public static Runnable register(@NotNull final BanItem plugin, @NotNull final Set<UUID> locked) {
        final PacketListenerCommon listener = PacketEvents.getAPI().getEventManager().registerListener(new PacketListener() {
            @Override
            public void onPacketReceive(final PacketReceiveEvent event) {
                if (event.getPacketType() != PacketType.Play.Client.PLAYER_DIGGING) {
                    return;
                }
                final Object object = event.getPlayer();
                if (!(object instanceof Player)) {
                    return;
                }
                final Player player = (Player) object;
                if (!locked.contains(player.getUniqueId())) {
                    return;
                }
                if (new WrapperPlayClientPlayerDigging(event).getAction() != DiggingAction.STAB) {
                    return;
                }

                // Blocking the jab and sending the ban message (on the main thread)
                event.setCancelled(true);
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    if (!player.isOnline()) {
                        return;
                    }
                    final ItemStack item = player.getInventory().getItemInMainHand();
                    if (!Utils.isNullOrAir(item)) {
                        plugin.getApi().isBanned(player, item, true, BanAction.STAB);
                    }
                });
            }
        }, PacketListenerPriority.NORMAL);

        return () -> PacketEvents.getAPI().getEventManager().unregisterListener(listener);
    }
}
