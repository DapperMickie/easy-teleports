package com.duckblade.osrs.easyteleports.replacers.other;

import com.duckblade.osrs.easyteleports.EasyTeleportsConfig;
import com.duckblade.osrs.easyteleports.TeleportReplacement;
import com.duckblade.osrs.easyteleports.replacers.Replacer;
import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Text;

@Singleton
public class WildernessObelisk implements Replacer
{
	@Getter
	private boolean enabled;

	@Getter
	private List<TeleportReplacement> replacements = ImmutableList.of();

	@Override
	public void onConfigChanged(EasyTeleportsConfig config)
	{
		enabled = config.enableWildernessObelisk();
		replacements = ImmutableList.of(
			new TeleportReplacement("Level 13 Wilderness", config.replacementObelisk13()),
			new TeleportReplacement("Level 19 Wilderness", config.replacementObelisk19()),
			new TeleportReplacement("Level 27 Wilderness", config.replacementObelisk27()),
			new TeleportReplacement("Level 35 Wilderness", config.replacementObelisk35()),
			new TeleportReplacement("Level 44 Wilderness", config.replacementObelisk44()),
			new TeleportReplacement("Level 50 Wilderness", config.replacementObelisk50())
		);
	}

	@Override
	public boolean isApplicableToAdventureLog(Widget header)
	{
		return header != null && header.getText() != null
			&& "Select Obelisk destination".equalsIgnoreCase(Text.removeTags(header.getText()).trim());
	}
}
