package com.agustinbenitez.indexer.client;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.init.ModMenuTypes;
import com.agustinbenitez.indexer.network.ContainerListUpdatePacket;
import com.agustinbenitez.indexer.network.ManagerItemsUpdatePacket;
import com.agustinbenitez.indexer.screen.AttributeFilterScreen;
import com.agustinbenitez.indexer.screen.CustomTagFilterScreen;
import com.agustinbenitez.indexer.screen.DropBoxScreen;
import com.agustinbenitez.indexer.screen.IndexerConnectorScreen;
import com.agustinbenitez.indexer.screen.IndexerControllerNetworkScreen;
import com.agustinbenitez.indexer.screen.IndexerManagerScreen;
import com.agustinbenitez.indexer.screen.IndexerManualScreen;
import com.agustinbenitez.indexer.screen.NameFilterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = IndexerMod.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.INDEXER_CONTROLLER_NETWORK_MENU.get(), IndexerControllerNetworkScreen::new);
        event.register(ModMenuTypes.DROP_BOX_MENU.get(), DropBoxScreen::new);
        event.register(ModMenuTypes.INDEXER_CONNECTOR_MENU.get(), IndexerConnectorScreen::new);
        event.register(ModMenuTypes.INDEXER_MANAGER_MENU.get(), IndexerManagerScreen::new);
    }

    public static void openManualScreen() {
        Minecraft.getInstance().setScreen(new IndexerManualScreen());
    }

    public static void openAttributeFilterScreen(ItemStack stack, int slot) {
        Minecraft.getInstance().setScreen(new AttributeFilterScreen(stack, slot));
    }

    public static void openCustomTagFilterScreen(ItemStack stack, int slot) {
        Minecraft.getInstance().setScreen(new CustomTagFilterScreen(stack, slot));
    }

    public static void openNameFilterScreen(ItemStack stack, int slot) {
        Minecraft.getInstance().setScreen(new NameFilterScreen(stack, slot));
    }

    public static void updateContainers(ContainerListUpdatePacket packet) {
        if (Minecraft.getInstance().screen instanceof IndexerControllerNetworkScreen screen) {
            screen.updateContainerListFromServer(packet.containers());
        }
    }

    public static void updateManagerItems(ManagerItemsUpdatePacket packet) {
        if (Minecraft.getInstance().screen instanceof IndexerManagerScreen screen) {
            screen.updateItemListFromServer(packet.entries());
        }
    }
}
