package com.duckblade.osrs.easyteleports;

import com.duckblade.osrs.easyteleports.replacers.*;
import com.duckblade.osrs.easyteleports.replacers.diary.*;
import com.duckblade.osrs.easyteleports.replacers.jewellery.*;
import com.duckblade.osrs.easyteleports.replacers.other.*;
import com.duckblade.osrs.easyteleports.replacers.quest.*;
import com.duckblade.osrs.easyteleports.replacers.skillcapes.*;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.Point;
import net.runelite.api.events.BeforeMenuRender;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.Text;

import static net.runelite.api.MenuAction.GAME_OBJECT_FIRST_OPTION;

@Slf4j
@PluginDescriptor(
	name = "Easy Teleports",
	tags = {"Pharaoh's", "sceptre", "Xeric's", "talisman", "Kharedst's", "memoirs", "dueling", "achievement", "diary", "cape", "slayer", "ring", "Drakan's", "medallion", "shadows", "necklace", "passage", "pendant", "ates", "digsite", "max", "giantsoul", "elements", "teleport", "fairy"}
)
@Singleton
public class EasyTeleportsPlugin extends Plugin
{

	// Each configured mount has its own object ID and a shortened first option (e.g. "Honour").
	private static final Map<Integer, Function<EasyTeleportsConfig, String>> MOUNTED_XERIC_TELEPORTS = ImmutableMap.of(
		ObjectID.POH_AMULET_XERIC_LOOKOUT, EasyTeleportsConfig::replacementLookout,
		ObjectID.POH_AMULET_XERIC_GLADE, EasyTeleportsConfig::replacementGlade,
		ObjectID.POH_AMULET_XERIC_INFERNO, EasyTeleportsConfig::replacementInferno,
		ObjectID.POH_AMULET_XERIC_HEART, EasyTeleportsConfig::replacementHeart,
		ObjectID.POH_AMULET_XERIC_HONOUR, EasyTeleportsConfig::replacementHonour
	);

	private static final Map<Integer, EquipmentInventorySlot> ACTION_PARAM_1_TO_EQUIPMENT_SLOT =
		ImmutableMap.<Integer, EquipmentInventorySlot>builder()
			.put(25362447, EquipmentInventorySlot.HEAD)
			.put(25362448, EquipmentInventorySlot.CAPE)
			.put(25362449, EquipmentInventorySlot.AMULET)
			.put(25362457, EquipmentInventorySlot.AMMO)
			.put(25362450, EquipmentInventorySlot.WEAPON)
			.put(25362451, EquipmentInventorySlot.BODY)
			.put(25362452, EquipmentInventorySlot.SHIELD)
			.put(25362453, EquipmentInventorySlot.LEGS)
			.put(25362454, EquipmentInventorySlot.GLOVES)
			.put(25362455, EquipmentInventorySlot.BOOTS)
			.put(25362456, EquipmentInventorySlot.RING)
			.build();

	private static final int ACTION_PARAM_1_INVENTORY = InterfaceID.Inventory.ITEMS;

	private static final int GROUP_ID_JEWELLERY_BOX = 590;

	// The Nexus rebuilds these lists on open and when destinations change.
	private static final int NEXUS_DRAW_TELEPORTS = 2674;
	private static final int NEXUS_DRAW_AVAILABLE = 2271;
	private static final int NEXUS_DRAW_SLOTS = 2273;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private EventBus eventBus;

	private EventBus.Subscriber hoverSubscriber;
	private EventBus.Subscriber restoreSubscriber;
	private final Map<MenuEntry, String> hovered = new IdentityHashMap<>();

	@Inject
	private EasyTeleportsConfig config;

	@Inject
	private Set<Replacer> replacers;

