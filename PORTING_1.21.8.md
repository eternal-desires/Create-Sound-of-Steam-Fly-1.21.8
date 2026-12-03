# Port to Fabric 1.21.8 / Create Fly

Base: CSOS-Team/SoundOfSteam tag `v0.9.2.1-1.21.1` (NeoForge 1.21.1, Create 6.0.10). The class list matches the
published `pipeorgans-0.9.2.1+1.21.1.jar`; resources are that jar's (including the datagen output, since datagen does
not run here). Target: Minecraft 1.21.8, Fabric API 0.136.1+1.21.8, Create Fly 1.21.8-6.0.9-2.

## Structure

- **Registration** (`registry/`): Create Fly has no Registrate. `PORegistration` queues blocks, items and block entity
  types while the `init` classes load and registers them in that order, so pipes and their extensions can refer to each
  other as upstream did. Tags, models and lang come from the data files.
- **Client/server split**: Create Fly ships a server jar without client classes and moves goggle tooltips, value boxes
  and audio into client code. Client-only members carry `@Environment(CLIENT)` (Fabric strips them on servers), the
  pipe block entity strips `IHaveGoggleInformation` with `@EnvironmentInterface`. The note link's pitch slot is a
  `ServerPipePitchScrollValueBehaviour` plus a client `PipePitchScrollValueBehaviour`; the key slot geometry is in
  `NoteLinkSlots` so the server can hit-test (the right click is a `UseBlockCallback` on both sides).
- **Menus** use Create Fly's menu types and `MenuProvider`; the client decodes the block entity in the screen factories
  (`client/POScreens`). Create Fly's `ItemStackHandler` is a vanilla `Container`.
- **Networking**: Fabric payloads (`network/AllPackets`), all client to server.
- **Mixins**: the boiler counts pipes through `attachedState.is(STEAM_WHISTLE)`; Create's whistle on windchests is two
  client mixins (Create Fly moved the whistle's sound and animation into client behaviours); mixins into Minecraft
  methods are remapped.

## 1.21.1 → 1.21.8

- Block callbacks (`affectNeighborsAfterRemoval`, block entity `destroy` for drops, `updateShape`, `neighborChanged`
  without the neighbour position: windchests now recompute and only change on a difference), `ValueInput`/`ValueOutput`
  NBT, `InteractionResult`, tooltips, GUI rendering (2D pose stack, `RenderPipelines` blits, ARGB text colours).
- Block state properties are looked up by identity now: pipes use Create's `WhistleBlock.WALL` (upstream did the same
  later, #121).
- Data: recipes in Create Fly's format (`tools/convert_recipes.py`), item model definitions in `assets/*/items`,
  extension loot tables without the `minecraft:air` entry (1.21.8 rejects the table), render layers in code instead of
  NeoForge's `render_type`.
- Upstream fixes after 0.9.2.1 included: contraption attachment of pipes/extensions, pipes in `create:brittle`.
- Fixed: the tracker bar's MIDI loader told `Minecraft.getInstance().player` about bad files, which crashes a dedicated
  server; `setValueSilent` no longer leaves a pending silent update when the value is unchanged; the tracker bar slot
  only takes music rolls from automation and holds one.

## Not ported

Datagen (the original's generated resources are used). The schematicannon placement mixin added upstream after 0.9.2.1.

## Verification (2026-12-02)

- `runGameTest` (14): mixin audit, registries, recipes (39), loot tables (49), advancements (26), shared tags; every
  pipe on a fluid tank with three extensions, pitch, contraption attachment and save/load; boiler counting a pipe and a
  base as whistles; a motor-driven fan into a windchest controller powering windchests, a pipe and Create's whistle on
  them; note link transmitter/receiver frequencies and the key-slot right click; a MIDI note through the keyboard relay
  to a note link; a generated MIDI file played from a music roll by a turning tracker bar; the three menus; drops.
- `runClientGameTest` with and without Flywheel, singleplayer and dedicated server: all 21 powered pipes start their
  sound (the sound engine reports them playing) and animate, synced pitch/goggles, goggle tooltips, screenshots of
  pipes, machines, menus, MIDI settings, ponder and items.
- `prodCheck` (13 checks) and `prodServe` + `prodClientTest`: the remapped jar on a real dedicated server with Create
  Fly's server jar, visited by a production client that opens the menus with real clicks.
