# Create: Sound of Steam — Fabric 1.21.8 (Create Fly)

Unofficial Fabric port of [Create: Sound of Steam](https://github.com/CSOS-Team/SoundOfSteam) (pipe organs for Create)
0.9.2.1 to **Minecraft 1.21.8** with **[Create Fly](https://modrinth.com/mod/create-fly) 1.21.8-6.0.9-2**.

All 21 organ pipes with their extensions and goggles, pipe bases, windchests and windchest controllers, note links,
keyboard relay (live MIDI keyboard input), tracker bar with music rolls, roll authoring table, ponder scenes,
advancements and recipes.

## This repository has no assets

Sound of Steam's textures, models, sounds, translations and ponder scenes are **All Rights Reserved** by the Sound of
Steam Development Team, so they are not in this repository and there is no prebuilt jar here. The port's code is
MIT like upstream's. To build a working jar, restore the assets from your own copy of the original mod
([Modrinth](https://modrinth.com/mod/create-sound-of-steam), `pipeorgans-0.9.2.1+1.21.1.jar`):

```
python tools/fetch_assets.py path/to/pipeorgans-0.9.2.1+1.21.1.jar
gradle build
```

## Install

Server and client both need:

- Fabric Loader ≥ 0.17.2 and Fabric API for 1.21.8
- Create Fly 1.21.8-6.0.9-2 or newer
- this jar (Forge Config API Port is bundled inside)

Configs: `config/pipeorgans-client.toml` (sound volume, max sound channels, …) and the per-world
`serverconfig/pipeorgans-server.toml` (MIDI upload limits). Uploaded MIDI files are kept in `midi_files/` of the server.

## What differs from the NeoForge original

See [PORTING_1.21.8.md](PORTING_1.21.8.md). In short: registration without Registrate, Create Fly's split of client
and server behaviours (sounds, goggle tooltips, value boxes, menus), the 1.21.8 data formats, and a few upstream
fixes made after 0.9.2.1 (pipes counting as whistles on a boiler, contraption attachment, brittle tag).

## Building and testing

```
gradle build                       # jar in build/libs
gradle runGameTest                 # 14 server game tests
gradle runClientGameTest [-Pflywheel_off=true]   # singleplayer + dedicated server, screenshots
gradle prodCheck -Pprod_run=true   # remapped jar on a real dedicated server with Create Fly's server jar
gradle prodServe -Pprod_run=true   # then: gradle prodClientTest -Pprod_run=true -Pprod_connect=localhost:25565
```

`prodCheck`/`prodServe` expect Create Fly's server jar at `../prod-libs/create-fly-1.21.8-6.0.9-2-server.jar`.

## Credits and license

Sound of Steam is made by FinchyMcFinch, Deanosaur75 and the Sound of Steam Development Team (see `CREDITS.txt`).
The code is MIT licensed; the assets are All Rights Reserved by the Sound of Steam team (see `LICENSE`) and are not included here.
This port is not affiliated with or endorsed by them; please report problems with this port here, not upstream.
