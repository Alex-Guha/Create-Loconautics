# Loconautics Changelog

## Ver 0.1.5BETA

### Bug Fixes
- Firebox ends keep their back wall and glow when a boiler joins them.
- Swivel bearings on a physics build disassemble again instead of leaving their part loose.
- Curved track no longer renders twice after you build more track nearby.
- Smoke and steam no longer get stuck in the air after unfreezing the game tick.
- Panel switches, levers and buttons can link to a nozzle socket.
- A wrench rotates hose connectors and empty rope connectors instead of breaking them.
- Panel parts copied with a schematic drive the copy instead of the original.
- Steel cables and hoses survive schematic prints, the schematicannon charges one item each.
- A turntable printed together with its plate turns the new plate, not the old one.
- Taking a schedule back no longer leaves the train braked.
- Resuming a schedule from CC leaves for the next stop.
- Heavy trains start braking earlier for red signals.
- A schedule ending on a waypoint brakes the train to a stop.
- Throttle cards keep their percent on trains that were far away.
- Fold hints stay hidden while you hold an item, like normal tooltips.
- Boiler bogey pistons stay on their side when a station assembles the train.
- Saving the world no longer hangs when a steel cable reaches into an unloaded chunk.
- Conductor hats no longer flash back to the Create hat when a train loads.
- Unloaded trains keep their car order through a save and reload.
- Long unloaded trains no longer freeze in place while they run a schedule.
- Scheduled trains no longer freeze after the driver car reloads at a station.
- Wagons no longer creep into a stopped locomotive at a station after a reload.
- The locomotive gauge fuel time counts every fuel item left in the portable engine.
- Blocks linked to a panel show their power on every player screen.
- Trains you leave unsteered no longer turn off on their own at switches.
- Panel parts no longer load far chunks to reach a block they are bound to.
- A ctrl picked panel part can be bound to a new block or unbound again.
- Picked or broken panel parts keep showing which block they are bound to.
- Bound panel parts keep their blocks when a train is assembled.
- Long trains stop losing cars when the world loads them back.
- A Transmission fed at odd speeds no longer crashes the game.
- Trains stored with retrieve can be placed after a restart.
- Industrial iron rods can be crafted with experimental features off.
- Boiler bogeys, red headlights and the red small engine drop when mined.
- A locked throttle lets the train stop once the engine loses power.
- Knuckles and buffers stay on when a Create train is disassembled.
- Smokestacks built on a sunk one no longer float.
- Wrenching a Transmission on a shaft side turns its model around.
- Derailed trains spin their wheels on key presses, burning boiler steam.
- Derailed trains keep sliding on ice when you hold forward.
- Derailed wheel sparks and sounds start when the wheels touch ground.
- Knuckles stay apart after you wrench them uncoupled.
- Derailed knuckle pairs no longer keep coupling and breaking.
- Knuckles let go of cars destroyed while theirs was unloaded.
- Turned or mirrored schematics keep the Transmission signal sides.
- Steel cables forget their first end once its block is gone.

### Added
- Small engines take fuel through the nozzle face, the same as the bottom.
- Colored blocks share one slot in the creative tab, right click it to see every color.
- Nozzle sockets come in all 16 colors, craft one with a dye to recolor it.
- Dashboards hold two items like an item frame, sneak right click takes one out.
- Fluid tanks touching a boiler or firebox join its water supply and only take water.
- Bolted Casing can encase glass fluid pipes too.
- Bolted Casing encases shafts, cogwheels and fluid pipes in 17 colors.
- New creative tab Loco's Building Blocks with Deco and Blocks sections.
- Right click a Bolted Casing with a shaft, cogwheel or pipe to encase it in place.
- A wrench on the edge of any connected texture block cuts or rejoins that seam.
- Boiler Bogey tooltip shows its stress formula.
- Narrow and wide boiler bogeys fit Railways gauges, folded in the creative tab.
- Folded creative tab slots fold in JEI too, right click a folder to open it.
- Headlight blocks come in four types and sixteen colors, lit lenses follow redstone.
- Headlights cast light beams with glare, haze and optional shadows.
- A Vanilla Light setting swaps headlight beams for plain Minecraft light.
- Hold Ctrl over a headlight item to open its settings.
- Bound panel parts show a cube on their block when held or toggled in their screen.
- Panel parts other than gauges can bind up to eight blocks.
- Moving dashed lines show which blocks a panel part drives.
- Panel parts bind single headlights in a shared block.
- Boiler bogey parts are craftable items, in industrial iron or dyed.
- Boiler bogeys take their parts from a toolbox screen.
- Train wheels come in dye colors and industrial iron.
- Boiler bogeys can have a longer chassis.
- Boiler bogeys take up to six wheel pairs.
- Train wheels fit the wheel mount from Offroad.
- Steering turns a derailed train slowly on the ground.

