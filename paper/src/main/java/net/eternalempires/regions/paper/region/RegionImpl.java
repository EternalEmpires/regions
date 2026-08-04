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

import net.eternalempires.regions.api.chunkid.ChunkId;
import net.eternalempires.regions.api.region.Region;
import net.eternalempires.regions.api.regionpart.RegionPart;
import net.eternalempires.regions.paper.util.ChunkManipulator;
import net.eternalempires.regions.common.models.RegionModel;
import net.eternalempires.regions.common.models.RegionPartModel;
import net.eternalempires.regions.common.regionpart.RegionPartImpl;
import net.eternalempires.regions.common.repositories.RegionRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RegionImpl implements Region {

    private final RegionModel model;

    public RegionImpl(RegionModel model) {
        this.model = model;

        if (model.getParts() == null) {
            model.setParts(new ArrayList<>());
        }

        if (model.getMetadata() == null) {
            model.setMetadata(new HashMap<>());
        }
    }

    @Override
    public @NotNull String getId() {
        return model.getObjectId().toHexString();
    }

    @Override
    public int getPriority() {
        return model.getPriority();
    }

    @Override
    public @NotNull List<RegionPart> getParts() {
        List<RegionPart> parts = new ArrayList<>();

        model.getParts().stream().map(RegionPartImpl::new).forEach(parts::add);

        return parts;
    }

    @Override
    public @Nullable String getMetadata(@NotNull String key) {
        return model.getMetadata().get(key);
    }

    @Override
    public boolean hasMetadata(@NotNull String key) {
        return model.getMetadata().containsKey(key);
    }

    @Override
    public void setPriority(int priority) {
        model.setPriority(priority);

        RegionRepository.getInstance().save(model);
    }

    @Override
    public void addPart(@NotNull RegionPart part) {
        RegionPartModel regionPartModel = RegionPartModel.builder()
                .world(part.getWorld())
                .startX(part.getStartX())
                .startZ(part.getStartZ())
                .endX(part.getEndX())
                .endZ(part.getEndZ())
                .build();

        model.getParts().add(regionPartModel);

        listChunksIds().forEach(chunkId -> ChunkManipulator.addRegionId(chunkId.getWorld(), chunkId.getX(), chunkId.getZ(), getId()));

        RegionRepository.getInstance().save(model);
    }

    @Override
    public void removePart(@NotNull RegionPart part) {
        listChunksIds().forEach(chunkId -> ChunkManipulator.removeRegionId(chunkId.getWorld(), chunkId.getX(), chunkId.getZ(), getId()));

        model.getParts().removeIf(regionPartModel -> regionPartModel.getStartX() == part.getStartX() &&
                regionPartModel.getStartZ() == part.getStartZ() &&
                regionPartModel.getEndX() == part.getEndX() &&
                regionPartModel.getEndZ() == part.getEndZ());

        RegionRepository.getInstance().save(model);

        listChunksIds().forEach(chunkId -> ChunkManipulator.addRegionId(chunkId.getWorld(), chunkId.getX(), chunkId.getZ(), getId()));
    }

    @Override
    public void setMetadata(@NotNull String key, @NotNull String value) {
        model.getMetadata().put(key, value);

        RegionRepository.getInstance().save(model);
    }

    @Override
    public void removeMetadata(@NotNull String key) {
        model.getMetadata().remove(key);

        RegionRepository.getInstance().save(model);
    }

    @Override
    public boolean contains(String world, int x, int y, int z) {
        return getParts().stream().anyMatch(part -> {
            if (!world.equals(part.getWorld())) {
                return false;
            }

            int startX = part.getStartX();
            int endX = part.getEndX();

            int startZ = part.getStartZ();
            int endZ = part.getEndZ();

            return Math.min(startX, endX) <= x && Math.max(startX, endX) >= x &&
                    Math.min(startZ, endZ) <= z && Math.max(startZ, endZ) >= z;
        });
    }


    private @NotNull List<ChunkId> listChunksIds() {
        List<ChunkId> chunkIds = new ArrayList<>();

        model.getParts().forEach(regionPartModel -> {
            int startX = Math.min(regionPartModel.getStartX(), regionPartModel.getEndX());
            int endX = Math.max(regionPartModel.getStartX(), regionPartModel.getEndX());

            int startZ = Math.min(regionPartModel.getStartZ(), regionPartModel.getEndZ());
            int endZ = Math.max(regionPartModel.getStartZ(), regionPartModel.getEndZ());

            for (int x = startX; x <= endX; x++) {
                for (int z = startZ; z <= endZ; z++) {
                    int chunkX = Math.floorDiv(x, 16);
                    int chunkZ = Math.floorDiv(z, 16);

                    chunkIds.add(new ChunkId(regionPartModel.getWorld(), chunkX, chunkZ));
                }
            }
        });

        return chunkIds;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof RegionImpl region) {
            return region.getId().equals(getId());
        }

        return false;
    }
}
