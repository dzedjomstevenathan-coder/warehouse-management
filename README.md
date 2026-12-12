# Warehouse Management Software (Java Swing + SQLite)

One complete application. Every team's part already exists in its own folder: read it, run it, improve it.

## Run it (Windows)
1. Install a JDK (check with `javac -version`). Keep this folder in a path WITHOUT spaces, e.g. `C:\warehouse`.
2. Double-click `build.bat`, then `run.bat`.
3. Login: `admin / admin123` (full access) or `staff / staff123` (no staff tab, cannot edit/delete products).
4. `test.bat` runs 22 automatic checks (login, roles, search, stock, profit, charts, PDF).

Linux/Mac: `./build.sh`, `./run.sh`, `./test.sh`.

## Folder rule: src/com/team<N>/<member names>/File.java
Open `src/com`: you see team1 ... team14. Inside a team: one folder per member (or per pair of members). Inside: their files.

| Team | Part | Folders | Requirement |
|------|------|---------|-------------|
| 1 | PDF report | src/com/team1/ -> chiajunior_essemekeren, mohammedhabilu_madahanelly | 3 |
| 2 | models, database, DAOs, search | src/com/team2/ -> cindy, diabel, fatia, steve | data + search |
| 3 | online / offline | src/com/team3/ -> eyebejoseph_kengnekalu_camillapegue_donlapbatista | 7, 10 |
| 4 | transaction history | src/com/team4/ -> mangabelinga_belabela_kamalben_barackmoukouang |  |
| 5 | stock input | src/com/team5/ -> awamark_fozohroyce_kwalarvictory_immaculatefutela | 4 |
| 6 | login, roles | src/com/team6/ -> atimlionel_azehbright, mifongnoel_mbitaserge | 5 |
| 7 | bar + pie charts | src/com/team7/ -> andelabissani_ayebebelinga_imaculadaadugu_bietekeclaude | 8 |
| 8 | transaction summary | src/com/team8/ -> baiyeako_eyongtarh, tangwantracy_nchangprince |  |
| 9 | share email / WhatsApp | src/com/team9/ -> mawabokounou_lipemlidjobmbock_angonibarbine_bwamlouis | 9 |
| 10 | profit | src/com/team10/ -> benogonoah_kouechiecalix_kufejesse_medjilenkuie |  |
| 11 | user interface + start-up | src/com/team11/ -> belingaernest, djoumessikeo, ejahemmanuel, mballandzana | 2 |
| 12 | staff management | src/com/team12/ -> members_to_add | 6 |
| 13 | tests | src/com/team13/ -> members_to_add | tests |
| 14 | demo + documentation | src/com/team14/ -> members_to_add | demo + docs |

## Who depends on whom
Team 2 (models + database + DAOs) -> everyone. team5 + team4 (data in) -> team8 summary + team10 profit -> team7 charts + team1 PDF -> team9 sharing.
team6 login -> team12 staff + team11 UI. team11 UI connects everything in `AppContext.java`.

## Database on several computers / offline
Edit `warehouse.properties` (created on first run): `shared.db.path=\\\\PC-NAME\\share\\warehouse.db`
- path reachable  -> ONLINE (all computers use the same file)
- path unreachable -> OFFLINE (works on a local file)
- empty -> LOCAL
Limit: changes made offline are NOT merged back into the shared file automatically.

## Sharing
Email and WhatsApp open the person's own app with the text filled in. A link cannot attach a file, so use
"Open PDF folder" and attach the PDF by hand.

## Rules for the team
Never commit `*.db`, `build/`, `warehouse.jar`. Keep your code in your own team folder. Be able to explain your files.