### Changed
- Trains pop through nether portals whole as soon as they touch one.
- Portal twins are experimental now, turn them on in the experimental config.
- A powered nozzle socket lets go of its nozzle and keeps the lid shut.
- The front of a boiler locomotive is the side with the pistons.
- Bearing Axle, Steam Takeoff and Hose Winch tooltips show their stress as a formula.
- Headlights place and stay without a block holding them.
- Panel parts only bind within redstone link range and in the same dimension.
- Folded creative tab slots open as a bubble menu.
- Boiler bogey tops are gray now.
- Boiler goggles tell you to fill the Boiler Bogey frequencies.

### Removed
- Hullsteel sockets no longer feed water to fireboxes or link to hose nozzles.
- A shaft behind the Turntable Bearing no longer powers machines on its plate.

### Ponder
#### Bolted Casing
- Added scenes for encasing shafts and fluid pipes with Bolted Casing.

## Ver 0.1.4BETA

### Bug Fixes
- Boiler parts can be targeted on their whole shape, not only the center.
- Railways boilers and smokeboxes now count as boiler bodies.
- Boiler lighting and shovel sounds play where the train is.
- A boiler with a steady water supply stays full, not a little short.
- The Creative Train Relocator no longer crashes the creative tab with a missing model.
- Scheduled steam trains no longer report no steam right after loading.
- Slow starts no longer play the wheel grinding sound.
- Safety valves stop blowing when their boiler is broken or gone.
- Steam Takeoff no longer darkens the blocks around it, untested.
- Pumps now pull water through a hose from an open pipe end.
- Pipes show moving fluid when a hose carries it.
- Raised smokestacks no longer turn black next to full blocks.
- Boiler bodies keep one even color next to other blocks.
- Lava buckets burned in a firebox leave their empty bucket.
- Boiler whistles stop blowing when their boiler is broken.
- Boiler parts on a train can be targeted on their whole shape.
- Carts no longer keep old roll, coupler and rerail state after a relocate or rerail.
- Copycat items no longer drop on the ground when a train crosses a portal.
- ISSUE 197: Bearing axle bogeys no longer crash the game when their model is not ready.
- Trains no longer jump or stall when they run off the end of a track.
- Unloaded trains stop at a dead end instead of running off it when loaded.
- Chat now says a car could not grip its track instead of no track.
- Parts on top of an upright boiler no longer float 8 pixels up.
- Cars no longer sway on their own over rail seams and junctions.
- Cars lean outward in curves and keep every wheel on the rail.
- Steady pushes no longer float a car above the rail.
- Bogey wheels no longer pull a leaning car back and forth.
- Bogeys roll with the car in both driving directions.
- Bogeys level out when the car stops leaning, with no sudden step.
- A rake that fails a portal crossing returns every car home, still coupled.
- Tanks, vaults and belts on a car keep their contents after a portal crossing.
- A rope with no holder drops as an item when a car crosses a portal.
- A rope to a body left behind is cut and dropped when a car crosses a portal.
- A car that cannot load after a portal crossing no longer leaves a ghost train behind.
- A rake with an unloaded coupled car is refused at a portal, not split.
- Long trains no longer slow the server down.
- A train saved while moving no longer jumps to another spot when the world loads.
- A train whose track was removed comes back off the rails on reload, not lost.
- Unloaded trains keep their car gaps after a reload and announce a departure once.
- A train that half leaves view parks as a whole instead of pulling cars with no body.
- Track observers see unloaded trains pass, unless the observer has a filter.
- Knuckles lock when a panel switch bound to them is turned on.
- Derailed cars no longer hang in the air when pushed or dragged while rerailing.
- Editing track near a train no longer resets its speed or makes it miss its station.
- A car with one loose bogey no longer fully derails when the track under that bogey breaks.
- Lopsided cars stop retrying the rerail after two quick roll offs, even after nearby track edits.
- Rerailed cars turn into place over a second instead of snapping the last few degrees.
- Derailed cars no longer rerail with one bogey left off the track.
- Chat says a car left a portal with no track instead of a raw text key.
- A strong plunger pull can lift a car off the rail again.
- A bogey that slips off later no longer loses its pull as if it ran off a track end.
- Cars lifted off the rail keep the speed they had instead of nearly stopping.
- The Physics Staff no longer throws cars off the rail with external force derail off.
- With curve derail off, cars no longer roll off the rail in curves.
- Cars drop off a track end right away instead of floating past it first.
- Breaking the track under a moving car drops it at once instead of two seconds later.
- A derail plays one crash, and the heavy thud waits until the car hits the ground.
- Chat says a car lost its bogeys instead of claiming the track is missing.
- The coupling stress warning reaches the driver when one bogey is pulled off.
- Cars thrown off with the physics staff keep rerailing instead of being called too lopsided.
- Derailed carts no longer twitch on the spot when only one bogey can reach the rail.
- Winch hoses no longer jump or lag behind the nozzle on a moving train.
- Hoses and steel cables no longer show up in another dimension.
- Hose Winches keep working after a reload, no need to break and place them back.
- Hose Nozzles no longer get flung away when hooked to a Hose Winch.
- Hose Nozzles turn freely again, the hose no longer fights the nozzle it is hooked to.
- A bogey placed on a physics body turns it into a train right away, untested.
- A train made from a placed bogey no longer jerks around on its first rerail, untested.
- Cars with long wheel plates no longer flip over right after they rerail.
- Derailed Railways cars only rerail onto track their bogeys can run on, untested.
- Bogeys no longer bounce when a car drops onto the track.
- Loose bogeys follow their wheel plate smoothly instead of skipping some ticks.
- Hose and steel cable length configs apply to winch ropes.
- Rail seams no longer cause a small lag spike every second.
- Rollers on Sable trains break blocks in tunnel mode without a paving block.
- Analog controller speed limit moves one bar segment per scroll, like Create.
- Deployers lay track along the car on a turned train.
- Breaking a train block through a portal needs the right tool and drops its items at you.
- Coupled cars no longer shove each other apart while crossing a portal, untested.
- Trains wait at a portal until the far side has loaded, untested.
- Trackless cars coupled into a train cross portals with it, untested.
- Bogeys still behind a portal keep turning after the train crosses, untested.
- Boiler barrel ends no longer cut into the shell.
- Holding Space while standing still approaches the station again.
- Boiler bogeys with no wheels show plain side plates where the axle boxes were open.
- Boiler bogeys put their pistons on the side you place them from.

