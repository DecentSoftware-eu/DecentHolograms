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
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HologramManagerTest {

    private static final int PLAYER_PAGE = 2;

    // The constructor schedules tasks on the server, so it must not run here.
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private HologramManager hologramManager;
    @Mock
    private Hologram hologram;
    @Mock
    private Player player;

    @BeforeAll
    static void initializeHologramClass() throws ClassNotFoundException {
        // Hologram reads the running plugin instance in its static initializer.
        DecentHolograms decentHolograms = mock(DecentHolograms.class);
        try (MockedStatic<DecentHologramsAPI> api = mockStatic(DecentHologramsAPI.class)) {
            api.when(DecentHologramsAPI::get).thenReturn(decentHolograms);
            Class.forName(Hologram.class.getName());
        }
    }

    @BeforeEach
    void setUp() {
        when(hologram.isDefaultVisibleState()).thenReturn(true);
    }

    @Test
    void updateVisibility_outOfRangeAndHidden_doesNotCheckPermission() {
        when(hologram.isVisible(player)).thenReturn(false);
        when(hologram.isInDisplayRange(player)).thenReturn(false);

        hologramManager.updateVisibility(player, hologram);

        verify(hologram, never()).canShow(any());
        verifyNeitherShownNorHidden();
    }

    @Test
    void updateVisibility_outOfRangeAndVisible_hidesWithoutCheckingPermission() {
        when(hologram.isVisible(player)).thenReturn(true);
        when(hologram.isInDisplayRange(player)).thenReturn(false);

        hologramManager.updateVisibility(player, hologram);

        verify(hologram).hide(player);
        verify(hologram, never()).canShow(any());
    }

    @Test
    void updateVisibility_inRangeWithPermissionAndHidden_shows() {
        when(hologram.isVisible(player)).thenReturn(false);
        when(hologram.isInDisplayRange(player)).thenReturn(true);
        when(hologram.canShow(player)).thenReturn(true);
        when(hologram.getPlayerPage(player)).thenReturn(PLAYER_PAGE);

        hologramManager.updateVisibility(player, hologram);

        verify(hologram).show(player, PLAYER_PAGE);
    }

    @Test
    void updateVisibility_inRangeWithoutPermissionAndHidden_doesNotShow() {
        when(hologram.isVisible(player)).thenReturn(false);
        when(hologram.isInDisplayRange(player)).thenReturn(true);
        when(hologram.canShow(player)).thenReturn(false);

        hologramManager.updateVisibility(player, hologram);

        verifyNeitherShownNorHidden();
    }

    @Test
    void updateVisibility_permissionLostWhileVisible_hides() {
        when(hologram.isVisible(player)).thenReturn(true);
        when(hologram.isInDisplayRange(player)).thenReturn(true);
        when(hologram.canShow(player)).thenReturn(false);

        hologramManager.updateVisibility(player, hologram);

        verify(hologram).hide(player);
    }

    @Test
    void updateVisibility_inRangeWithPermissionAndVisible_doesNothing() {
        when(hologram.isVisible(player)).thenReturn(true);
        when(hologram.isInDisplayRange(player)).thenReturn(true);
        when(hologram.canShow(player)).thenReturn(true);

        hologramManager.updateVisibility(player, hologram);

        verifyNeitherShownNorHidden();
    }

    private void verifyNeitherShownNorHidden() {
        verify(hologram, never()).show(any(), anyInt());
        verify(hologram, never()).hide(any());
    }
}
