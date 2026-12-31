package com.duckblade.osrs.easyteleports;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MenuReplacementTest
{
	private static final String ORIGINAL = "Mount Karuulm";
	private static final String RENAMED = "<col=2a94ae>Mount Karuulm - Test</col>";
	private final AtomicReference<String> option = new AtomicReference<>(ORIGINAL);

	private Runnable queueReplacement()
	{
		return EasyTeleportsPlugin.deferredReplacement(List.of(new TeleportReplacement(ORIGINAL, RENAMED)),
			option, AtomicReference::get, AtomicReference::set);
	}

	@Test
	public void keepsTheLabelUsedToSizeTheMenu()
	{
		Runnable pending = queueReplacement();
		option.set(RENAMED); // PostMenuSort runs before the queued callback.
		pending.run();

		assertEquals(RENAMED, option.get());
	}

	@Test
	public void stillRenamesAnUnchangedSubmenuOption()
	{
		queueReplacement().run();

		assertEquals(RENAMED, option.get());
	}
}