    @Provides
    public Set<Replacer> provideReplacers(
            RingOfDueling ringOfDueling,
            SlayerRing slayerRing,
            NecklaceOfPassage necklaceOfPassage,
            DigsitePendant digsitePendant,
            GamesNecklace gamesNecklace,
            BurningAmulet burningAmulet,
            SkillsNecklace skillsNecklace,
            CombatBracelet combatBracelet,
            RingOfWealth ringOfWealth,
            AmuletOfGlory amuletOfGlory,
            SkillCapes skillCapes,
            RadasBlessing radasBlessing,
            KaramjaGloves karamjaGloves,
            MorytaniaLegs morytaniaLegs,
            DesertAmulet desertAmulet,
            ArdougneCloak ardougneCloak,
            DiaryCape diaryCape,
            KharedstMemoirs kharedstMemoirs,
            DrakansMedallion drakansMedallion,
            RingOfShadows ringOfShadows,
            EnchantedLyre enchantedLyre,
            Camulet camulet,
            EternalTeleportCrystal eternalTeleportCrystal,
            PharaohSceptre pharaohSceptre,
            WildernessObelisk wildernessObelisk,
            XericsTalisman xericsTalisman,
            PendantOfAtes pendantOfAtes,
            GhommalsHilt ghommalsHilt,
            GrandSeedPod grandSeedPod,
            RingOfTheElements ringOfTheElements,
            GiantsoulAmulet giantsoulAmulet,
            AncientShard ancientShard,
			DiskOfReturning diskOfReturning,
			SailorsAmulet sailorsAmulet,
			FairyRing fairyRing,
			PortalNexus portalNexus
    )
    {
        return ImmutableSet.of(
                ringOfDueling,
                slayerRing,
                necklaceOfPassage,
                digsitePendant,
                gamesNecklace,
                burningAmulet,
                skillsNecklace,
                combatBracelet,
                ringOfWealth,
                amuletOfGlory,
                skillCapes,
                radasBlessing,
                karamjaGloves,
                morytaniaLegs,
                desertAmulet,
                ardougneCloak,
                diaryCape,
                kharedstMemoirs,
                drakansMedallion,
                ringOfShadows,
                enchantedLyre,
                camulet,
                eternalTeleportCrystal,
                pharaohSceptre,
                wildernessObelisk,
                xericsTalisman,
                pendantOfAtes,
                ghommalsHilt,
                grandSeedPod,
                ringOfTheElements,
                giantsoulAmulet,
                ancientShard,
				diskOfReturning,
				sailorsAmulet,
				fairyRing,
				portalNexus
        );
	}

	@Override
	protected void startUp()
	{
		propagateConfig();
		if (eventBus != null)
		{
			restoreSubscriber = eventBus.register(BeforeMenuRender.class, this::finishMenuRender, -1);
			hoverSubscriber = eventBus.register(BeforeMenuRender.class, this::highlightDestination, 1);
		}
	}

