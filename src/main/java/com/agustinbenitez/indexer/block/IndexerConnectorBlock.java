package com.agustinbenitez.indexer.block;

import com.agustinbenitez.indexer.block.entity.IndexerConnectorBlockEntity;
import com.agustinbenitez.indexer.init.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
// ChestBlock import removed as we now use generic Container interface
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.network.chat.Component;
import com.agustinbenitez.indexer.block.entity.IndexerControllerBlockEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.Container;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.mojang.serialization.MapCodec;

public class IndexerConnectorBlock extends BaseEntityBlock {
    public static final MapCodec<IndexerConnectorBlock> CODEC = simpleCodec(IndexerConnectorBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty CONNECTED = BooleanProperty.create("connected");
    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);
    private static final Map<Direction, VoxelShape> ARMS = Map.of(
            Direction.NORTH, Shapes.or(Block.box(6, 6, 2, 10, 10, 4), Block.box(5, 5, 0, 11, 11, 2)),
            Direction.SOUTH, Shapes.or(Block.box(6, 6, 12, 10, 10, 14), Block.box(5, 5, 14, 11, 11, 16)),
            Direction.WEST, Shapes.or(Block.box(2, 6, 6, 4, 10, 10), Block.box(0, 5, 5, 2, 11, 11)),
            Direction.EAST, Shapes.or(Block.box(12, 6, 6, 14, 10, 10), Block.box(14, 5, 5, 16, 11, 11)),
            Direction.DOWN, Shapes.or(Block.box(6, 2, 6, 10, 4, 10), Block.box(5, 0, 5, 11, 2, 11)),
            Direction.UP, Shapes.or(Block.box(6, 12, 6, 10, 14, 10), Block.box(5, 14, 5, 11, 16, 11)));

    // La orientación de la pantalla y el estado del controlador no cambian la forma.
    private static final VoxelShape[] SHAPES = createShapes();

    private static VoxelShape[] createShapes() {
        VoxelShape[] shapes = new VoxelShape[1 << Direction.values().length];
        shapes[0] = CORE;
        for (int mask = 1; mask < shapes.length; mask++) {
            int bit = Integer.numberOfTrailingZeros(mask);
            shapes[mask] = Shapes.or(shapes[mask & (mask - 1)], ARMS.get(Direction.values()[bit]));
        }
        return shapes;
    }
    
    // Mapa para rastrear si un bloque fue roto en modo creativo
    private static final Map<BlockPos, Boolean> creativeModeBreaks = new ConcurrentHashMap<>();

