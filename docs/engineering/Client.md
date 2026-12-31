# ZeroMods Core 0.1.6 | Client integration

[Documentation index](index.md) · [Loader dependencies](Operations.md)

## Screen coordinates

`CanvasFit.fit` uses the smaller available width or height ratio after margins and never enlarges the panel. The full input transform divides by scale. `inside` rounds the near edge up and the far edge down so integer drop areas stay inside a rendered panel (`CanvasFit.java:4-24`). `FittedScreen.java:23-44,56-95,123-135` reserves bottom space before fitting. The scissor uses the opposite rounding to preserve all visible pixels. Browser input uses screen coordinates first. Fallback clicks, movement and drag deltas use canvas coordinates. The 1.21.1 wheel signature supplies both axes while the overlay receives vertical motion only.

The host uses `beginFit` to reset overflow and push the pose. `endFit` restores the pose before overlay drawing. The base render receives fitted mouse positions and reconstructs screen coordinates for the overlay. `TextOverflow.java:18-59` shortens clipped labels and paragraphs, keeps the full text for hover, and caps tooltip width at 320. `UiTheme.java:3-7` supplies nine ARGB roles. `ModelPreview.java:7-14` balances the item pose in a finally block.

## Browser and exception controls

A mod registers `StackDropScreen` classes during client setup before browser discovery. An announced browser reserves a 24-unit bottom inset. The default overlay is inert (`RecipeBrowsers.java:10-49`). The screen supplies exclusion, enabled status and item-specific `StackDropTarget` records with rectangle, color and callback (`StackDropScreen.java:11-21`, `StackDropTarget.java:7-12`).

JEI registers typed ghost handlers for the class snapshot and passes copied stacks. EMI uses a generic bounds and drag handler. Its highlight loop stops after the first ingredient variant with any targets, while a drop proceeds to the first variant with an actual hit (`F21/CoreJeiPlugin.java:24-61`, `F21/CoreEmiPlugin.java:18-64`). This can make a variant's valid drop region differ from the highlight. Browser selection differs on Forge 1.21.1 as described in [Validation](Validation.md).

The host retains two page indices and supplies `ExceptionListStyle`. Allow and deny colors and sides derive from style rather than membership alone. Three entries are drawn per page. Scroll uses the hovered column and calls the change callback even at a page boundary (`ExceptionListPanel.java:19-35,49-91,94-135`). `StandardTargets.java:14-46` handles standard labels and icons, returning null for host-specific kinds.

## Tutorials

A lesson requires a namespaced ID, positive revision and nonempty list of unique scenes with finite positive durations. Dynamic scenes supply all caption variants to size the layout, since the default provides only time zero (`TutorialLesson.java:4-15`, `TutorialScene.java:5-12`). A five-chapter page and clipped 480 × 180 scene share the same updated clock. Caption space is measured first. Very long text can exceed the available viewport because scene height bottoms out at 16 (`TutorialScreen.java:52-83,99-153`).

The first timestamp establishes an origin. Nonpositive deltas are ignored and each frame is capped at 250 ms. The final scene pauses at completion. Toggling play then replays that scene. Previous replays the current scene after its first second, otherwise selecting the preceding scene. Direct `advance` bypasses pause and the frame cap (`TutorialPlaybackController.java:22-60,87-111`). Focused timeline arrows adjust five seconds and Home or End selects an endpoint. Other shortcuts include Space for pause and R for replay (`TutorialSeekBar.java:38-60`, `TutorialScreen.java:160-172`). `TutorialProgress.java:3-16` stores the highest completed revision, with explicit host storage.

The optional 0.1.6 `GuideLink` accepts an HTTPS destination with a host. Button activation pauses playback for Minecraft confirmation. Cancellation restores prior pause state. Acceptance invokes the platform opener and leaves the lesson paused. The normal completion path returns to the same guide (`GuideLink.java:14-42`). Host-supplied URI values appear in a tooltip, so they should contain no private information.

## Field effects and shader data

`EnergySurface.java:27-69` selects hex, plasma, pixels or ring detail. Shared clock and coordinates keep neighboring sections aligned. `ImpactWaves.java:29-63` combines damped wave bands and culls out-of-area segments. `PlanarProjection.java:5-23,73-112,115-161` maps six spherical styles to rectangular coverage, using a common frame for adjacent sections. Intermediate plasma uses quarter-unit patches. Other intermediate fills use half-unit patches. `PlasmaSurface.java:18-35,76-104` interpolates triangle crossings.

The additive `SURFACE` path needs shader registration from a host. The render type uses a shader supplied through `surfaceShader`. A texture-only integration does not install this program automatically. The separate translucent texture path requests an eyes shader and writes color without depth (`EnergyRenderTypes.java:12-43`). `ShaderPackCompat.java:13-40,55-90` tries two optional namespaces, returns the supplied fallback during shadow passes or if the pipeline cannot override, and disables the bridge after reflective failures during use.

The shared `assets/zeromodscore/shaders/core/energy_surface` resources describe additive one-one blending without samplers. Matrix uniforms default to identity and GameTime defaults to zero (`.json:2-73`). The vertex stage transforms Position, passes Color as tint and Normal as accent, and forwards UV0 as coordinates. UV1 holds mode and impact. UV2 holds flags and progress. Impact and progress divide by 32767 (`.vsh:18-28`). The fragment stage uses low two bits for style, 4 for sphere, 8 for elevation mode and 16 to freeze time. Progress below 0.001 discards the fragment. Progress at or above 0.999 restores a full mask and clears edge glow. Style detail, edge glow, the mask and tint contribute to alpha. Coverage clamps alpha to the range from 0 to 0.95 and scales the output color (`.fsh:24-35,60-91`). Shader and CPU formulas differ. Pixel parity has not been measured.

## Worked coordinate and playback cases

At scale 0.75, canvas edges 1 and 11 land at 0.75 and 8.25. A scissor expands to edges 0 and 9. A browser drop target contracts to edges 1 and 8. A screen pointer at 6 maps back to canvas position 8. The host must not apply a second transform to an already fitted coordinate.

A five-chapter page uses zero-based integer division. In `PlaybackTest.java:7-23` a one-second scene at index 4 has reached 0.90 seconds. After the new clock origin, a five-second gap contributes only 0.25 seconds. The next frame therefore draws index 5 on page 1 at 0.15 seconds. The chapter buttons, scene and caption must all correspond to this new index. A seek to 1.5 seconds in the two-second final scene pauses at 75 percent.

A help confirmation captures the current pause state before setting pause. Returning from cancellation preserves that state. The accepted path leaves playback paused. Neither callback writes profile progress. Invalid progress restores fail before the live map is replaced.
