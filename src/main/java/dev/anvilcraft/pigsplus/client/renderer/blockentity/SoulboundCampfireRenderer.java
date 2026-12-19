package dev.anvilcraft.pigsplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.pigsplus.block.entity.SoulboundCampfireBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.client.renderer.blockentity.state.CampfireRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public class SoulboundCampfireRenderer implements BlockEntityRenderer<SoulboundCampfireBlockEntity, CampfireRenderState> {
    private final CampfireRenderer renderer;
    private final ItemModelResolver resolver;

    public SoulboundCampfireRenderer(BlockEntityRendererProvider.Context context) {
        this.renderer = new CampfireRenderer(context);
        this.resolver = context.itemModelResolver();
    }

    @Override
    public CampfireRenderState createRenderState() {
        return this.renderer.createRenderState();
    }

    @Override
    public void extractRenderState(
        SoulboundCampfireBlockEntity blockEntity,
        CampfireRenderState state,
        float partialTick,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);
        state.facing = blockEntity.getBlockState().getValue(CampfireBlock.FACING);
        state.items = new ArrayList<>(blockEntity.getItems().size());
        int seed = (int) blockEntity.getBlockPos().asLong();
        for (int i = 0; i < blockEntity.getItems().size(); i++) {
            ItemStackRenderState item = new ItemStackRenderState();
            this.resolver.updateForTopItem(
                item, blockEntity.getItems().get(i), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed + i
            );
            state.items.add(item);
        }
    }

    @Override
    public void submit(CampfireRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        this.renderer.submit(state, poses, collector, camera);
    }
}
