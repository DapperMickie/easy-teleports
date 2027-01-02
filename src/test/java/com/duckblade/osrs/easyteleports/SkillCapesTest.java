package com.duckblade.osrs.easyteleports;

import com.duckblade.osrs.easyteleports.replacers.skillcapes.SkillCapes;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SkillCapesTest
{
	private final SkillCapes capes = new SkillCapes();

	private void configure(String boat, String lastBoat)
	{
		capes.onConfigChanged(new EasyTeleportsConfig()
		{
			@Override
			public String replacementMaxCapeBoat()
			{
				return boat;
			}

			@Override
			public String replacementMaxCapeLastBoat()
			{
				return lastBoat;
			}
		});
	}

	private String replace(String option)
	{
		AtomicReference<String> entry = new AtomicReference<>(option);
		List<TeleportReplacement> replacements = capes.getReplacements();
		List<TeleportReplacement> queued = EasyTeleportsPlugin.forMenuOption(option, replacements);
		// PostMenuSort runs before the queued MenuEntryAdded callback.
		EasyTeleportsPlugin.applyReplacement(replacements, entry, AtomicReference::get, AtomicReference::set, false);
		EasyTeleportsPlugin.applyReplacement(queued, entry, AtomicReference::get, AtomicReference::set, false);
		return entry.get();
	}

	@Test
	public void keepsBoatColorsDistinctAcrossSailingAndMaxCapes()
	{
		String boat = "<col=00ffff>Boat</col>";
		String lastBoat = "<col=ff7700>Boat</col>";
		configure(boat, lastBoat);

		assertEquals(boat, replace("Teleport to a boat"));
		assertEquals(boat, replace("Boat"));
		assertEquals(lastBoat, replace("Teleport to a boat (last one)"));
		assertEquals(lastBoat, replace("Last Boat"));
	}

	@Test
	public void boatAloneLeavesLastBoatAndOtherActionsUntouched()
	{
		configure("Choose boat", "");

		assertEquals("Choose boat", replace("Teleport to a boat"));
		assertEquals("Teleport to a boat (last one)", replace("Teleport to a boat (last one)"));
		assertEquals("Last Boat", replace("Last Boat"));
		assertEquals("Rename Boat", replace("Rename Boat"));
		assertEquals("Teleport boat to the Pandemonium", replace("Teleport boat to the Pandemonium"));
	}
}
