# LazyList Checklist Demo

Compose Multiplatform app for LazyColumn and LazyRow experiments on macOS.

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