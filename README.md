# LazyList Checklist Demo

Standalone Compose Multiplatform app for manual LazyColumn and LazyRow verification on macOS, with an optional wasm browser build for behavior comparison.

Path:
`/Users/administrator/Documents/LazyListChecklistDemo`

Additional docs:
- `docs/LazyListApiCoverage.md` - test-oriented LazyList API surface guide with a parameter-by-parameter QA checklist and edge-value coverage

Environment target:
- Compose Multiplatform `1.11.0-beta01`
- Kotlin `2.3.20`
- JDK `17` or `21`
- Platform focus: macOS desktop
- Optional comparison target: browser via `wasmJs`

## Run

Run on JDK 17:

```bash
cd /Users/administrator/Documents/LazyListChecklistDemo
JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home ./gradlew :composeApp:run
```

Smoke suite on JDK 17:

```bash
cd /Users/administrator/Documents/LazyListChecklistDemo
JAVA_HOME=/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home ./gradlew :composeApp:jvmTest
```

Same smoke suite on JDK 21:

```bash
cd /Users/administrator/Documents/LazyListChecklistDemo
JAVA_HOME=/Users/administrator/Library/Java/JavaVirtualMachines/corretto-21.0.8/Contents/Home ./gradlew :composeApp:jvmTest
```

Run the same app in a browser with the wasm target:

