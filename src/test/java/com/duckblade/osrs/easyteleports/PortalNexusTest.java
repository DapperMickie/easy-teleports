package com.duckblade.osrs.easyteleports;

import com.duckblade.osrs.easyteleports.replacers.other.PortalNexus;
import java.util.List;
import org.junit.Test;

import static com.duckblade.osrs.easyteleports.EasyTeleportsPlugin.renameNexusRow;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PortalNexusTest
{
	@Test
	public void renamesAncientSpellsWithoutChangingShortcutsOrIndentation()
	{
		PortalNexus nexus = new PortalNexus();
		nexus.onConfigChanged(new EasyTeleportsConfig() {});
		assertFalse(nexus.isEnabled());

		nexus.onConfigChanged(new EasyTeleportsConfig()
		{
			@Override
			public boolean enablePortalNexus()
			{
				return true;
			}

			@Override
			public String replacementPortalNexusKharyrll()
			{
				return "<col=00ff00>Canifis</col>";
			}
		});

		assertTrue(nexus.isEnabled());
		String shortcut = "<col=ffffff>A</col> :  ";
		assertEquals(shortcut + "<col=00ff00>Canifis</col>", renameNexusRow(shortcut + "Kharyrll", nexus.getReplacements()));
		assertEquals("    <col=00ff00>Canifis</col>", renameNexusRow("    Kharyrll", nexus.getReplacements()));
	}

	@Test
	public void matchesTheEntireDestination()
	{
		List<TeleportReplacement> replacements = List.of(new TeleportReplacement("Ardougne", "Market"));
		assertEquals("Market", renameNexusRow("Ardougne", replacements));
		assertEquals("West Ardougne", renameNexusRow("West Ardougne", replacements));
	}
}