### Added
- Boilers show a level in the goggles, set by their size and fire.
- Fuel quality sets the boiler fire limit, wood is weakest and coal blocks strongest.
- Redstone signal sets the boiler burn, 0 is full and 15 banks the fire.
- Boiler goggles show the power in use out of the total.
- Sneak on a working boiler to blow the train whistle.
- Steam whistles can sit on boiler bodies, firebox bodies and Steam n Rails boilers.
- Whistles sit on the round boiler, extensions included.
- Whistles on a boiler blow with redstone once it has pressure.
- Whistle sound and steam get stronger with boiler pressure.
- Panel parts can power any Redstone block listed in a datapack.
- Boiler Bogey drives steam trains from the analog controller.
- A shovel on a lit firebox door puts the fire out.
- Panel parts control the boiler burn, 0 burns full and 15 idles.
- Panel gauges can show how strong the boiler fire burns.
- A powered smart safety valve opens fully and blows off the pressure.
- Analog controller autofill reads the frequencies of the Boiler Bogey.
- Shift right click copies frequencies between the controller and the Boiler Bogey.
- Schedules run on trains driven by a Boiler Bogey.
- The firebox crackles like a blaze burner, and the sound follows its state.
- Schedules get a boiler fire entry that sets the burn.
- Fumes pile up in a firebox with no smokestack and burst out when the door opens.
- Flames burn inside the firebox and sparks fly out of the open door.
- Unloaded steam trains on a schedule stop when the fuel runs out, the owner gets told.
- Datapacks can set the fuel grade of any item.
- Lava buckets, blaze rods and blaze powder light the boiler.
- A config option scales how fast boilers burn fuel.
- Cold boilers lose their heat while the train is unloaded.
- Gauges can show the boiler level and the bogey power.
- The Boiler Bogey crafts from a Redstone Link, Boiler Tubes and Industrial Iron.
- A driving Boiler Bogey eases pressure down to 70 percent, keeping the valve shut.
- Railways smokeboxes hold water in a boiler, untested.
- A boiler that overpressures gives the Too Much Pressure advancement.
- Smokestacks show a placement ghost when you click a smokestack or boiler host.
- Hold Alt over a boiler body or firebox to see its water capacity.
- Single bogey cars lift their wheels on one side like other cars.
- The /loconautics lost command lists trains whose body went missing and can find them again.
- Grabbed objects keep the angle you turned them to and turn with your view.
- Holding something shows which key rotates it, like Create's hints.
- Datapacks can add engine fuels, with RPM and burn time per fluid.
- Sneak placing a Firebox raises it, and parts on it rise too.
- Wheel wobble and plate size are set per bogey in a datapack, bigger bogeys wobble less.
- Smokestack column height is a server config, default 6 blocks.
- Panel gauges can read industrial tank contents and fill.
- The wrench cuts or rejoins seams between boiler bodies and fireboxes.
- Smokestacks, safety valves and hatches sit on the slanted boiler sides.
- Fireboxes come in the five boiler body styles, in every dye and metal color.

