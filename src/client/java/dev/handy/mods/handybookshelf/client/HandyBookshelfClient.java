package dev.handy.mods.handybookshelf.client;

import dev.handy.mods.handybookshelf.client.render.ChiseledBookshelfRenderer;
import dev.handy.mods.handybookshelf.client.render.ChiseledBookshelfRenderState;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;

public class HandyBookshelfClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// 26.4 made block entity renderers a vanilla client registry keyed by the
		// block entity type's id (Fabric API dropped BlockEntityRendererRegistry).
		// Vanilla has no renderer for the chiseled bookshelf, so the key is free.
		BlockEntityRendererProvider<ChiseledBookShelfBlockEntity, ChiseledBookshelfRenderState> provider = ChiseledBookshelfRenderer::new;
		Registry.register(
				BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
				BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(BlockEntityTypes.CHISELED_BOOKSHELF),
				provider
		);
	}
}