```bash
cd /Users/administrator/Documents/LazyListChecklistDemo
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

Build the browser bundle without starting the dev server:

```bash
cd /Users/administrator/Documents/LazyListChecklistDemo
./gradlew :composeApp:wasmJsBrowserDevelopmentExecutableDistribution
```

## Sample List

- `1. Basic Rendering`: initial render, order, header/footer, spacing, padding, dataset sizes.
- `2. Manual Scrolling`: main macOS scrolling smoke for long lists.
- `3. Programmatic Scrolling`: `scrollToItem`, `animateScrollToItem`, reopen at row 1000, tiny/tall/spaced rows.
- `3b. Multiple Lists`: two independent LazyColumns stacked in one screen.
- `4. Data Rendering API`: `item {}`, `items(count)`, `items(list)`, attached `LazyListState`.
- `5. Data Updates`: insert/remove/append/replace/update list operations.
- `6. Stable Keys And State`: reorder with stable keys on and off.
- `7. Interactive Rows`: button, checkbox, and text field ownership/focus.
- `8. Rendered Graphics`: minimal rows with Canvas-rendered graphics.
- `9. SVG Icons`: minimal rows with local SVG icon resources.
- `10. Network Pictures`: minimal rows with network-loaded WEBP, JPEG, and PNG pictures.
- `11. Animated Content`: minimal rows with pure Compose animation and video-like previews.
- `12. Sticky Headers`: pinned section headers.
- `13. LazyRow`: horizontal gestures and programmatic horizontal scrolling.
- `14. Random Pixel Pictures`: 5000 rows with unique deterministic random-pixel pictures.
- `15. Project Files`: 300 real filesystem paths styled like a dark project chooser with mixed icons.
- `16. Screen Reader Rows`: minimal accessible rows with merged semantics, focus, and click actions.
- `17. Reverse Layout Checks`: reverse `LazyColumn` and `LazyRow` scenarios for partial scroll, offsets, and RTL checks.
- `18. Focus Edge Traversal`: focus the first or last visible row and walk past the viewport edge with keyboard navigation.
- `19. Animated Placement`: stable-key rows using `animateItem()` with deterministic reorder actions.
- `20. Recreated State`: recreate `LazyListState` while mixing text-field rows and an optional dynamic modifier.
- `21. Full Viewport Graphics`: Canvas-rendered rows that fill the whole list viewport with `fillParentMaxHeight()`.
- `22. Row Dialogs And Popups`: lazy-list rows that open either an `AlertDialog` or a row-anchored `Popup`.
- `23. Keyboard Page Scroll`: minimal focusable `LazyColumn` relying only on built-in `PageUp`/`PageDown` keyboard scrolling.
- `24. Endless Auto Scroll`: minimal `LazyColumn` that scrolls forever and jumps back to the top at the end.
- `25. Project Focus Traversal`: project-like rows with a main project action plus trailing actions for Tab traversal checks.
- `26. Plain LazyColumn Focus Repro`: tiny repro with plain `LazyColumn` rows, a main project target, a dynamic star, and a stable menu target.
- `27. Renderer Gradient Stress`: desktop renderer switch controls plus a 5,000,000-item gradient `LazyColumn` for deep-scroll stress checks.
- `28. Left To Right Row`: explicit LTR `LazyRow` companion to the RTL and reverse-layout horizontal checks.
- `29. Left To Right Text`: explicit LTR text rows with paths, emails, versions, and punctuation in a plain `LazyColumn`.
- `30. Right To Left Text`: explicit RTL text rows with Arabic-like content, numbers, paths, emails, and punctuation in a plain `LazyColumn`.
- `31. Right To Left Column`: explicit RTL `LazyColumn` with structured rows for generic right-to-left layout checks.
- `32. Simple Reverse Layouts`: minimal reverse `LazyColumn` and `LazyRow` scenarios without the heavier reverse-layout QA instrumentation.
- `33. LazyColumn Happy Paths`: full-signature `LazyColumn` happy paths with explicit defaults, padding, reverse layout, and mixed content.
- `34. LazyColumn Layout Edges`: full-signature `LazyColumn` layout edge cases for padding, spacing, alignment, tiny viewport, and reverse layout.
- `35. LazyColumn Interaction Edges`: full-signature `LazyColumn` interaction edges for explicit state, disabled scroll, null overscroll, and custom fling.
- `36. State Reinit Scroll Regression`: desktop issue `#3551` repro shape with state replacement after a non-scrollable list, plus a desktop scrollbar.
- `37. Interactive Content Regression`: reduced desktop list-content regressions with alternating `BasicTextField` rows and a dynamic modifier on row `0`.
- `38. Reverse Partial Scroll Bug`: tiny reverse-layout half-step repro for the ignored desktop partial-scroll tests in vertical, horizontal, and RTL row modes.
- `39. Focus Traversal Viewport Bug`: small-viewport keyboard-focus repro for beyond-bounds traversal at the lazy-list viewport edge.
- `40. Animated Placement Bug`: tighter `animateItem()` repro with reorder actions, `reverseLayout`, and variable heights in a small viewport.
- `41. LazyColumn Complex Parameters`: one parameter-dense `LazyColumn` that explicitly passes modifier, state, contentPadding, reverseLayout, verticalArrangement, horizontalAlignment, flingBehavior, userScrollEnabled, and mixed content.
- `42. LazyListLayoutInfo Sidebar`: docs-style sidebar plus a live `LazyListLayoutInfo` viewer with a tiny dataset and an `Int.MAX_VALUE` virtual `LazyColumn`.
- `43. Variable Height Stress`: 50,000 rows with deterministic random heights, including multiple `0.dp` rows and very tall rows, plus programmatic jump buttons.
- `44. LazyList Int Overflow Crash`: minimum repro screen for the crash shape `item {}` plus `items(count = Int.MAX_VALUE)`.
- `45. Negative Initial Index`: trigger-based repro for `rememberLazyListState(initialFirstVisibleItemIndex = -1)`.
- `46. Zero Viewport Padding Semantics`: zero-height viewport plus large content padding to expose misleading `visibleItemsInfo` and semantics viewport math.
- `47. Scroll Indicator Overflow`: plain `Int.MAX_VALUE` virtual list showing `scrollIndicatorState` overflow under huge content.
- `48. Infinite Content Padding`: trigger-based repro for `contentPadding = PaddingValues(vertical = Dp.Infinity)`.
- `49. Infinite Spacing`: trigger-based repro for `verticalArrangement = Arrangement.spacedBy(Dp.Infinity)`.
- `50. Unspecified Spacing`: trigger-based repro for `verticalArrangement = Arrangement.spacedBy(Dp.Unspecified)`.
- `51. Fling Behavior`: dedicated `LazyColumn` flingBehavior screen with deterministic `performFling(...)` triggers for default and custom behaviors.
- `52. Overscroll Effect`: dedicated `LazyColumn` overscrollEffect screen with platform default, explicit `null`, and a visible custom offset effect.

For browser comparison:
- Open the wasm build and use `23. Keyboard Page Scroll` there too.
- This lets you compare how the same focused-row `PageUp` / `PageDown` sample behaves in browser input handling vs Desktop JVM input handling.

## Checklist Mapping

Use these samples for each checklist area:

