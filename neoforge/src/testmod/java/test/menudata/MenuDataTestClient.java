package test.menudata;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Author: MrCrayfish
 */
@RegistryContainer(clientOnly = true)
public class MenuDataTestClient
{
    public static final ClientRegistryEntry<?> TEST_MENU_SCREEN = ClientRegistryEntry.menuScreen(MenuDataTest.TEST_MENU, () -> TestScreen::new);

    public static class TestScreen extends AbstractContainerScreen<MenuDataTest.TestMenu>
    {
        public TestScreen(MenuDataTest.TestMenu menu, Inventory playerInventory, Component title)
        {
            super(menu, playerInventory, title);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor extractor)
        {
            extractor.text(this.font, Integer.toString(this.menu.getCount()), 0, 0, 0xFFFFFFFF);
            extractor.text(this.font, this.menu.getMessage(), 0, 20, 0xFFFFFFFF);
        }
    }
}