    public IndexerConnectorBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CONNECTED, false);
        for (Direction direction : Direction.values()) {
            state = state.setValue(IndexerPipeBlock.getPropertyForDirection(direction), false);
        }
        this.registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = 0;
        for (Direction direction : Direction.values()) {
            if (state.getValue(IndexerPipeBlock.getPropertyForDirection(direction))) {
                mask |= 1 << direction.ordinal();
            }
        }
        return SHAPES[mask];
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        // Requerir contenedor lateral para poder colocar
        if (!hasAdjacentContainer(level, pos)) {
            Player player = context.getPlayer();
            if (player != null && !level.isClientSide) {
                player.sendSystemMessage(Component.translatable("message.indexer.connector.place_requires_container").withStyle(ChatFormatting.RED));
            }
            return null; // impedir colocación
        }
        boolean isConnected = isConnectedToController(level, pos);
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(CONNECTED, isConnected);
    }

    // Impedir colocación si NO hay un contenedor lateral
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (!direction.getAxis().isHorizontal()) continue; // excluir arriba/abajo
            BlockEntity adjacentEntity = level.getBlockEntity(pos.relative(direction));
            if (adjacentEntity instanceof Container && !(adjacentEntity instanceof IndexerConnectorBlockEntity)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONNECTED);
        for (Direction direction : Direction.values()) {
            builder.add(IndexerPipeBlock.getPropertyForDirection(direction));
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof IndexerConnectorBlockEntity connector) {
            connector.updateConnectedContainer();
            connector.refreshConnections();
            notifyNearbyControllers(level, pos);
        }
    }

    private void notifyNearbyControllers(Level level, BlockPos pos) {
        if (level.isClientSide()) return;
        
        // Buscar controladores en un radio de 16 bloques
        int searchRadius = 16;
        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockEntity blockEntity = level.getBlockEntity(checkPos);
                    
                    if (blockEntity instanceof IndexerControllerBlockEntity controller) {
                        controller.markNetworkChanged();
                        // Solo necesitamos notificar a un controlador, ya que cada uno gestionará su propia red
                        return;
                    }
                }
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof IndexerConnectorBlockEntity connector) {
                player.openMenu(connector);
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IndexerConnectorBlockEntity(pos, state);
    }

    // Al colocar: vincular al contenedor lateral y avisar por chat
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide()) return;

        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof IndexerConnectorBlockEntity connector) {
            connector.updateConnectedContainer();
            connector.refreshConnections();
            if (connector.getConnectedContainerPos() != null) {
                if (placer instanceof Player player) {
                    player.sendSystemMessage(Component.translatable("message.indexer.connector.connected_container"));
                }
            }

            // Restaurar nivel del conector desde el NBT del item si existe
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData != null) {
                net.minecraft.nbt.CompoundTag nbt = customData.copyTag();
                if (nbt.contains("ConnectorLevel")) {
                    int levelVal = nbt.getInt("ConnectorLevel");
                    connector.setConnectorLevel(levelVal);
                }
            }
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.INDEXER_CONNECTOR, IndexerConnectorBlockEntity::tick);
    }
    
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // Registrar si el jugador está en modo creativo
        creativeModeBreaks.put(pos, player.getAbilities().instabuild);
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            // Verificar si el bloque fue roto en modo creativo
            Boolean wasCreativeBreak = creativeModeBreaks.remove(pos);
            boolean isCreativeBreak = wasCreativeBreak != null && wasCreativeBreak;
            
            // Solo dropear items si NO fue roto en modo creativo
            if (!isCreativeBreak) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof IndexerConnectorBlockEntity) {
                    // Dropear el filtro si existe
                    IndexerConnectorBlockEntity connectorEntity = (IndexerConnectorBlockEntity) blockEntity;
                    net.minecraft.world.item.ItemStack filterItem = connectorEntity.getFilterItem(0);
                    if (!filterItem.isEmpty()) {
                        net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), filterItem);
                    }
                }
                
                // Dropear el ítem del conector
                net.minecraft.world.item.ItemStack itemStack = new net.minecraft.world.item.ItemStack(this);
                if (blockEntity instanceof IndexerConnectorBlockEntity connectorEntity) {
                    // Guardar nivel del conector en el NBT del item
                    int connectorLevel = connectorEntity.getConnectorLevel();
                    if (connectorLevel > 1) {
                        CustomData.update(DataComponents.CUSTOM_DATA, itemStack, (tag) -> {
                            tag.putInt("ConnectorLevel", connectorLevel);
                        });
                    }
                }
                net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), itemStack);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    // Método para verificar si hay un contenedor adyacente (solo laterales)
    public static boolean hasAdjacentContainer(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (!direction.getAxis().isHorizontal()) continue; // excluir arriba/abajo
            BlockPos adjacentPos = pos.relative(direction);
            BlockEntity adjacentEntity = level.getBlockEntity(adjacentPos);
            // Verificar si es un contenedor pero NO un conector
            if (adjacentEntity instanceof net.minecraft.world.Container && 
                !(adjacentEntity instanceof IndexerConnectorBlockEntity)) {
                return true;
            }
        }
        return false;
    }
    
    // Método para verificar si el conector está conectado a un controlador
    public static boolean isConnectedToController(Level level, BlockPos pos) {
        if (level == null) return false;
        
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();
        
        // Comenzar la búsqueda desde las posiciones adyacentes
        for (Direction direction : Direction.values()) {
            BlockPos adjacentPos = pos.relative(direction);
            BlockState adjacentState = level.getBlockState(adjacentPos);
            
            // Si hay un controlador directamente adyacente
            if (adjacentState.getBlock() instanceof IndexerControllerBlock) {
                return true;
            }
            
            // Si hay una tubería adyacente, añadirla a la cola para BFS
            if (adjacentState.getBlock() instanceof IndexerPipeBlock) {
                queue.add(adjacentPos);
                visited.add(adjacentPos);
            }
        }
        
        // BFS para encontrar un controlador a través de tuberías
        while (!queue.isEmpty()) {
            BlockPos currentPos = queue.poll();
            BlockState currentState = level.getBlockState(currentPos);
            
            // Explorar en todas las direcciones
            for (Direction direction : Direction.values()) {
                BlockPos nextPos = currentPos.relative(direction);
                if (visited.contains(nextPos)) continue;
                
                BlockState nextState = level.getBlockState(nextPos);
                Block nextBlock = nextState.getBlock();
                
                // Si encontramos un controlador, retornar true
                if (nextBlock instanceof IndexerControllerBlock) {
                    return true;
                }
                
                // Si encontramos otra tubería, añadirla a la cola
                if (nextBlock instanceof IndexerPipeBlock) {
                    // Verificar que la tubería esté conectada en ambas direcciones
                    boolean currentPipeConnected = currentState.getBlock() instanceof IndexerPipeBlock && 
                                                 currentState.getValue(IndexerPipeBlock.getPropertyForDirection(direction));
                    boolean nextPipeConnected = nextState.getValue(IndexerPipeBlock.getPropertyForDirection(direction.getOpposite()));
                    
                    if (currentPipeConnected && nextPipeConnected) {
                        queue.add(nextPos);
                        visited.add(nextPos);
                    }
                }
            }
        }
        
        return false;
    }
}