- Initial render: `1. Basic Rendering`
- Manual scrolling / inertial scrolling / wheel / gaps / jumps / duplicates: `2. Manual Scrolling`
- Programmatic scroll actions and open-at-1000: `3. Programmatic Scrolling`
- More than one list on screen: `3b. Multiple Lists`
- `item {}` / `items(count)` / `items(list)` / list-state attachment: `4. Data Rendering API`
- Data mutation behavior and stale-row checks: `5. Data Updates`
- Stable keys and local row state after reorder: `6. Stable Keys And State`
- Buttons, checkboxes, text fields, row-local input isolation: `7. Interactive Rows`
- Directly rendered Compose graphics in rows: `8. Rendered Graphics`
- Local SVG resource rendering in rows: `9. SVG Icons`
- Network image decoding for WEBP, JPEG, and PNG rows: `10. Network Pictures`
- Pure Compose animated and video-like row content: `11. Animated Content`
- Sticky section behavior: `12. Sticky Headers`
- Horizontal manual/programmatic checks: `13. LazyRow`
- Very long list with unique image-like content in every row: `14. Random Pixel Pictures`
- Real filesystem paths with project-picker style rows and mixed icon rendering: `15. Project Files`
- Minimal merged row semantics for screen-reader and keyboard traversal: `16. Screen Reader Rows`
- Reverse-layout partial scroll and RTL edge cases: `17. Reverse Layout Checks`
- Keyboard focus traversal at the viewport edge: `18. Focus Edge Traversal`
- Stable-key reorder animations with `animateItem()`: `19. Animated Placement`
- Recreated `LazyListState`, text fields, and row-local dynamic modifiers: `20. Recreated State`
- Viewport-sized graphics items using `fillParentMaxHeight()`: `21. Full Viewport Graphics`
- Item-triggered dialogs and anchored popups: `22. Row Dialogs And Popups`
- Built-in keyboard `PageUp`/`PageDown` scrolling without custom key handling: `23. Keyboard Page Scroll`
- Continuous automatic scrolling without input: `24. Endless Auto Scroll`
- Tab traversal across the viewport edge in project-like rows with trailing actions: `25. Project Focus Traversal`
- The same Tab traversal idea stripped down to a plain `LazyColumn` row with no custom list wrappers: `26. Plain LazyColumn Focus Repro`
- Desktop renderer comparison with a huge gradient list: `27. Renderer Gradient Stress`
- Explicit left-to-right horizontal layout direction checks: `28. Left To Right Row`
- Explicit left-to-right text-flow checks: `29. Left To Right Text`
- Explicit right-to-left text-flow checks: `30. Right To Left Text`
- Explicit right-to-left vertical layout checks beyond text flow: `31. Right To Left Column`
- Minimal reverse-layout comparison before the heavier QA screen: `32. Simple Reverse Layouts`
- Full-signature `LazyColumn` happy-path coverage with explicit parameter values: `33. LazyColumn Happy Paths`
- Full-signature `LazyColumn` layout edge coverage: `34. LazyColumn Layout Edges`
- Full-signature `LazyColumn` interaction and control edge coverage: `35. LazyColumn Interaction Edges`
- Desktop state replacement after a previously non-scrollable list: `36. State Reinit Scroll Regression`
- Desktop scroll/input regressions with `BasicTextField` rows or one dynamic modifier: `37. Interactive Content Regression`
- Reverse-layout partial-scroll bug repros with half-step controls: `38. Reverse Partial Scroll Bug`
- Viewport-edge focus traversal bug repros: `39. Focus Traversal Viewport Bug`
- Animated placement bug repros in a small viewport: `40. Animated Placement Bug`
- One combined explicit-parameter `LazyColumn` screen: `41. LazyColumn Complex Parameters`
- Docs-style `LazyListLayoutInfo` reference shell with a tiny and a maximum-size virtual lazy list: `42. LazyListLayoutInfo Sidebar`
- 50,000-item variable-height stress with zero-height and huge-height markers: `43. Variable Height Stress`
- Minimum crash repro for lazy-list item-count overflow: `44. LazyList Int Overflow Crash`
- Potential invalid-initial-state crash repro using `rememberLazyListState(initialFirstVisibleItemIndex = -1)`: `45. Negative Initial Index`
- Zero-height viewport plus large content padding to expose misleading visibility and semantics math: `46. Zero Viewport Padding Semantics`
- Plain `Int.MAX_VALUE` virtual list showing `scrollIndicatorState` overflow: `47. Scroll Indicator Overflow`
- Trigger-based repro for `contentPadding = PaddingValues(vertical = Dp.Infinity)`: `48. Infinite Content Padding`
- Trigger-based repro for `verticalArrangement = Arrangement.spacedBy(Dp.Infinity)`: `49. Infinite Spacing`
- Trigger-based repro for `verticalArrangement = Arrangement.spacedBy(Dp.Unspecified)`: `50. Unspecified Spacing`
- Dedicated `flingBehavior` parameter comparison with direct `performFling(...)` triggers: `51. Fling Behavior`
- Dedicated `overscrollEffect` parameter comparison with a visible custom effect: `52. Overscroll Effect`
- Reverse-layout half-step regression repros: `38. Reverse Partial Scroll Bug`
- Beyond-bounds keyboard focus repro in a small viewport: `39. Focus Traversal Viewport Bug`
- Small-viewport `animateItem()` placement repros: `40. Animated Placement Bug`
- Desktop state replacement after a previously non-scrollable list: `36. State Reinit Scroll Regression`
- Desktop scroll/input regressions with `BasicTextField` rows or one dynamic modifier: `37. Interactive Content Regression`

