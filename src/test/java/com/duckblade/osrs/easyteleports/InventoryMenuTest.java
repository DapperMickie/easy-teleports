package com.duckblade.osrs.easyteleports;

import com.duckblade.osrs.easyteleports.replacers.Replacer;
import com.duckblade.osrs.easyteleports.replacers.jewellery.RingOfDueling;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.eventbus.EventBus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class InventoryMenuTest
{
	@Mock private Client client;
	@Mock private EasyTeleportsConfig config;
	@Spy private Set<Replacer> replacers = new HashSet<>();
	@InjectMocks private EasyTeleportsPlugin plugin;

	@Test
	public void renamesRubDestinationAfterStockSwapsAndBeforeCustomSwaps()
	{
		when(config.enableRingOfDueling()).thenReturn(true);
		when(config.replacementEmirsArena()).thenReturn("Duel Arena");
		replacers.add(new RingOfDueling());
		plugin.startUp();

		MenuEntry rub = mock(MenuEntry.class);
		Menu submenu = mock(Menu.class);
		MenuEntry destination = mock(MenuEntry.class);
		when(client.getMenuEntries()).thenReturn(new MenuEntry[]{rub});
		when(rub.getParam1()).thenReturn(InterfaceID.Inventory.ITEMS);
		when(rub.getItemId()).thenReturn(ItemID.RING_OF_DUELING_3);
		when(rub.getOption()).thenReturn("Rub");
		when(rub.getSubMenu()).thenReturn(submenu);
		when(submenu.getMenuEntries()).thenReturn(new MenuEntry[]{destination});
		when(destination.getOption()).thenReturn("Emir's Arena");

		EventBus bus = new EventBus(error -> { throw new AssertionError(error); });
		bus.register(plugin);
		bus.register(PostMenuSort.class, e -> verify(destination, never()).setOption(anyString()), 0);
		bus.register(PostMenuSort.class, e -> verify(destination).setOption("Duel Arena"), -1);
		bus.post(new PostMenuSort());
		verify(rub, never()).setOption(anyString());
	}
}
