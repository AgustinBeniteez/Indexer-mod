package com.agustinbenitez.indexer;

import com.agustinbenitez.indexer.init.ModBlocks;
import com.agustinbenitez.indexer.init.ModItems;
import com.agustinbenitez.indexer.init.ModCreativeTabs;
import com.agustinbenitez.indexer.init.ModBlockEntities;
import com.agustinbenitez.indexer.init.ModMenuTypes;
import com.agustinbenitez.indexer.init.ModDataComponents;
import com.agustinbenitez.indexer.network.ModNetworking;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("indexer")
public class IndexerMod {
    public static final String MOD_ID = "indexer";
    public static final Logger LOGGER = LoggerFactory.getLogger("indexer");

    public IndexerMod(IEventBus modEventBus) {

        // Register all mod objects
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModDataComponents.register(modEventBus);

        modEventBus.addListener(ModNetworking::register);
        modEventBus.addListener(IndexerMod::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.DROP_BOX.get(),
                (box, side) -> side == null ? new InvWrapper(box) : new SidedInvWrapper(box, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.INDEXER_MANAGER.get(),
                (manager, side) -> new InvWrapper(manager));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
