/*
 * This file is part of DecentHolograms, licensed under the GNU GPL v3.0 License.
 * Copyright (C) DecentSoftware.eu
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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package eu.decentsoftware.holograms.api.holograms;

import eu.decentsoftware.holograms.api.DecentHolograms;
import eu.decentsoftware.holograms.api.DecentHologramsAPI;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.RETURNS_MOCKS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class HologramTest {

    @Test
    void testInsertPage_KeepsPageIndexesAndViewers() {
        try (MockedStatic<DecentHologramsAPI> api = mockStatic(DecentHologramsAPI.class)) {
            api.when(DecentHologramsAPI::get).thenReturn(mock(DecentHolograms.class, RETURNS_MOCKS));
            Hologram hologram = new Hologram("insert-page", new Location(mock(World.class), 0, 64, 0), false);
            HologramPage second = hologram.addPage();
            Player onFirst = player(hologram, 0);
            Player onSecond = player(hologram, 1);

            HologramPage inserted = hologram.insertPage(1);

            assertEquals(0, hologram.getPage(0).getIndex());
            assertEquals(1, inserted.getIndex());
            assertEquals(2, second.getIndex());
            assertEquals(0, hologram.getPlayerPage(onFirst));
            assertEquals(2, hologram.getPlayerPage(onSecond));
        }
    }

    private Player player(Hologram hologram, int page) {
        Player player = mock(Player.class);
        UUID uuid = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(uuid);
        hologram.viewerPages.put(uuid, page);
        return player;
    }

}
