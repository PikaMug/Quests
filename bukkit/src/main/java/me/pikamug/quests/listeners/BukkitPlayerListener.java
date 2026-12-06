@EventHandler(priority = EventPriority.HIGHEST)
public void onInventoryClickEvent(final InventoryClickEvent event) {
    final InventoryAction ac = event.getAction();

    // Fix: prevent NullPointerException when InventoryAction is null
    if (ac == null || ac.equals(InventoryAction.NOTHING)) {
        return;
    }

    if (BukkitItemUtil.isItem(event.getCurrentItem())
            && BukkitItemUtil.isJournal(event.getCurrentItem())) {
        if (ac.equals(InventoryAction.MOVE_TO_OTHER_INVENTORY)
                || ac.equals(InventoryAction.DROP_ALL_SLOT)
                || ac.equals(InventoryAction.DROP_ONE_SLOT)) {
            event.setCancelled(true);
            return;
        }
    } else if (BukkitItemUtil.isItem(event.getCurrentItem())
            && BukkitItemUtil.isJournal(event.getCursor())) {
        if (ac.equals(InventoryAction.MOVE_TO_OTHER_INVENTORY)
                || ac.equals(InventoryAction.DROP_ALL_CURSOR)
                || ac.equals(InventoryAction.DROP_ONE_CURSOR)) {
            event.setCancelled(true);
            return;
        }
    } else if (ac.equals(InventoryAction.SWAP_WITH_CURSOR)
            || ac.equals(InventoryAction.HOTBAR_SWAP)
            || ac.equals(InventoryAction.HOTBAR_MOVE_AND_READD)) {
        if (event.getHotbarButton() > -1) {
            final ItemStack item = event.getWhoClicked()
                    .getInventory().getItem(event.getHotbarButton());
            if (BukkitItemUtil.isItem(item) && BukkitItemUtil.isJournal(item)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    if (BukkitItemUtil.isItem(event.getCurrentItem())
            && BukkitItemUtil.isJournal(event.getCurrentItem())
            || BukkitItemUtil.isItem(event.getCursor())
            && BukkitItemUtil.isJournal(event.getCursor())) {
        int upper = event.getView().getTopInventory().getSize();
        if (event.getView().getTopInventory().getType().equals(InventoryType.CRAFTING)) {
            upper += 4;
        }
        final int lower = event.getView().getBottomInventory().getSize();
        final int relative = event.getRawSlot() - upper;
        if (relative < 0 || relative >= lower) {
            event.setCancelled(true);
            return;
        }
    }

    final BukkitQuester quester = plugin.getQuester(event.getWhoClicked().getUniqueId());
    final Player player = (Player) event.getWhoClicked();

    if (event.getView().getTitle().contains(BukkitLang.get(player, "quests"))) {
        final ItemStack clicked = event.getCurrentItem();
        if (BukkitItemUtil.isItem(clicked)) {
            event.setCancelled(true);
            for (final Quest quest : plugin.getLoadedQuests()) {
                final BukkitQuest bukkitQuest = (BukkitQuest) quest;
                if (bukkitQuest.getGUIDisplay() != null) {
                    final int i = BukkitItemUtil.compareItems(
                            clicked, bukkitQuest.prepareDisplay(quester), false);
                    if (i == 0 || i == -7) {
                        if (quester.canAcceptOffer(quest, true)) {
                            try {
                                quester.takeQuest(quest, false);
                            } catch (final Exception e) {
                                e.printStackTrace();
                            }
                        }
                        plugin.getFoliaLib().getScheduler().runLater(
                                () -> event.getWhoClicked().closeInventory(), 1L);
                        return;
                    }
                }
            }
        }
    }
}
