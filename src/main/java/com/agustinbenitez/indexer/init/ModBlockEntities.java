package com.agustinbenitez.indexer.init;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.block.entity.DropBoxBlockEntity;
import com.agustinbenitez.indexer.block.entity.ExtractorBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerControllerBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerConnectorBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerManagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = 
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, IndexerMod.MOD_ID);

    // Entidad de bloque para el controlador del indexador
    public static final Supplier<BlockEntityType<IndexerControllerBlockEntity>> INDEXER_CONTROLLER =
            BLOCK_ENTITIES.register("indexer_controller", 
                    () -> BlockEntityType.Builder.of(
                            IndexerControllerBlockEntity::new, 
                            ModBlocks.INDEXER_CONTROLLER.get())
                    .build(null));

    // Entidad de bloque para el conector del indexador
    public static final Supplier<BlockEntityType<IndexerConnectorBlockEntity>> INDEXER_CONNECTOR =
            BLOCK_ENTITIES.register("indexer_connector", 
                    () -> BlockEntityType.Builder.of(
                            IndexerConnectorBlockEntity::new, 
                            ModBlocks.INDEXER_CONNECTOR.get())
                    .build(null));
                    
    // Entidad de bloque para el DropBox
    public static final Supplier<BlockEntityType<DropBoxBlockEntity>> DROP_BOX =
            BLOCK_ENTITIES.register("drop_box", 
                    () -> BlockEntityType.Builder.of(
                            DropBoxBlockEntity::new, 
                            ModBlocks.DROP_BOX.get())
                    .build(null));
                    
    // Entidad de bloque para el Extractor
    public static final Supplier<BlockEntityType<ExtractorBlockEntity>> EXTRACTOR =
            BLOCK_ENTITIES.register("extractor", 
                    () -> BlockEntityType.Builder.of(
                            ExtractorBlockEntity::new, 
                            ModBlocks.EXTRACTOR.get())
                    .build(null));
                    
    // Entidad de bloque para el Manager
    public static final Supplier<BlockEntityType<IndexerManagerBlockEntity>> INDEXER_MANAGER =
            BLOCK_ENTITIES.register("indexer_manager", 
                    () -> BlockEntityType.Builder.of(
                            IndexerManagerBlockEntity::new, 
                            ModBlocks.INDEXER_MANAGER.get())
                    .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