	@Override
	protected void shutDown()
	{
		if (hoverSubscriber != null)
		{
			eventBus.unregister(hoverSubscriber);
			eventBus.unregister(restoreSubscriber);
			hoverSubscriber = null;
			restoreSubscriber = null;
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged e)
	{
		if (e.getGroup().equals(EasyTeleportsConfig.CONFIG_GROUP))
		{
			propagateConfig();
		}
	}

	private void propagateConfig()
	{
		this.replacers.forEach(r -> r.onConfigChanged(config));
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded e)
	{
		// chatbox dialog
		if (e.getGroupId() == InterfaceID.CHATMENU)
		{
			//InterfaceID.DIALOG_OPTION
			Widget chatbox = client.getWidget(InterfaceID.Chatmenu.OPTIONS);
			clientThread.invokeLater(() -> replaceWidgetChildren(chatbox, Replacer::isApplicableToDialog, config.enableShadowedText()));
		}

		if (e.getGroupId() == InterfaceID.PENDANT_OF_ATES)
		{
			Widget pendant = client.getWidget(InterfaceID.PendantOfAtes.TELEPORT_LAYER);
			clientThread.invokeLater(() -> replacePendantWidgetChildren(pendant, Replacer::isApplicableToAdventureLog, false));
		}

		// the scroll thing that xeric's talisman uses
		// annoyingly, the header text and teleport entries share a groupId (187.0 vs 187.3),
		// but don't share a parent with that same groupId, their parent is 164.16
		if (e.getGroupId() == InterfaceID.MENU)
		{
			clientThread.invokeLater(() ->
			{
				Widget advLogHeader = getAdventureLogHeader();
				replaceWidgetChildren(InterfaceID.Menu.LJ_LAYER2, 3, (r, w) -> r.isApplicableToAdventureLog(advLogHeader));
				// Fix for Xeric's talisman in poh
				Widget pohWidget = client.getWidget(InterfaceID.Menu.LJ_LAYER1);
				replaceWidgetChildren(pohWidget, (r, w) -> r.isApplicableToAdventureLog(advLogHeader));
			});
			return;
		}

		// jewellery box
		if (e.getGroupId() == GROUP_ID_JEWELLERY_BOX)
		{
			clientThread.invokeLater(() ->
			{
				Widget jewelleryBoxRoot = client.getWidget(GROUP_ID_JEWELLERY_BOX, 0);
				if (jewelleryBoxRoot == null)
				{
					return;
				}

				for (int i = 0; i < 6; i++)
				{
					replaceWidgetChildren(GROUP_ID_JEWELLERY_BOX, 2 + i, (r, w) -> r.isApplicableToJewelleryBox());
				}
			});
		}
	}


	public static final int PENDANT_OF_ATES_MAIN_TELEPORT_SCRIPT_ID = 6645;
	public static final int PENDANT_OF_ATES_TEXT_TELEPORT_SCRIPT_ID = 6646;

	@Subscribe
	private void onScriptPreFired(ScriptPreFired scriptPreFired)
	{
		if (scriptPreFired.getScriptId() == PENDANT_OF_ATES_TEXT_TELEPORT_SCRIPT_ID)
		{
			final Object[] stringStack = client.getObjectStack();
			final int stringStackSize = client.getObjectStackSize();
			if (stringStackSize == 1)
			{
				final String textToReplace = stringStack[0].toString();
				for (TeleportReplacement replacement : getApplicableReplacements(r -> r.isApplicableToScriptId(scriptPreFired.getScriptId())))
				{
					final String original = replacement.getOriginal();
					final String mapped = replacement.getReplacement();
					if (Strings.isNullOrEmpty(original) || isBlankReplacement(mapped))
					{
						continue;
					}

					if (textToReplace.contains(original) && !textToReplace.contains(mapped))
					{
						final String newText = textToReplace.replace(original, mapped);
						stringStack[0] = newText;
					}
				}
			}
		}
	}

	@Subscribe
	public void onScriptPostFired(ScriptPostFired scriptPostFired)
	{
		if (scriptPostFired.getScriptId() == PENDANT_OF_ATES_MAIN_TELEPORT_SCRIPT_ID)
		{
			Widget pendant = client.getWidget(InterfaceID.PendantOfAtes.TELEPORT_LAYER);
			clientThread.invokeLater(() -> replacePendantWidgetChildren(pendant, Replacer::isApplicableToAdventureLog, false));
		}
		else if (scriptPostFired.getScriptId() == NEXUS_DRAW_TELEPORTS)
		{
			replaceNexusDestinations(InterfaceID.TelenexusTeleport.TEXT1);
			replaceNexusDestinations(InterfaceID.TelenexusTeleport.EXTRAS);
		}
		else if (scriptPostFired.getScriptId() == NEXUS_DRAW_AVAILABLE)
		{
			replaceNexusDestinations(InterfaceID.Telenexus.NON_SLOTTED_LIST);
		}
		else if (scriptPostFired.getScriptId() == NEXUS_DRAW_SLOTS)
		{
			replaceNexusDestinations(InterfaceID.Telenexus.SLOTTED_LIST);
		}
	}

	private void replaceNexusDestinations(int componentId)
	{
		List<TeleportReplacement> replacements = getApplicableReplacements(Replacer::isApplicableToPortalNexus);
		if (replacements.isEmpty())
		{
			return;
		}

		Widget list = client.getWidget(componentId);
		Widget[] rows = list == null ? null : list.getChildren();
		if (rows == null)
		{
			return;
		}

		for (Widget row : rows)
		{
			if (row == null)
			{
				continue;
			}

			String text = row.getText();
			String renamed = renameNexusRow(text, replacements);
			if (!text.equals(renamed))
			{
				row.setText(renamed);
			}
		}
	}

	static String renameNexusRow(String text, List<TeleportReplacement> replacements)
	{
		// Keep the shortcut or indentation. A token match would also rename West Ardougne for Ardougne.
		String destination = text.substring(text.indexOf(':') + 1).stripLeading();
		for (TeleportReplacement replacement : replacements)
		{
			if (destination.equals(replacement.getOriginal()))
			{
				return text.substring(0, text.length() - destination.length()) + replacement.getReplacement();
			}
		}
		return text;
	}

	private void replaceWidgetChildren(int groupId, int entriesChildId, BiPredicate<Replacer, Widget> filterSelector)
	{
		Widget root = client.getWidget(groupId, entriesChildId);
		if (root == null)
		{
			return;
		}

		replaceWidgetChildren(root, filterSelector);
	}

	private void replacePendantWidgetChildren(Widget root, BiPredicate<Replacer, Widget> filterSelector, boolean shadowedText)
	{
		Widget[] children = root.getStaticChildren();
		if (children == null)
		{
			return;
		}

		List<TeleportReplacement> applicableReplacements = getApplicableReplacements(r -> filterSelector.test(r, root));

		for (Widget child : children)
		{
			applyReplacement(
					filterPendantAlreadyMapped(applicableReplacements, child.getName()),
					child,
					Widget::getName,
					Widget::setName,
					shadowedText
			);

			Widget[] actualChildren = child.getChildren();
			if (actualChildren == null)
			{
				return;
			}

			for (Widget actualChild : actualChildren)
			{
				applyReplacement(
						filterPendantAlreadyMapped(applicableReplacements, actualChild.getName()),
						actualChild,
						Widget::getName,
						Widget::setName,
						shadowedText
				);
				applyReplacement(
						filterPendantAlreadyMapped(applicableReplacements, actualChild.getText()),
						actualChild,
						Widget::getText,
						Widget::setText,
						shadowedText
				);

				Widget[] actualActualChildren = actualChild.getChildren();
				if (actualActualChildren == null)
				{
					continue;
				}

				for (Widget actualActualChild : actualActualChildren)
				{
					applyReplacement(
							filterPendantAlreadyMapped(applicableReplacements, actualActualChild.getName()),
							actualActualChild,
							Widget::getName,
							Widget::setName,
							shadowedText
					);
					applyReplacement(
							filterPendantAlreadyMapped(applicableReplacements, actualActualChild.getText()),
							actualActualChild,
							Widget::getText,
							Widget::setText,
							shadowedText
					);
				}
			}
		}
	}

	private static List<TeleportReplacement> filterPendantAlreadyMapped(
			List<TeleportReplacement> replacements, String currentValue
	)
	{
		if (currentValue == null || currentValue.isEmpty())
		{
			return replacements;
		}

		return replacements.stream()
				.filter(r -> {
					final String mapped = r.getReplacement();
					return mapped == null || !currentValue.contains(mapped);
				})
				.collect(java.util.stream.Collectors.toList());
	}

	private void replaceWidgetChildren(Widget root, BiPredicate<Replacer, Widget> filterSelector)
	{
		replaceWidgetChildren(root, filterSelector, false);
	}

	private void replaceWidgetChildren(Widget root, BiPredicate<Replacer, Widget> filterSelector, boolean shadowedText)
	{
		Widget[] children = root.getChildren();
		if (children == null)
		{
			children = root.getStaticChildren();
		}

		if (children == null)
		{
			return;
		}

		List<TeleportReplacement> applicableReplacements = getApplicableReplacements(r -> filterSelector.test(r, root));
		for (Widget child : children)
		{
			applyReplacement(applicableReplacements, child, Widget::getText, Widget::setText, shadowedText);
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded e)
	{
		// Uncomment to figure out what the action params are for different menu entries
		//log.debug("MenuEntryAdded: actionParam0={}, actionParam1={}, option={}, target={}",
		//		e.getActionParam0(), e.getActionParam1(), e.getOption(), e.getTarget());

		MenuEntry menuEntry = e.getMenuEntry();
		if (e.getActionParam1() == ACTION_PARAM_1_INVENTORY)
		{
			// PostMenuSort handles inventory entries unless the menu is already open.
			if (!client.isMenuOpen())
			{
				return;
			}

			List<TeleportReplacement> applicableReplacements =
					forMenuOption(menuEntry.getOption(),
							getApplicableReplacements(r -> r.isApplicableToInventory(getItemId(menuEntry))));

			clientThread.invokeLater(deferredReplacement(applicableReplacements,
					menuEntry, MenuEntry::getOption, MenuEntry::setOption));
			return;
		}

		if (isFairyRingEntry(menuEntry))
		{
			clientThread.invokeLater(() -> applyFairyRingReplacement(menuEntry));
			return;
		}

		EquipmentInventorySlot equipmentSlot = ACTION_PARAM_1_TO_EQUIPMENT_SLOT.get(e.getActionParam1());
		if (equipmentSlot != null)
		{
			List<TeleportReplacement> applicableReplacements =
					forMenuOption(menuEntry.getOption(),
							getApplicableReplacements(r -> r.getEquipmentSlot() == equipmentSlot));

			clientThread.invokeLater(deferredReplacement(applicableReplacements,
					menuEntry, MenuEntry::getOption, MenuEntry::setOption));
		}
	}

	// Stock Menu Entry Swapper (0) uses original names. Custom Menu Swaps (-1) matches the display names.
	@Subscribe(priority = -0.5f)
	public void onPostMenuSort(net.runelite.api.events.PostMenuSort e)
	{
		MenuEntry[] entries = client.getMenuEntries();
		for (MenuEntry me : entries)
		{
			if (me == null) continue;

			if (me.getType() == GAME_OBJECT_FIRST_OPTION)
			{
				Function<EasyTeleportsConfig, String> destination = MOUNTED_XERIC_TELEPORTS.get(me.getIdentifier());
				if (destination != null && config.enableXericsTalisman())
				{
					String label = destination.apply(config);
					if (!isBlankReplacement(label))
					{
						me.setOption(label);
					}
					continue;
				}
			}

			if (isInventoryEntry(me))
			{
				int itemId = getItemId(me);
				List<TeleportReplacement> reps =
						getApplicableReplacements(r -> r.isApplicableToInventory(itemId));
				applyReplacement(reps, me, MenuEntry::getOption, MenuEntry::setOption, false);
				Menu submenu = me.getSubMenu();
				if (submenu != null && !reps.isEmpty())
				{
					for (MenuEntry child : submenu.getMenuEntries())
					{
						applyReplacement(reps, child, MenuEntry::getOption, MenuEntry::setOption, false);
					}
				}
				continue;
			}

			if (isFairyRingEntry(me))
			{
				applyFairyRingReplacement(me);
				continue;
			}

			EquipmentInventorySlot slot = ACTION_PARAM_1_TO_EQUIPMENT_SLOT.get(me.getParam1());
			if (slot != null)
			{
				List<TeleportReplacement> reps =
						getApplicableReplacements(r -> r.getEquipmentSlot() == slot);
				applyReplacement(reps, me, MenuEntry::getOption, MenuEntry::setOption, false);
			}
		}

		client.setMenuEntries(entries);
	}

	// Run before Interface Styles draws HD or translucent menus at priority zero.
	private void highlightDestination(BeforeMenuRender event)
	{
		if (event.isConsumed())
		{
			return;
		}

		Point mouse = client.getMouseCanvasPosition();
		for (MenuEntry parent : client.getMenu().getMenuEntries())
		{
			var menu = parent.getSubMenu();
			// RuneLite exposes only the root scroll offset, so skip scrollable submenus.
			if (menu == null || menu.getMenuHeight() > client.getCanvasHeight()
				|| mouse.getX() <= menu.getMenuX()
				|| mouse.getX() >= menu.getMenuX() + menu.getMenuWidth())
			{
				continue;
			}

			// Native rows start below the 19px header, in reverse entry order.
			int y = mouse.getY() - menu.getMenuY() - 19;
			MenuEntry[] entries = menu.getMenuEntries();
			if (y < 0 || y >= entries.length * 15)
			{
				continue;
			}

			MenuEntry entry = entries[entries.length - 1 - y / 15];
			String option = entry.getOption();
			if (option == null || !option.contains("<col="))
			{
				continue;
			}

			EquipmentInventorySlot slot = ACTION_PARAM_1_TO_EQUIPMENT_SLOT.get(parent.getParam1());
			int itemId = isInventoryEntry(parent) ? getItemId(parent) : -1;
			if (getApplicableReplacements(r -> (slot != null && r.getEquipmentSlot() == slot)
				|| (itemId >= 0 && r.isApplicableToInventory(itemId))).stream()
				.anyMatch(r -> r.getReplacement().contains("<col=") && option.contains(r.getReplacement())))
			{
				hovered.put(entry, option);
				entry.setOption(option.replaceAll("<col=[^>]*>", "<col=ffff00>"));
			}
		}
	}

	private void finishMenuRender(BeforeMenuRender event)
	{
		if (!hovered.isEmpty())
		{
			try
			{
				if (!event.isConsumed())
				{
					client.drawOriginalMenu(255);
					event.consume();
				}
			}
			finally
			{
				hovered.forEach(MenuEntry::setOption);
				hovered.clear();
			}
		}
	}

	private void applyFairyRingReplacement(MenuEntry entry)
	{
		String option = entry.getOption();
		if (Strings.isNullOrEmpty(option))
		{
			return;
		}

		List<TeleportReplacement> replacements = getApplicableReplacements(r -> r instanceof FairyRing);
		String strippedOption = Text.removeTags(option).toUpperCase(java.util.Locale.ROOT);

		for (TeleportReplacement replacement : replacements)
		{
			String code = replacement.getOriginal();
			String mapped = replacement.getReplacement();
			if (Strings.isNullOrEmpty(code) || isBlankReplacement(mapped))
			{
				continue;
			}

			String codeUpper = code.toUpperCase(java.util.Locale.ROOT);
			String tokenRegex = "(^|[\\s\\-–—:|/()\\[\\],·]+)" + java.util.regex.Pattern.quote(codeUpper) + "($|[\\s\\-–—:|/()\\[\\],·]+)";
			if (!strippedOption.matches(".*" + tokenRegex + ".*"))
			{
				continue;
			}

			String formattedReplacement = mapped;
			if (!mapped.toUpperCase(java.util.Locale.ROOT).contains(codeUpper))
			{
				int lastClosingTag = mapped.lastIndexOf("</col>");
				if (lastClosingTag >= 0)
				{
					formattedReplacement = mapped.substring(0, lastClosingTag) + " (" + code + ")" + mapped.substring(lastClosingTag);
				}
				else if (mapped.contains("<col="))
				{
					formattedReplacement = mapped + " (" + code + ")</col>";
				}
				else
				{
					formattedReplacement = mapped + " (" + code + ")";
				}
			}

			String optTrimmed = Text.removeTags(option).trim();
			if (optTrimmed.toLowerCase(java.util.Locale.ROOT).startsWith("last-destination"))
			{
				entry.setOption("Last-destination (" + formattedReplacement + ")");
			}
			else if (optTrimmed.toLowerCase(java.util.Locale.ROOT).startsWith("ring-"))
			{
				entry.setOption("Ring-" + formattedReplacement);
			}
			else
			{
				entry.setOption(formattedReplacement);
			}
			break;
		}
	}

	private static boolean isFairyRingEntry(MenuEntry entry)
	{
		if (entry == null)
		{
			return false;
		}

		String target = Text.removeTags(entry.getTarget());
		if (target == null || target.isEmpty())
		{
			return false;
		}

		String targetLower = target.trim().toLowerCase(java.util.Locale.ROOT);
		return targetLower.contains("fairy ring")
			|| targetLower.contains("fairy tree")
			|| targetLower.equals("tree & ring");
	}

	private static boolean isInventoryEntry(MenuEntry entry)
	{
		Widget widget = entry.getWidget();
		return entry.getParam1() == ACTION_PARAM_1_INVENTORY ||
			widget != null && widget.getId() == InterfaceID.Inventory.ITEMS;
	}

	private static int getItemId(MenuEntry entry)
	{
		int itemId = entry.getItemId();
		if (itemId >= 0)
		{
			return itemId;
		}

		Widget widget = entry.getWidget();
		return widget == null ? itemId : widget.getItemId();
	}

	private List<TeleportReplacement> getApplicableReplacements(Predicate<Replacer> filter)
	{
		return replacers.stream()
			.filter(Replacer::isEnabled)
			.filter(filter)
			.flatMap(r -> r.getReplacements().stream())
			.filter(tr -> !isBlankReplacement(tr.getReplacement()))
			.collect(Collectors.toList());
	}

	static List<TeleportReplacement> forMenuOption(String option, List<TeleportReplacement> replacements)
	{
		if (replacements.stream().noneMatch(TeleportReplacement::isExactMatchOnly))
		{
			return replacements;
		}

		// Choose exact matches before PostMenuSort can rename another action to "Boat".
		String original = normalize(option);
		List<TeleportReplacement> fallback = new ArrayList<>();
		for (TeleportReplacement replacement : replacements)
		{
			if (!replacement.isExactMatchOnly())
			{
				fallback.add(replacement);
			}
			else if (original.equals(normalize(replacement.getOriginal())))
			{
				return List.of(replacement);
			}
		}
		return fallback;
	}

	private Widget getAdventureLogHeader()
	{
		Widget adventureLogRoot = client.getWidget(InterfaceID.Menu.LJ_LAYER2);
		if (adventureLogRoot == null)
		{
			return null;
		}

		Widget[] children = adventureLogRoot.getChildren();
		if (children == null || children.length < 2)
		{
			return null;
		}

		return children[1];
	}

	@Provides
	public EasyTeleportsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(EasyTeleportsConfig.class);
	}

	static <T> Runnable deferredReplacement(List<TeleportReplacement> replacements, T entry, Function<T, String> getter, BiConsumer<T, String> setter)
	{
		String originalOption = getter.apply(entry);
		return () ->
		{
			// PostMenuSort may have already renamed the option before the menu was sized.
			if (Objects.equals(originalOption, getter.apply(entry)))
			{
				applyReplacement(replacements, entry, getter, setter, false);
			}
		};
	}

	static <T> void applyReplacement(List<TeleportReplacement> replacements, T entry, Function<T, String> getter, BiConsumer<T, String> setter, boolean shadowedText)
	{
		String entryText = null;
		try
		{
			entryText = getter.apply(entry);
			if (Strings.isNullOrEmpty(entryText))
			{
				return;
			}

			final String normalizedEntry = normalize(entryText);

			final boolean isWidget = entry instanceof Widget;

			final String sep = "[\\s\\-–—:|/()\\[\\],·]+";

			for (TeleportReplacement replacement : replacements)
			{
				final String original = replacement.getOriginal();
				final String mapped   = replacement.getReplacement();

				if (Strings.isNullOrEmpty(original) || isBlankReplacement(mapped))
				{
					continue;
				}

				final String normalizedOriginal = normalize(original);

				boolean matched = false;
				boolean useWholeLineReplace = false;

				if (normalizedEntry.equals(normalizedOriginal))
				{
					matched = true;
					useWholeLineReplace = true;
				}
				else if (!replacement.isExactMatchOnly())
				{
					String tokenRegex = "(^|" + sep + ")"
							+ java.util.regex.Pattern.quote(normalizedOriginal)
							+ "($|" + sep + ")";
					if (normalizedEntry.matches(".*" + tokenRegex + ".*"))
					{
						matched = true;
						useWholeLineReplace = false;
					}
				}

				if (matched)
				{
					if (shadowedText && isWidget && (mapped.contains("<col=") || mapped.contains("</col>")))
					{
						Widget wEntry = (Widget) entry;
						wEntry.setTextShadowed(true);
						wEntry.revalidate();
					}

					if (useWholeLineReplace)
					{
						setter.accept(entry, mapped);
					}
					else
					{
						String newText = entryText.replace(original, mapped);
						setter.accept(entry, newText);
					}
					break;
				}
			}
		}
		catch (Exception e)
		{
			log.error("Failed to replace option [{}] on entry [{}]", entryText, String.valueOf(entry), e);
		}
	}


	private static String normalize(String text)
	{
		return text == null ? "" : Text.removeTags(text).replace('\u00A0', ' ').trim().toLowerCase(java.util.Locale.ROOT);
	}

	private static boolean isBlankReplacement(String s)
	{
		if (s == null)
		{
			return true;
		}
			String stripped = Text.removeTags(s);
			String normalized = stripped.replace("\u00A0", " ").trim();
			return normalized.isEmpty();
		}

}
