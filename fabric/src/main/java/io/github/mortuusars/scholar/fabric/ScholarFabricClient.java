package io.github.mortuusars.scholar.fabric;

import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;
import io.github.mortuusars.scholar.Scholar;
import io.github.mortuusars.scholar.ScholarClient;
import io.github.mortuusars.scholar.book.BookItemColorsReloadListener;
import io.github.mortuusars.scholar.client.chiseled_bookshelf.BookshelfDefaultColorsReloadListener;
import io.github.mortuusars.scholar.client.chiseled_bookshelf.ChiseledBookshelfColors;
import io.github.mortuusars.scholar.client.gui.InWorldTooltip;
import io.github.mortuusars.scholar.client.gui.screen.edit.LecternSpreadBookEditScreen;
import io.github.mortuusars.scholar.client.gui.screen.view.LecternSpreadBookViewScreen;
import io.github.mortuusars.scholar.client.resource.BuiltInResourcePacks;
import io.github.mortuusars.scholar.menu.LecternSpreadBookEditMenu;
import io.github.mortuusars.scholar.menu.LecternSpreadMenu;
import io.github.mortuusars.scholar.network.fabric.FabricS2CPacketHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class ScholarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScholarClient.init();

        Block[] bookshelves = BuiltInRegistries.BLOCK.stream()
              .filter(block -> block instanceof ChiseledBookShelfBlock)
              .toArray(Block[]::new);
        BlockColorRegistry.register(ChiseledBookshelfColors.slotTintSources(), bookshelves);

        ConfigScreenFactoryRegistry.INSTANCE.register(Scholar.ID, ConfigurationScreen::new);

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
              BookItemColorsReloadListener.ID, new BookItemColorsReloadListener());
        ResourceLoader.get(PackType.CLIENT_RESOURCES)
              .registerReloadListener(BookshelfDefaultColorsReloadListener.ID, new BookshelfDefaultColorsReloadListenerFabric());

        FabricLoader.getInstance().getModContainer(Scholar.ID).ifPresent(container -> {
            for (BuiltInResourcePacks.Pack pack : BuiltInResourcePacks.get()) {
                ResourceLoader.registerBuiltinPack(pack.id(), container, pack.name(), convertActivationType(pack.activation().fabric()));
            }
        });

        ScholarClient.KeyMappings.register(KeyMappingHelper::registerKeyMapping);

        HudElementRegistry.addLast(Scholar.identifier("tooltip"), InWorldTooltip::extract);

        FabricS2CPacketHandler.register();

        MenuScreens.ScreenConstructor<LecternSpreadMenu, LecternSpreadBookViewScreen> lecternViewScreenConstructor = LecternSpreadBookViewScreen::new;
        Registry.register(
              BuiltInClientRegistries.MENU_SCREEN,
              Objects.requireNonNull(BuiltInRegistries.MENU.getKey(Scholar.MenuTypes.LECTERN_SPREAD_BOOK_VIEW.get())),
              lecternViewScreenConstructor);

        MenuScreens.ScreenConstructor<LecternSpreadBookEditMenu, LecternSpreadBookEditScreen> lecternEditScreenConstructor = LecternSpreadBookEditScreen::new;
        Registry.register(
              BuiltInClientRegistries.MENU_SCREEN,
              Objects.requireNonNull(BuiltInRegistries.MENU.getKey(Scholar.MenuTypes.LECTERN_SPREAD_BOOK_EDIT.get())),
              lecternEditScreenConstructor);
    }

    private static @NonNull PackActivationType convertActivationType(BuiltInResourcePacks.ActivationType type) {
        return switch (type) {
            case DEFAULT_DISABLED -> PackActivationType.NORMAL;
            case DEFAULT_ENABLED -> PackActivationType.DEFAULT_ENABLED;
            case ALWAYS_ENABLED -> PackActivationType.ALWAYS_ENABLED;
        };
    }
}