### Changed
- Steam takeoff power follows the boiler level, 16384 SU per level.
- Boilers need flint and steel or a fire charge to light.
- Boiler failures only put the fire out, nothing explodes.
- Fireboxes join in a straight line of three, a fourth starts its own.
- Bigger boilers take longer to warm up.
- Fireboxes have the round boiler hitbox and stack by clicking an end.
- Fireboxes use the round boiler shape with the inside showing.
- Boiler bodies join a firebox at its back.
- Boiler parts like the smokestack and valve work on any side.
- The firebox is now the Firebox Body and shows its shell as an item.
- Smokestacks sit raised on a boiler, firebox body or Steam n Rails boiler.
- Boiler whistles stay quiet until pressure reaches 30 percent of burst.
- Boilers burn more fuel and lose pressure the more power is used.
- Boilers keep steam after the fire goes out and cool down slowly.
- Steam takeoff speed and power are always whole even numbers.
- The safety valve hisses in one steady sound, not chuffs.
- A venting boiler burns through its water and can run dry.
- Burns for shows the shorter of the fuel time and the water time.
- Boiler bogeys pull less when the steam pressure is low.
- Boiler goggles show level bars like Create, on any boiler body.
- Boiler goggles tell you to light the fire and add an output.
- The steam release when a train stops comes from the Boiler Bogey.
- The safety valve hiss is quiet below half open and louder when fully open.
- Parts on a Railways smokebox sit flush, round bodies lift them.
- The analog controller arrow points at the axle front and turns with your camera.
- The boiler bogey item icon shows the real bogey with its wheels.
- The firebox item icon shows the shell, core and door.
- The train wheel item icon sits centered in the slot.
- Unloaded trains now move and keep their car gaps the way Create trains do.
- Unloaded trains load back in once their track is in a ticking chunk (Create parity).
- Boiler bodies have new end caps and a reworked shell.
- Boilers count 3 fireboxes and 9 body blocks, extra ones are decorative.
- Boilers use more water when the bogeys draw more of the pool.
- Boiler Bogeys pull harder and draw more steam for each wheel pair after the first.
- Bound panel parts glint and name their block, shift right click unbinds them.
- Rope and Physics Staff lift limits are configs again, the staff one can be 0.
- A slow car stops at a track end like a Create train instead of running off.
- The lever hold bar is wider and takes the part colors.
- Shovel right click takes one fuel, sneaking takes it all in full stacks.
- A Firebox works without a Boiler Body, bodies only make it bigger.
- The Hose Winch has a new model, its fluid input moved to match.
- Hose Winch free reel is analog, a weaker redstone signal makes it stiffer.

