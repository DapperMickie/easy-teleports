package com.duckblade.osrs.easyteleports;

import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MountedXericsTalismanTest
{
	@Mock private Client client;
	@Mock private EasyTeleportsConfig config;
	@InjectMocks private EasyTeleportsPlugin plugin;

	private MenuEntry entry(int id, MenuAction action)
	{
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getIdentifier()).thenReturn(id);
		when(entry.getType()).thenReturn(action);
		when(entry.getTarget()).thenReturn("<col=ffff>Xeric's Talisman");
		return entry;
	}

	@Test
	public void renamesOnlyTheMountedTeleport()
	{
		when(config.enableXericsTalisman()).thenReturn(true);
		when(config.replacementHonour()).thenReturn("<col=00ff00>Raids");
		int id = ObjectID.POH_AMULET_XERIC_HONOUR;
		MenuEntry honour = entry(id, MenuAction.GAME_OBJECT_FIRST_OPTION);
		MenuEntry menu = entry(id, MenuAction.GAME_OBJECT_SECOND_OPTION);
		MenuEntry configure = entry(id, MenuAction.GAME_OBJECT_THIRD_OPTION);
		MenuEntry remove = entry(id, MenuAction.GAME_OBJECT_FIFTH_OPTION);
		MenuEntry other = entry(ObjectID.POH_AMULET_DIGSITE, MenuAction.GAME_OBJECT_FIRST_OPTION);
		MenuEntry widget = entry(id, MenuAction.CC_OP);
		when(client.getMenuEntries()).thenReturn(new MenuEntry[]{remove, configure, menu, other, widget, honour});

		plugin.onPostMenuSort(new PostMenuSort());

		verify(honour).setOption("<col=00ff00>Raids");
		for (MenuEntry unchanged : new MenuEntry[]{menu, configure, remove, other, widget})
		{
			verify(unchanged, never()).setOption(anyString());
		}
	}

	@Test
	public void leavesDisabledAndBlankLabelsAlone()
	{
		MenuEntry entry = entry(ObjectID.POH_AMULET_XERIC_LOOKOUT, MenuAction.GAME_OBJECT_FIRST_OPTION);
		when(client.getMenuEntries()).thenReturn(new MenuEntry[]{entry});
		lenient().when(config.replacementLookout()).thenReturn("Shayzien");
		plugin.onPostMenuSort(new PostMenuSort());

		when(config.enableXericsTalisman()).thenReturn(true);
		when(config.replacementLookout()).thenReturn("<col=00ff00> </col>");
		plugin.onPostMenuSort(new PostMenuSort());
		verify(entry, never()).setOption(anyString());
	}
}
