package com.duckblade.osrs.easyteleports;

import com.duckblade.osrs.easyteleports.replacers.Replacer;
import com.duckblade.osrs.easyteleports.replacers.jewellery.BurningAmulet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.Point;
import net.runelite.api.events.BeforeMenuRender;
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

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MenuHoverTest
{
	@Mock private Client client;
	@Mock private EasyTeleportsConfig config;
	@Spy private EventBus bus = new EventBus(error -> { throw new AssertionError(error); });
	@Spy private Set<Replacer> replacers = new HashSet<>();
	@InjectMocks private EasyTeleportsPlugin plugin;

	@Test
	public void onlyRenderersSeeHighlightedDestination()
	{
		String colored = "<col=ff0000><img=1>Chaos Temple</col>";
		String highlighted = "<col=ffff00><img=1>Chaos Temple</col>";
		when(config.enableBurningAmulet()).thenReturn(true);
		when(config.replacementBurningChaosTemple()).thenReturn(colored);
		replacers.add(new BurningAmulet());
		plugin.startUp();

		Menu root = mock(Menu.class);
		Menu submenu = mock(Menu.class);
		MenuEntry rub = mock(MenuEntry.class);
		MenuEntry destination = mock(MenuEntry.class);
		MenuEntry other = mock(MenuEntry.class);
		when(client.getMenu()).thenReturn(root);
		when(client.getMenuEntries()).thenReturn(new MenuEntry[]{rub});
		when(root.getMenuEntries()).thenReturn(new MenuEntry[]{rub});
		when(rub.getSubMenu()).thenReturn(submenu);
		when(rub.getParam1()).thenReturn(InterfaceID.Inventory.ITEMS);
		when(rub.getItemId()).thenReturn(ItemID.BURNING_AMULET_5);
		when(submenu.getMenuX()).thenReturn(100);
		when(submenu.getMenuY()).thenReturn(50);
		when(submenu.getMenuWidth()).thenReturn(120);
		when(submenu.getMenuEntries()).thenReturn(new MenuEntry[]{other, destination});
		when(other.getOption()).thenReturn("<col=ff00ff>Other</col>");
		AtomicReference<String> label = new AtomicReference<>("Chaos Temple");
		when(destination.getOption()).thenAnswer(i -> label.get());
		when(destination.setOption(anyString())).thenAnswer(i -> {
			label.set(i.getArgument(0));
			return destination;
		});
		doAnswer(i -> {
			assertEquals(highlighted, label.get());
			return null;
		}).when(client).drawOriginalMenu(255);

		bus.register(plugin);
		bus.post(new PostMenuSort());
		assertEquals(colored, label.get());
		Point firstRow = new Point(101, 69);
		when(client.getMouseCanvasPosition()).thenReturn(firstRow, new Point(101, 84), firstRow);
		BeforeMenuRender nativeDraw = new BeforeMenuRender();
		bus.post(nativeDraw);
		assertTrue(nativeDraw.isConsumed());
		assertEquals(colored, label.get());
		bus.post(new BeforeMenuRender());
		verify(other, never()).setOption(anyString());

		// Interface Styles draws translucent native and HD menus at default priority.
		EventBus.Subscriber styles = bus.register(BeforeMenuRender.class, event -> {
			assertEquals(highlighted, label.get());
			client.drawOriginalMenu(160);
			event.consume();
		}, 0);
		bus.post(new BeforeMenuRender());
		assertEquals(colored, label.get());
		bus.unregister(styles);
		EventBus.Subscriber hd = bus.register(BeforeMenuRender.class, event -> {
			assertEquals(highlighted, label.get());
			client.draw2010Menu(255);
			event.consume();
		}, 0);
		bus.post(new BeforeMenuRender());
		assertEquals(colored, label.get());
		verify(client).drawOriginalMenu(160);
		verify(client).draw2010Menu(255);
		verify(client).drawOriginalMenu(255);

		// A later sort must still see and keep the configured label.
		bus.post(new PostMenuSort());
		assertEquals(colored, label.get());

		bus.unregister(hd);
		when(submenu.getMenuHeight()).thenReturn(600);
		when(client.getCanvasHeight()).thenReturn(500);
		BeforeMenuRender oversized = new BeforeMenuRender();
		bus.post(oversized);
		assertFalse(oversized.isConsumed());

		plugin.shutDown();
		bus.unregister(plugin);
		bus.post(new BeforeMenuRender());
		verify(client, times(5)).getMouseCanvasPosition();
	}
}
