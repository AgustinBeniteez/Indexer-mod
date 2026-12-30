package com.agustinbenitez.indexer;

import com.agustinbenitez.indexer.block.IndexerConnectorBlock;
import com.agustinbenitez.indexer.block.IndexerPipeBlock;
import com.agustinbenitez.indexer.block.entity.IndexerConnectorBlockEntity;
import com.agustinbenitez.indexer.block.entity.IndexerManagerBlockEntity;
import com.agustinbenitez.indexer.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(IndexerMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class IndexerGameTests {
    @GameTest(template = "empty")
    public static void storageNetwork(GameTestHelper test) {
        BlockPos pos = new BlockPos(3, 1, 3);
        test.setBlock(pos.east(), Blocks.CHEST);
        test.setBlock(pos, ModBlocks.INDEXER_CONNECTOR.get());
        test.setBlock(pos.west(), ModBlocks.INDEXER_PIPE.get());
        test.setBlock(pos.west(2), ModBlocks.INDEXER_CONTROLLER.get());
        test.setBlock(pos.west().north(), ModBlocks.INDEXER_MANAGER.get());

        // Cover the periodic update used when loading an existing connector.
        test.runAfterDelay(25, () -> {
            IndexerConnectorBlockEntity connector = test.getBlockEntity(pos);
            ChestBlockEntity chest = test.getBlockEntity(pos.east());
            var state = test.getBlockState(pos);
            for (Direction side : Direction.values()) {
                boolean attached = state.getValue(IndexerPipeBlock.getPropertyForDirection(side));
                test.assertTrue(attached == (side.getAxis() == Direction.Axis.X), "Incorrect arm facing " + side);
            }
            test.assertTrue(state.getValue(IndexerConnectorBlock.CONNECTED), "Controller not connected");
            test.assertTrue(chest.getBlockPos().equals(connector.getConnectedContainerPos()), "Wrong chest");
            var remainder = connector.insertItem(new ItemStack(Items.IRON_INGOT, 7));
            test.assertTrue(remainder.isEmpty() && chest.countItem(Items.IRON_INGOT) == 7, "Insert failed");

            IndexerManagerBlockEntity manager = test.getBlockEntity(pos.west().north());
            test.assertTrue(manager.getAggregatedItemVariants().stream()
                    .anyMatch(e -> e.stackVariant().is(Items.IRON_INGOT) && e.count() == 7), "Wrong inventory");
            int moved = manager.extractImmediately(BuiltInRegistries.ITEM.getKey(Items.IRON_INGOT), 1,
                    new ItemStack(Items.IRON_INGOT));
            test.assertTrue(moved == 1 && chest.countItem(Items.IRON_INGOT) == 6
                    && manager.countItem(Items.IRON_INGOT) == 1, "Extraction failed");
            test.setBlock(pos.west(), Blocks.AIR);
            test.assertTrue(!test.getBlockState(pos).getValue(IndexerPipeBlock.WEST), "Pipe still visible");
            test.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void automationAndRecipes(GameTestHelper test) {
        BlockPos pos = new BlockPos(2, 1, 2);
        test.setBlock(pos, ModBlocks.DROP_BOX.get());
        var handler = test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, test.absolutePos(pos), Direction.UP);
        test.assertTrue(handler != null && handler.getSlots() == 54, "DropBox item handler missing");
        var recipes = test.getLevel().getRecipeManager();
        for (String id : new String[] {"indexer_connector", "indexer_controller", "chip_manager", "drop_box"}) {
            test.assertTrue(recipes.byKey(IndexerMod.id(id)).isPresent(), "Missing recipe " + id);
        }
        test.succeed();
    }
}