### Removed
- Firebox explosion on impact, along with its crash config options.
- The old plain firebox is gone, placed ones vanish from existing worlds.

### Ponder
#### Instrument Panel
- Added a scene for connecting panel parts to blocks.

## Ver 0.1.3BETA

### Bug Fixes
- Nozzle sockets no longer break when water flows over them.
- Panel parts keep their links when a panel is copied with a schematic.
- The diagonal ribs on boiler bodies no longer show mirrored.
- Hose Connectors no longer hold two Hoses.
- The scroll picker opens when you tap its key fast.
- Copycat headstocks show the full texture border at every height.
- Hose connectors on a pipe now fill the tanks at the end of that pipe.
- Stickers on one train car no longer crash the game.
- The game no longer crashes on load with Dye Depot installed.
- Hose knots at nozzles and connectors now match the winch hose.
- Rope connector hoses no longer show a second knot stacked at the end.
- The winch hose flow animation runs toward the winch when pulling fluid in.
- Creative tab section banners no longer vanish when Bits n Bobs is installed.
- Schematics keep the copied block on buffers, knuckles and headstocks.
- Hoses between two trains stretch without pulling either car.

### Added
- Boiler bodies come in five red styles.
- Buffer colors and the knuckle or screw link pick from the scroll menu.
- Boiler bodies come in four metal colors from Create.
- Tubes, iron sheets and a fluid tank craft a boiler body.
- Any dye or a metal ingot recolors a boiler body.
- Nozzle handlebars fold in partway while a Hose holds the nozzle.
- Held blocks with a scroll picker show their key above the name.
- Copycat headstocks, knuckles and buffers connect textures with each other.
- Pick block on a copycat gives the copycat, sneaking gives its block.

### Changed
- Hose nozzles have a new model, and hoses end in a new knot there.
- Bound panel controls show the name of their block on the hotbar.
- Hose knots, strands and the winch reel have new textures.
- Ropes and hoses end in a knot at connectors.
- Nozzle sockets place their lid hinge on the side you aim at.
- A wrench turns nozzle sockets around the face you click.
- Valves craft 8 at a time, with the rod in the middle.
- All panel parts craft 8 at a time.
- The gauge needs a reinforced iron sheet and the button takes any button.
- Copycat headstocks come from zinc ingots at a stonecutter, 4 each.
- The knuckle and screw link take a copycat headstock in place of a panel.
- The creative tab shows the red ribbed boiler body.
- Colors follow one order from white to pink in the tab and pickers.
- Hose nozzle handlebars fold in when the nozzle docks.
- Item icons for the knuckle, buffer and nozzle sit centered.
- The boiler body is now the Industrial color on every kind.
- Boiler bodies list by color then kind in creative search.
- Knuckles and screw links craft 2 at a time.
- Industrial recipes take Create fluid pipes.
- Nozzle sockets craft 2 at a time.
- The casing and bogey picker key is V by default, not C.
- Copycat headstocks, knuckles and buffers take the sound of their block.
- The copycat headstock joins the knuckle in the coupler scroll menu.
- The mod needs Sable 2.0.5 or newer to load.

### Removed
- The red dye recipes for the analog controller, dashboard and conductors hat.

