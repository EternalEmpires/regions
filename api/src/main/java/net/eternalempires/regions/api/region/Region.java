/*
 * ETERNAL EMPIRES SOURCE-AVAILABLE LICENSE v1.0
 *
 * Copyright (c) 2026 Jonas Schnell, holder of the "Eternal Empires" trademark.
 * All rights reserved.
 *
 * "Software" means the code, assets, and documentation in this repository.
 * "Contribution" means anything You submit to this or a related Eternal
 * Empires repository. "Official Project" means the Eternal Empires
 * Minecraft server and anything it or its trademark holder officially
 * operates or authorizes in writing.
 *
 * You may view, use, copy, and modify the Software only for private,
 * non-commercial purposes on closed test/development systems not accessible
 * to the public. Any other use, including public servers, commercial use,
 * paid or ad-monetized services, or running a Minecraft server other than
 * the Official Project, is not permitted. Commercial use is reserved
 * exclusively for the Official Project.
 *
 * By submitting a Contribution, You grant the trademark holder an exclusive,
 * worldwide, perpetual, irrevocable, transferable, and sub-licensable right
 * to use, modify, distribute, and commercially exploit the Contribution, to
 * the fullest extent permitted by law, and confirm You hold the rights to
 * grant this. The Contribution becomes part of the Software and is governed
 * by these same terms; no part of the Software may be used, extracted, or
 * licensed on different terms merely because it originates from a
 * Contribution rather than from the trademark holder.
 *
 * "Eternal Empires" and its branding remain the trademark holder's property;
 * this license grants no right to use them beyond describing the Software's
 * origin.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND. TO THE
 * MAXIMUM EXTENT PERMITTED BY LAW, THE TRADEMARK HOLDER AND CONTRIBUTORS
 * ARE NOT LIABLE FOR DAMAGES ARISING FROM THE SOFTWARE, EXCEPT WHERE CAUSED
 * BY INTENT, GROSS NEGLIGENCE, OR RESULTING IN PERSONAL INJURY.
 *
 * This license terminates automatically upon breach; You must then stop
 * using the Software and destroy all copies. Governed by German law,
 * excluding conflict-of-law rules.
 */

package net.eternalempires.regions.api.region;

import net.eternalempires.regions.api.regionpart.RegionPart;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public interface Region {

    /**
     * Gets the ID of this region.
     *
     * @return The ID of this region.
     */
    @NotNull String getId();

    /**
     * Gets the priority of this region.
     *
     * @return The priority of this region. (The higher the number, the higher the priority)
     */
    int getPriority();

    /**
     * Gets the parts of this region.
     *
     * @return The parts of this region.
     */
    @NotNull List<RegionPart> getParts();

    /**
     * Gets a metadata value from this region.
     *
     * @param key The key of the metadata.
     * @return The value of the metadata.
     */
    @Nullable String getMetadata(@NotNull String key);

    /**
     * Gets whether this region has the given metadata key.
     *
     * @param key The key to check.
     * @return Whether this region has the given metadata key.
     */
    boolean hasMetadata(@NotNull String key);

    /**
     * Sets the priority of this region.
     *
     * @param priority The priority of this region. (The higher the number, the higher the priority)
     */
    void setPriority(int priority);

    /**
     * Adds a part to this region.
     *
     * @param part The part to add.
     */
    void addPart(@NotNull RegionPart part);

    /**
     * Removes a part from this region.
     *
     * @param part The part to remove.
     */
    void removePart(@NotNull RegionPart part);

    /**
     * Gets the metadata of this region.
     *
     * @param key   The key of the metadata.
     * @param value The value of the metadata.
     */
    void setMetadata(@NotNull String key, @NotNull String value);

    /**
     * Removes a metadata value from this region.
     *
     * @param key The key of the metadata.
     */
    void removeMetadata(@NotNull String key);

    /**
     * Returns whether this region contains the given world x, and z coordinates.
     *
     * @param world The name of the world.
     * @param x     The x coordinate.
     * @param y     The y coordinate.
     * @param z     The z coordinate.
     * @return Whether this region contains the given x, and z coordinates.
     */
    boolean contains(String world, int x, int y, int z);
}
