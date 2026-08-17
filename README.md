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