### Ponder
#### Hose Winch
- Changed all hose scenes, rebuilt from scratch.
- Changed the reeling scene to show the hose paid out and hauled in.
- Added a scene for letting the winch spin free.
- Changed the running a hose scene to show the line preview.
#### Hose Connector
- Added a scene for linking Fluids and one for Rope Connectors.
- Added a scene for linking fluids with connectors.
- Added a scene for extending hoses with rope connectors.
- Changed the rope connector scene to show a long run of connectors.
- Added a scene for how far a pump pushes Fluids.
#### Nozzle Socket
- Added a scene for docking nozzles.
- Changed the docking scene to show sockets with and without a tank.
- Added a scene for watering boilers through a socket.
#### Hose Nozzle
- Changed the nozzle scene to show holding and docking it.
- Removed the spraying scene.
#### Hose
- Changed the pumping scene to run through the new winch setup.

## Ver 0.1.2BETA

### Bug Fixes
- Bearing Axles above or below a bogey no longer drive it.
- Bearing Axles on the side of a bogey no longer drive it or turn it gray.
- The Analog Controller lever and speed bar now move outside trains.
- The Analog Controller lock keeps the current level.
- Leaving the Analog Controller lets its power decay instead of dropping to 0.
- The Hose Winch never gives more than 256 SU, at any speed.
- Dedicated servers let you place blocks again, right clicks no longer throw errors.
- The frequency trash button clears every frequency when you close the screen.
- Connecting a winch hose uses up the hose item in survival.
- Mekanism and other mods load again, the broken dye tags are gone.
- The game starts alongside the Destroy fork instead of crashing on load.
- Panels on moving trains show up and animate again.
- Valve gauges linked to an engine no longer crash the game without Propulsion installed.
- Joining a server with cables or hoses in view no longer crashes the client.
- Copycat blocks keep their item when a train crosses a portal.
- Analog controllers, bearing axles and transmissions keep their frequencies in schematics.
- Trains driven from a cab facing against the track reach full speed again.
- The world no longer crashes when a transmission loops back on itself.

### Added
- Transmission can be crafted from an analog transmission, redstone link and iron block.
- Bearing Axle can be crafted from a gearshift, redstone link and iron block.
- Gauge Lever sets Transmission speed and Gauge Switch sets its direction, bind with sneak click.
- Levers can be placed on the Transmission sides.
- Kinetic blocks show their stress impact or capacity in the item tooltip.
- Russian translation for the mod.
- German translation for the mod.
- Conductor hats change color with the scroll picker.
- Conductor's Goggles come in all 16 colors and show Create goggle info.

### Changed
- The Transmission and Bearing Axle menus only open with empty hands.
- Analog Controllers raise their output one level at a time and step back down.
- Analog Controller levels rise and fall slower.
- The Turntable Bearing trigger is a scroll panel on the block now.
- Spanish translation covers far more of the mod.
- Shears cut hoses but no longer cut steel cable.
- Nozzle spray wastes a quarter of the fluid it used to.
- Hose nozzles only grab when both of your hands are empty.
- Wrenches remove cables and hoses on a crouch right click.
- The train relocator moves trains out of portals and across dimensions.

### Removed
- The 16 colored hand brakes, the plain Handbrake stays.

### Ponder
#### Transmission
- Added five scenes for speed, direction and frequencies.
#### Bearing Axle
- Added five scenes on building and assembling a locomotive.
- Changed the assembly scene to show Sable train assembly and parking.
- Added a scene that shows how the axle marks the front.
#### Analog Controller
- Added two scenes on driving it and binding its frequencies.
#### Turntable Bearing
- Added eight scenes for the bearing, from assembly to parking and maneuvers.
#### Train Casing
- Added a scene for picking, placing and assembling bogeys into a train.
#### Bogey
- Added a scene for fitting a shaft through a bogey.
#### Dashboard
- Added a scene for the Dashboard.
#### Instrument Panel
- Added scenes for the part Interface and part looks.
- Added a scene for the Glass case.
- Changed the parts and controls scenes to show each click with its item.