macOS-specific passes:

- Trackpad / mouse wheel / Magic Mouse: `2. Manual Scrolling`, `13. LazyRow`
- Resize while idle or scrolling: `2. Manual Scrolling`, `10. Network Pictures`, `11. Animated Content`, `13. LazyRow`, `14. Random Pixel Pictures`, `15. Project Files`
- Fullscreen mode: `2. Manual Scrolling`
- Retina / non-Retina and moving across displays: `2. Manual Scrolling`, `10. Network Pictures`

Suggested pass split:

- macOS 26 arm64 full pass: run every sample.
- macOS 12 x64 smoke: `1`, `2`, `3`, `5`, `11`, `12`, `13`, `14`, `15`, `16`, `17`, `18`, `19`, `20`, `21`, `22`.
- Add `23` when checking keyboard-only page scrolling on desktop.
- Add `24` when checking long-running continuous scrolling or timer-driven list motion.
- Add `25` when checking whether focus moves from one row to the next row's main area or skips to trailing actions after a viewport scroll.

## Design Notes

- Samples are intentionally small and isolated.
- Each screen focuses on one behavior family to reduce demo-induced false positives.
- All samples except `10. Network Pictures` stay local and deterministic.
- `10. Network Pictures` intentionally uses real network image URLs to cover WEBP, JPEG, and PNG decoding in a plain list.
- `11. Animated Content` uses only Compose animation primitives, not native video playback.
- `14. Random Pixel Pictures` uses deterministic pseudo-random drawing and encodes the row id in the top strip so all 5000 pictures are different.
- `15. Project Files` scans real paths from disk on desktop and mixes gradient badges with local SVG icons.
- `16. Screen Reader Rows` is intentionally minimal and mirrors a merged-semantics/focusable/clickable row pattern.
- `17. Reverse Layout Checks` exists specifically for partial scroll and offset bugs in `reverseLayout`.
- `18. Focus Edge Traversal` keeps the row pattern simple so focus bugs at the viewport edge are easier to attribute.
- `19. Animated Placement` uses stable keys and deterministic reorder buttons instead of random mutations.
- `20. Recreated State` mirrors reduced desktop regressions around replacing `LazyListState` and mixing in dynamic row content.
- `21. Full Viewport Graphics` exists specifically to test viewport-sized Canvas items inside a plain LazyColumn.
- `22. Row Dialogs And Popups` keeps the list itself simple and moves the complexity into the overlay type selected by row click.
- `23. Keyboard Page Scroll` is intentionally limited to the built-in `PageUp`/`PageDown` behavior; it does not install custom arrow-key handling.
- `24. Endless Auto Scroll` keeps the behavior intentionally small: one loop, one `LazyColumn`, and a jump back to row `0` at the bottom.
- `25. Project Focus Traversal` exists specifically to reproduce Tab-order issues in project-like rows where focus may skip the main item and land only on trailing actions.
- `26. Plain LazyColumn Focus Repro` removes the custom row wrappers so you can compare plain lazy-list focus traversal against the project-like sample above.
- `27. Renderer Gradient Stress` relaunches the desktop app with `SKIKO_RENDER_API` when you press `Default`, `Metal`, or `Software`; the `Software` button uses `SOFTWARE_COMPAT` because it is the safer software path for Desktop testing.
- `28. Left To Right Row` forces `LayoutDirection.Ltr` explicitly so you can compare it directly against the RTL/reverse-layout horizontal scenarios.
- `29. Left To Right Text` forces `LayoutDirection.Ltr` for text-heavy rows so you can check file paths, punctuation, and mixed alphanumeric strings in a simple list.
- `30. Right To Left Text` forces `LayoutDirection.Rtl` for text-heavy rows so you can compare mixed RTL text, numbers, file paths, emails, and punctuation against the LTR text screen.
- `31. Right To Left Column` forces `LayoutDirection.Rtl` for a structured row layout so you can check generic RTL placement in a vertical list, not only text flow.
- `32. Simple Reverse Layouts` keeps only plain reverse `LazyColumn`/`LazyRow` content and jump controls, so it is the smallest reverse-layout repro in the app.
- `33. LazyColumn Happy Paths` makes every parameter in the `LazyColumn(...)` signature explicit, even when it matches the default, so supported combinations can be compared without hidden behavior.
- `34. LazyColumn Layout Edges` isolates `contentPadding`, `reverseLayout`, `verticalArrangement`, `horizontalAlignment`, and viewport size so purely visual parameter issues are easier to spot.
- `35. LazyColumn Interaction Edges` isolates `state`, `userScrollEnabled`, `flingBehavior`, and `overscrollEffect`; it also includes explicit state replacement to exercise the `state` parameter directly.
- `36. State Reinit Scroll Regression` follows the original `10 items -> 100 items -> replace state` desktop regression path from issue `#3551` and overlays a desktop scrollbar so wheel behavior can be compared directly against scrollbar dragging.
- `37. Interactive Content Regression` mirrors the reduced Skiko lazy-list regressions for alternating `BasicTextField` rows and a single dynamic `pointerInput` modifier on row `0`.
- `38. Reverse Partial Scroll Bug` mirrors the ignored desktop reverse-layout half-scroll tests with a two-item viewport and explicit half-step controls so partial-offset bugs are easier to spot.
- `39. Focus Traversal Viewport Bug` strips the focus case down to a small viewport and plain focusable rows so beyond-bounds traversal bugs are easier to attribute.
- `40. Animated Placement Bug` keeps only deterministic reorder actions, `animateItem()`, optional `reverseLayout`, and variable heights so placement glitches are easier to reproduce than in the broader animation QA screen.
- `41. LazyColumn Complex Parameters` is the “everything in one call” screen for the standard `LazyColumn` signature without `overscrollEffect`: the list uses explicit state replacement, asymmetric padding, reverse-layout toggling, explicit arrangement/alignment, selectable fling behavior, optional disabled user scrolling, and mixed `item {}` / `items(count)` / `items(list)` content.
- `42. LazyListLayoutInfo Sidebar` is a docs-style shell inspired by the `LazyListLayoutInfo` reference page: the sidebar is a `LazyColumn`, the content pane shows live `layoutInfo` properties, and the demo list can switch between a tiny dataset and `items(count = Int.MAX_VALUE)`.
- `43. Variable Height Stress` keeps the list logic simple but makes row size hostile: multiples of `211` collapse to `0.dp`, multiples of `997` become huge, multiples of `4,999` become very huge, and the rest use deterministic random-like heights across a broad normal range.
- `44. LazyList Int Overflow Crash` is intentionally unsafe after you press its trigger button; it exists only to reproduce the Compose crash path where one `item {}` plus `items(Int.MAX_VALUE)` overflows the total lazy item count.
- `45. Negative Initial Index` is intentionally unsafe after you press its trigger button; it exists to check whether Compose rejects `rememberLazyListState(initialFirstVisibleItemIndex = -1)` cleanly or crashes deeper in lazy-list internals.
- `46. Zero Viewport Padding Semantics` keeps the list itself tiny and plain, then varies only viewport height and content padding so you can observe `visibleItemsInfo` and the semantics viewport-length formula under zero-size conditions.
- `47. Scroll Indicator Overflow` keeps the list shape valid by using only `items(count = Int.MAX_VALUE)` and no extra header item, so the screen isolates `scrollIndicatorState.contentSize` / `scrollOffset` overflow instead of the known total-count crash.
- `48. Infinite Content Padding` is intentionally unsafe after you press its trigger button; it exists to check whether `PaddingValues(vertical = Dp.Infinity)` is rejected cleanly or overflows later in lazy-list padding math.
- `49. Infinite Spacing` is intentionally unsafe after you press its trigger button; it exists to check whether `Arrangement.spacedBy(Dp.Infinity)` is rejected cleanly or overflows later in lazy-list spacing math.
- `50. Unspecified Spacing` is intentionally unsafe after you press its trigger button; it exists to check whether `Arrangement.spacedBy(Dp.Unspecified)` is rejected or silently normalized to zero, unlike `PaddingValues`, which rejects unspecified values.
- `51. Fling Behavior` isolates the `flingBehavior` parameter and runs the selected behavior directly through `LazyListState.scroll { performFling(...) }`, so the comparison stays deterministic on Desktop.
- `52. Overscroll Effect` isolates the `overscrollEffect` parameter; on Desktop the platform/default effect is usually `null`, so the screen also includes a visible custom offset effect to prove the parameter wiring.
- The wasm build uses placeholder implementations for desktop-only samples like network image decoding and real filesystem scanning, so demo `23` is the clean comparison point.
