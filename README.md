# TimeScape

TimeScape turns each RuneScape account into a timed challenge. On the first
login, choose a mode from the RuneLite sidebar. The countdown advances only
while that account is logged in and is saved separately for each RuneScape
profile.

| Mode       | Starting time | Per 1,000 XP |   Death |
| ---------- | ------------: | -----------: | ------: |
| Normal     |       120 min |      +60 sec | -30 min |
| Hardmode   |        60 min |      +45 sec | -45 min |
| Impossible |        30 min |      +30 sec | -60 min |

Only experience earned while logged in with an active run grants time, so
existing experience does not award historical time. Rewards can increase the
timer beyond its starting value. Once time reaches zero, the run expires and no
further rewards are granted.

An expired run blocks walking and normal game interactions locally while
leaving RuneLite controls and logout available. The plugin does not inject
input or modify server state. Resetting from the sidebar requires confirmation,
clears the account's TimeScape run, and returns it to mode selection.

Items listed in `items.json` begin locked for each profile. Search the item
catalog from the sidebar and purchase an item by spending its listed number of
seconds. One purchase unlocks every ID variation in that catalog entry. Locked
items can still be picked up, dropped, destroyed, examined, stored in the bank,
or equipped before the run begins, but their other interactions are blocked and
their inventory, bank, equipment, and shop sprites are darkened until purchased.
While a run is active, locked inventory items show only Drop, Destroy, and
Examine; bank, shop, and equipment menus are unchanged. Attempting a blocked
item action also names the missing unlock in the game chatbox.

Catalog entries can declare one or more `toolTypes`. Woodcutting currently uses
`WOODCUTTING_AXE`: Chop down remains visible, but the click is blocked when any
carried or equipped axe that the player's real Woodcutting level can use is
locked. This strict rule still blocks when another usable axe is unlocked,
because the game may select the stronger locked axe. An axe above the player's
real level is ignored, and carrying no cataloged axe leaves the game's normal
missing-tool behavior unchanged.
