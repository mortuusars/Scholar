package io.github.mortuusars.scholar.client.gui;

import io.github.mortuusars.scholar.client.chiseled_bookshelf.ChiseledBookshelfTooltip;
import io.github.mortuusars.scholar.client.lectern.LecternTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.world.item.ItemStack;

public class InWorldTooltip {
    public static boolean extract(GuiGraphicsExtractor graphics) {
        if (Minecraft.getInstance().gui.hud.isHidden()) {
            return false;
        }
        return ChiseledBookshelfTooltip.extract(graphics)
              || LecternTooltip.extract(graphics);
    }

    public static void renderItemTooltip(GuiGraphicsExtractor graphics, ItemStack stack) {
        int x = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 + 16;
        int y = Minecraft.getInstance().getWindow().getGuiScaledHeight() / 2 - 9;
        TooltipRenderUtil.extractTooltipBackground(graphics, x, y, 18, 18, null);
        graphics.item(stack, x + 1, y + 1);
        graphics.setTooltipForNextFrame(Minecraft.getInstance().font, stack, x + 16, y + 12);
        graphics.extractDeferredElements(); // Renders the tooltip
    }
}
