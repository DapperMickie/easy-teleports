package com.duckblade.osrs.easyteleports.replacers.other;

import com.duckblade.osrs.easyteleports.EasyTeleportsConfig;
import com.duckblade.osrs.easyteleports.TeleportReplacement;
import com.duckblade.osrs.easyteleports.replacers.Replacer;
import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class PortalNexus implements Replacer
{
	@Getter(onMethod = @__(@Override))
	private volatile List<TeleportReplacement> replacements = ImmutableList.of();

	@Override
	public boolean isEnabled()
	{
		return !replacements.isEmpty();
	}

	@Override
	public void onConfigChanged(EasyTeleportsConfig config)
	{
		if (!config.enablePortalNexus())
		{
			replacements = ImmutableList.of();
			return;
		}

		replacements = ImmutableList.of(
			// Standard spellbook
			new TeleportReplacement("Varrock", config.replacementPortalNexusVarrock()),
			new TeleportReplacement("Grand Exchange", config.replacementPortalNexusGrandExchange()),
			new TeleportReplacement("Lumbridge", config.replacementPortalNexusLumbridge()),
			new TeleportReplacement("Falador", config.replacementPortalNexusFalador()),
			new TeleportReplacement("Camelot", config.replacementPortalNexusCamelot()),
			new TeleportReplacement("Seers' Village", config.replacementPortalNexusSeersVillage()),
			new TeleportReplacement("Kourend Castle", config.replacementPortalNexusKourendCastle()),
			new TeleportReplacement("Ardougne", config.replacementPortalNexusArdougne()),
			new TeleportReplacement("Civitas illa Fortis", config.replacementPortalNexusCivitasIllaFortis()),
			new TeleportReplacement("Watchtower", config.replacementPortalNexusWatchtower()),
			new TeleportReplacement("Yanille", config.replacementPortalNexusYanille()),
			new TeleportReplacement("Marim", config.replacementPortalNexusMarim()),
			new TeleportReplacement("Trollheim", config.replacementPortalNexusTrollheim()),
			new TeleportReplacement("Boat", config.replacementPortalNexusBoat()),
			new TeleportReplacement("Last Boat", config.replacementPortalNexusLastBoat()),

			// Ancient Magicks
			new TeleportReplacement("Paddewwa", config.replacementPortalNexusPaddewwa()),
			new TeleportReplacement("Senntisten", config.replacementPortalNexusSenntisten()),
			new TeleportReplacement("Kharyrll", config.replacementPortalNexusKharyrll()),
			new TeleportReplacement("Lassar", config.replacementPortalNexusLassar()),
			new TeleportReplacement("Dareeyak", config.replacementPortalNexusDareeyak()),
			new TeleportReplacement("Carrallanger", config.replacementPortalNexusCarrallanger()),
			new TeleportReplacement("Annakarl", config.replacementPortalNexusAnnakarl()),
			new TeleportReplacement("Ghorrock", config.replacementPortalNexusGhorrock()),

			// Lunar spellbook
			new TeleportReplacement("Lunar Isle", config.replacementPortalNexusLunarIsle()),
			new TeleportReplacement("Ourania", config.replacementPortalNexusOurania()),
			new TeleportReplacement("Waterbirth Island", config.replacementPortalNexusWaterbirth()),
			new TeleportReplacement("Barbarian Outpost", config.replacementPortalNexusBarbarianOutpost()),
			new TeleportReplacement("Port Khazard", config.replacementPortalNexusPortKhazard()),
			new TeleportReplacement("Fishing Guild", config.replacementPortalNexusFishingGuild()),
			new TeleportReplacement("Catherby", config.replacementPortalNexusCatherby()),
			new TeleportReplacement("Ice Plateau", config.replacementPortalNexusIcePlateau()),

			// Arceuus spellbook
			new TeleportReplacement("Arceuus Library", config.replacementPortalNexusArceuusLibrary()),
			new TeleportReplacement("Draynor Manor", config.replacementPortalNexusDraynorManor()),
			new TeleportReplacement("Battlefront", config.replacementPortalNexusBattlefront()),
			new TeleportReplacement("Mind Altar", config.replacementPortalNexusMindAltar()),
			new TeleportReplacement("Respawn", config.replacementPortalNexusRespawn()),
			new TeleportReplacement("Salve Graveyard", config.replacementPortalNexusSalveGraveyard()),
			new TeleportReplacement("Fenken' Castle", config.replacementPortalNexusFenkenstrainsCastle()),
			new TeleportReplacement("West Ardougne", config.replacementPortalNexusWestArdougne()),
			new TeleportReplacement("Harmony Island", config.replacementPortalNexusHarmonyIsland()),
			new TeleportReplacement("Cemetery", config.replacementPortalNexusForgottenCemetery()),
			new TeleportReplacement("Barrows", config.replacementPortalNexusBarrows()),
			new TeleportReplacement("Ape Atoll Dungeon", config.replacementPortalNexusApeAtollDungeon()),

			// Salt destinations
			new TeleportReplacement("Troll Stronghold", config.replacementPortalNexusTrollStronghold()),
			new TeleportReplacement("Weiss", config.replacementPortalNexusWeiss())
		);
	}

	@Override
	public boolean isApplicableToPortalNexus()
	{
		return true;
	}
}
