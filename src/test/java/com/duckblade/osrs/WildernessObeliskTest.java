package com.duckblade.osrs;

import com.duckblade.osrs.easyteleports.EasyTeleportsConfig;
import com.duckblade.osrs.easyteleports.TeleportReplacement;
import com.duckblade.osrs.easyteleports.replacers.other.WildernessObelisk;
import org.junit.Test;

import static org.junit.Assert.*;

public class WildernessObeliskTest
{
	@Test
	public void defaultsKeepAllSixLevelsVisible()
	{
		WildernessObelisk obelisk = new WildernessObelisk();
		obelisk.onConfigChanged(new EasyTeleportsConfig() {});
		assertFalse(obelisk.isEnabled());
		assertFalse(obelisk.isApplicableToAdventureLog(null));
		int[] levels = {13, 19, 27, 35, 44, 50};
		assertEquals(levels.length, obelisk.getReplacements().size());
		for (int i = 0; i < levels.length; i++)
		{
			TeleportReplacement row = obelisk.getReplacements().get(i);
			assertEquals("Level " + levels[i] + " Wilderness", row.getOriginal());
			assertTrue(row.getReplacement().endsWith("Level " + levels[i]));
		}
	}

	@Test
	public void reloadUsesCustomAndBlankLabelsWithoutAccumulatingRows()
	{
		WildernessObelisk obelisk = new WildernessObelisk();
		obelisk.onConfigChanged(new EasyTeleportsConfig() {});
		obelisk.onConfigChanged(new EasyTeleportsConfig()
		{
			@Override
			public boolean enableWildernessObelisk()
			{
				return true;
			}

			@Override
			public String replacementObelisk13()
			{
				return "<col=123456>Home</col>";
			}

			@Override
			public String replacementObelisk19()
			{
				return "";
			}
		});
		assertTrue(obelisk.isEnabled());
		assertEquals(6, obelisk.getReplacements().size());
		assertEquals("<col=123456>Home</col>", obelisk.getReplacements().get(0).getReplacement());
		assertEquals("", obelisk.getReplacements().get(1).getReplacement());
	}
}
