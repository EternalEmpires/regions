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

package net.eternalempires.regions.paper.region;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import net.eternalempires.regions.api.region.Region;
import net.eternalempires.regions.api.region.RegionProvider;
import net.eternalempires.regions.paper.util.ChunkManipulator;
import net.eternalempires.regions.common.models.RegionModel;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
public class RegionProviderImpl extends RegionProvider {

    private final Datastore datastore;

    @Inject
    public RegionProviderImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    private @Nullable RegionModel findByRegionById(String id) {
        return datastore.find(RegionModel.class)
                .filter(Filters.eq("_id", new ObjectId(id)))
                .first();
    }

    @Override
    public @NotNull List<Region> getRegionsAt(@NotNull String world, int x, int y, int z) {
        int chunkX = Math.floorDiv(x, 16);
        int chunkZ = Math.floorDiv(z, 16);

        return ChunkManipulator.getRegionIds(world, chunkX, chunkZ).stream()
                .map(id -> {
                    RegionModel model = findByRegionById(id);

                    if (model == null) {
                        ChunkManipulator.removeRegionId(world, chunkX, chunkZ, id);

                        return null;
                    }

                    return new RegionImpl(datastore, model);
                })
                .filter(Objects::nonNull)
                .filter(region -> region.contains(world, x, y, z))
                .collect(Collectors.toList());
    }

    @Override
    public @Nullable Region getRegionById(@NotNull String id) {
        RegionModel model = findByRegionById(id);

        if (model == null) {
            return null;
        }

        return new RegionImpl(datastore, model);
    }


    @Override
    public @NotNull Region createRegion() {
        RegionModel model = RegionModel.builder()
                .parts(new ArrayList<>())
                .build();

        datastore.save(model);

        return new RegionImpl(datastore, model);
    }
}
