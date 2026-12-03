package com.duckblade.osrs;

import com.duckblade.osrs.easyteleports.EasyTeleportsConfig;
import com.duckblade.osrs.easyteleports.TeleportReplacement;
import com.duckblade.osrs.easyteleports.replacers.jewellery.SlayerRing;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class SlayerRingTest
{
	@Test
	public void registersCustomWyrmscraigName()
	{
		SlayerRing ring = new SlayerRing();
		ring.onConfigChanged(new EasyTeleportsConfig()
		{
			@Override
			public String replacementSlayerWyrmscraig()
			{
				return "Wyrms";
			}
		});

		assertTrue(ring.getReplacements().contains(new TeleportReplacement("Wyrmscraig Cavern", "Wyrms")));
		assertTrue(ring.getReplacements().contains(new TeleportReplacement("Teleport to Wyrmscraig Cavern", "Wyrms")));
		assertTrue(ring.getReplacements().contains(new TeleportReplacement("Teleport to the Wyrmscraig Cavern", "Wyrms")));
	}
}
