# LazyList API Coverage Guide

Version target:
- Compose Multiplatform `1.11.0-beta01`
- Kotlin `2.3.20`

Primary public API surface covered here:
- `LazyColumn`
- `LazyRow`
- `LazyListScope`
- `LazyItemScope`
- `rememberLazyListState`
- `LazyListState`
- `LazyListLayoutInfo`
- `LazyListItemInfo`
- Experimental lazy-list prefetch and cache-window entry points

This document is intentionally test-oriented. It is not trying to restate every sentence from the API docs. It focuses on what each public parameter changes, what can break, and what you should explicitly cover in tests.

## Scope

`LazyList` itself is an internal implementation detail. The public entry points are `LazyColumn` and `LazyRow`, plus the surrounding state/DSL APIs.

`Modifier` is also not specific to LazyList, so this document does not try to enumerate all modifier combinations. For test coverage, treat `modifier` as "viewport and placement control" and cover only the modifier combinations that materially affect lazy-list behavior.

## Public Entry Points

### `LazyColumn`

Signature in `1.11.0-beta01`:

```kotlin
@Composable
fun LazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    overscrollEffect: OverscrollEffect? = rememberOverscrollEffect(),
    content: LazyListScope.() -> Unit,
)
```

### `LazyRow`

Signature in `1.11.0-beta01`:

```kotlin
@Composable
fun LazyRow(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    horizontalArrangement: Arrangement.Horizontal =
        if (!reverseLayout) Arrangement.Start else Arrangement.End,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    overscrollEffect: OverscrollEffect? = rememberOverscrollEffect(),
    content: LazyListScope.() -> Unit,
)
```

## Parameter Coverage Checklist

### 1. Core composable parameters

| Parameter | Applies to | What it changes | What to cover in tests |
|---|---|---|---|
| `modifier` | `LazyColumn`, `LazyRow` | Viewport size, viewport position, clipping, semantics, nesting constraints | Small window, large window, list partly out of viewport, list below fold, multiple lists on one screen, resizing while scrolling, nested inside other layouts, test tags, explicit width/height constraints |
| `state` | `LazyColumn`, `LazyRow` | Hoisted scroll state and observation | Reuse of same state across recompositions, independent state for two lists, reading visible position, attaching programmatic controls |
| `contentPadding` | `LazyColumn`, `LazyRow` | Adds padding inside the lazy content before first and after last item | Zero padding, top/start only, end/bottom only, symmetric padding, index-based scroll behavior with header/footer present, last item still reachable |
| `reverseLayout` | `LazyColumn`, `LazyRow` | Reverses layout and scroll direction semantics | Initial item position, manual scrolling direction, programmatic scroll-to-start/end, arrangement behavior under reversed layout |
| `verticalArrangement` / `horizontalArrangement` | Column / Row main axis | Inter-item spacing and arrangement when content is smaller than viewport | Zero spacing, large spacing, small items with many visible at once, sparse items, reverse-layout interaction |
| `horizontalAlignment` / `verticalAlignment` | Cross axis | Cross-axis item placement | Start/center/end alignment, mixed-width or mixed-height items, clipping or overlap under resize |
| `flingBehavior` | Both | Gesture deceleration and fling feel | Default fling at minimum, custom fling if you use one, inertial scrolling smoke on macOS |
| `userScrollEnabled` | Both | Enables/disables user-driven scrolling | Disabled list still responds to programmatic scroll, accessibility/manual scroll blocked when false |
| `overscrollEffect` | Both | Overscroll rendering and overscroll-node hookup | Default overscroll at minimum, `null` or custom effect if your app overrides it |
| `content` | Both | Declares list items through the lazy DSL | All DSL functions listed below |

### Value-based QA checklist for `LazyColumn` / `LazyRow`

Use this section when you want a stricter QA pass than the broad coverage table above.

Interpret value classes like this:
- Compile-time impossible: wrong type, or `null` for non-null parameters in normal Kotlin call sites.
- Expected invalid input: should fail fast with a clear argument/precondition error.
- Valid but suspicious: technically accepted by the API, but worth checking for overflow, misleading state, or silent normalization.
- Real bug-watch: already known misleading or crash-prone behavior.

#### `modifier`

Happy path:
- Default `Modifier`
- Fixed viewport size
- `fillMaxSize()` / `fillMaxWidth()`
- Normal resize of the surrounding window

Edge values:
- Viewport height `0.dp`
- Viewport smaller than one row
- Very large viewport
- List nested below headers/other content
- Two independent lazy lists on one screen

Expected invalid input:
- Wrong type is compile-time impossible.

Bug-watch:
- Zero viewport can still leave `visibleItemsInfo` non-empty in current Compose.
- Resize while scrolling is worth checking on Desktop/macOS because viewport math changes mid-gesture.

Repo demos:
- `1. Basic Rendering`
- `2. Manual Scrolling`
- `3b. Multiple Lists`
- `34. LazyColumn Layout Edges`
- `42. LazyListLayoutInfo Sidebar`
- `46. Zero Viewport Padding Semantics`

#### `state`

Happy path:
- Default `rememberLazyListState()`
- Reused hoisted state across recomposition
- Independent states for two lists
- Non-zero `initialFirstVisibleItemIndex`
- Non-zero `initialFirstVisibleItemScrollOffset`

Edge values:
- Empty list with non-zero initial index
- Very deep initial index
- Very large positive `scrollOffset`
- State replacement while the list is visible
- Programmatic scroll after `userScrollEnabled = false`

Expected invalid input:
- `scrollToItem(index < 0)` / `requestScrollToItem(index < 0)` / `animateScrollToItem(index < 0)` should fail fast
- Negative initial index should also be treated as invalid, even though the constructor path is currently not guarded early enough

Bug-watch:
- `rememberLazyListState(initialFirstVisibleItemIndex = -1)` is a crash candidate in current sources
- Empty-list state can preserve a non-zero initial index until the first non-empty layout, which is misleading but intentional
- `scrollIndicatorState.scrollOffset` and `contentSize` can overflow for huge counts and large item sizes

Repo demos:
- `3. Programmatic Scrolling`
- `20. Recreated State`
- `35. LazyColumn Interaction Edges`
- `36. State Reinit Scroll Regression`
- `42. LazyListLayoutInfo Sidebar`
- `45. Negative Initial Index`
- `47. Scroll Indicator Overflow`

#### `contentPadding`

Happy path:
- `PaddingValues(0.dp)`
- Symmetric padding
- Top/start only
- Bottom/end only
- Padding smaller than the viewport

Edge values:
- Padding larger than the viewport
- Very large but finite padding
- Zero-height viewport plus positive padding
- Custom `PaddingValues` implementation instead of the standard factory
- `Dp.Infinity` in a standard `PaddingValues(...)` factory call

Expected invalid input:
- Negative padding values should fail fast
- `Dp.Unspecified` in the standard `PaddingValues(...)` factory should fail fast

Bug-watch:
- `visibleItemsInfo` can still report one anchor item when the viewport is effectively zero
- Semantics viewport length can go negative when viewport size is zero and content padding is positive
- `PaddingValues(vertical = Dp.Infinity)` is a strong overflow candidate because lazy-list padding math uses plain `Int` addition after `roundToPx()`

Repo demos:
- `1. Basic Rendering`
- `33. LazyColumn Happy Paths`
- `34. LazyColumn Layout Edges`
- `41. LazyColumn Complex Parameters`
- `46. Zero Viewport Padding Semantics`
- `48. Infinite Content Padding`

#### `reverseLayout`

Happy path:
- `false`
- `true`
- `true` with programmatic scroll to start/end

Edge values:
- Reverse layout with large spacing
- Reverse layout with content padding
- Reverse layout with very small viewport
- Reverse layout with RTL horizontal comparison on `LazyRow`

Expected invalid input:
- Wrong type is compile-time impossible.

Bug-watch:
- Reverse partial scrolling is still a Desktop/macOS bug area
- `Arrangement.Top` / `Arrangement.Bottom` semantics remain unchanged when `reverseLayout` flips item order, so QA should check visual expectations carefully

Repo demos:
- `17. Reverse Layout Checks`
- `32. Simple Reverse Layouts`
- `34. LazyColumn Layout Edges`
- `38. Reverse Partial Scroll Bug`
- `41. LazyColumn Complex Parameters`

#### `verticalArrangement` / `horizontalArrangement`

Happy path:
- Default arrangement
- `spacedBy(0.dp)`
- Small normal spacing
- Large visible spacing
- `Top` / `Center` / `Bottom` when content underfills the viewport

Edge values:
- Negative spacing
- Very large finite spacing
- `Dp.Infinity`
- `Dp.Unspecified`
- Arrangement with reverse layout

Expected invalid input:
- Wrong type is compile-time impossible.
- Negative spacing is not invalid here; Compose explicitly allows it and documents overlap.

Bug-watch:
- `Arrangement.spacedBy(Dp.Infinity)` is a strong overflow candidate
- `Arrangement.spacedBy(Dp.Unspecified)` is silently normalized through the pixel conversion path instead of being rejected, which is an API-consistency problem
- Large negative spacing can collapse item math to zero-sized-with-spacing behavior and deserves a visual correctness pass

Repo demos:
- `1. Basic Rendering`
- `3. Programmatic Scrolling`
- `33. LazyColumn Happy Paths`
- `34. LazyColumn Layout Edges`
- `41. LazyColumn Complex Parameters`
- `49. Infinite Spacing`
- `50. Unspecified Spacing`

#### `horizontalAlignment` / `verticalAlignment`

Happy path:
- Start
- Center
- End
- Mixed-width or mixed-height items

Edge values:
- Items much smaller than the cross-axis viewport
- Items changing size across the list
- Alignment combined with reverse layout

Expected invalid input:
- Wrong type is compile-time impossible.

Bug-watch:
- This parameter is not a strong crash surface by itself. Treat it as a visual correctness pass, not a robustness pass.

Repo demos:
- `34. LazyColumn Layout Edges`
- `41. LazyColumn Complex Parameters`
- `28. Left To Right Row`
- `31. Right To Left Column`

#### `flingBehavior`

Happy path:
- Default `ScrollableDefaults.flingBehavior()`
- One custom fling behavior, if the app uses one

Edge values:
- Custom no-op fling
- Custom snapping fling
- Very short and very long inertial travel

Expected invalid input:
- `null` is not allowed by the `LazyColumn` parameter type.

Bug-watch:
- A broken custom `FlingBehavior` is app code, not a Compose bug
- On Desktop/macOS, wheel/trackpad behavior is not controlled entirely by your fling behavior, so QA should not assume Android-style equivalence here

Repo demos:
- `2. Manual Scrolling`
- `35. LazyColumn Interaction Edges`
- `41. LazyColumn Complex Parameters`
- `51. Fling Behavior`

#### `userScrollEnabled`

Happy path:
- `true`
- `false` with programmatic scroll still working

Edge values:
- Toggle disabled/enabled while the list is visible
- Disabled list with programmatic jumps

Expected invalid input:
- Wrong type is compile-time impossible.

Bug-watch:
- Built-in keyboard page scrolling is also disabled when `userScrollEnabled = false` because the shared key handler is gated by `enabled`

Repo demos:
- `23. Keyboard Page Scroll`
- `35. LazyColumn Interaction Edges`
- `41. LazyColumn Complex Parameters`

#### `overscrollEffect`

Happy path:
- Default `rememberOverscrollEffect()`
- Explicit `null`
- One custom effect, if the app uses one

Edge values:
- Desktop/macOS default where the platform overscroll effect is already `null`

Expected invalid input:
- Wrong type is compile-time impossible.

Bug-watch:
- On Desktop/macOS, `rememberPlatformOverscrollEffect()` currently returns `null`, so lack of overscroll is expected platform behavior, not a repro by itself
- A broken custom overscroll effect is app code unless Compose double-applies or mismanages the node

Repo demos:
- `35. LazyColumn Interaction Edges`
- `52. Overscroll Effect`

#### `content`

Happy path:
- `item {}`
- `items(count)`
- `items(list)`
- `itemsIndexed(list)`
- `stickyHeader`
- Stable unique keys
- Mixed content types

Edge values:
- `items(count = 0)`
- `items(emptyList())`
- Very large counts
- Header/footer + large count
- Duplicate keys
- Unstable keys across recomposition
- Mixed tiny/zero/huge row sizes

Expected invalid input:
- `items(count < 0)` should fail fast
- Duplicate keys are invalid usage even if not always rejected eagerly

Bug-watch:
- `item {}` plus `items(Int.MAX_VALUE)` overflows the interval size accounting and can crash the app
- Duplicate keys are documented as invalid, but current key-map behavior is effectively last-write-wins instead of guaranteed eager rejection
- Huge valid counts can still overflow `scrollIndicatorState`

Repo demos:
- `4. Data Rendering API`
- `5. Data Updates`
- `6. Stable Keys And State`
- `12. Sticky Headers`
- `19. Animated Placement`
- `42. LazyListLayoutInfo Sidebar`
- `43. Variable Height Stress`
- `44. LazyList Int Overflow Crash`

### 2. `LazyListScope` DSL parameters

#### `item`

```kotlin
fun item(
    key: Any? = null,
    contentType: Any? = null,
    content: @Composable LazyItemScope.() -> Unit,
)
```

Test coverage:
- Item renders in the expected position.
- Header/footer `item {}` blocks stay where declared.
- `key = null` behavior versus explicit key behavior.
- `contentType = null` versus explicit content type when you have heterogeneous rows.

#### `items(count)`

```kotlin
fun items(
    count: Int,
    key: ((index: Int) -> Any)? = null,
    contentType: (index: Int) -> Any? = { null },
    itemContent: @Composable LazyItemScope.(index: Int) -> Unit,
)
```

Test coverage:
- `count = 0`, `1`, small list, medium list, very large list.
- Declared order equals rendered order.
- Index-based rendering remains correct with header/footer items around it.
- Explicit `key(index)` and `contentType(index)` when used.

#### `items(list)`

```kotlin
inline fun <T> LazyListScope.items(
    items: List<T>,
    noinline key: ((item: T) -> Any)? = null,
    noinline contentType: (item: T) -> Any? = { null },
    crossinline itemContent: @Composable LazyItemScope.(item: T) -> Unit,
)
```

Test coverage:
- Full collection renders.
- List replacement, append, insert, remove.
- Stable key preservation across reorder.
- Content updates do not bleed into other rows.

#### `itemsIndexed(list)`

```kotlin
inline fun <T> LazyListScope.itemsIndexed(
    items: List<T>,
    noinline key: ((index: Int, item: T) -> Any)? = null,
    crossinline contentType: (index: Int, item: T) -> Any? = { _, _ -> null },
    crossinline itemContent: @Composable LazyItemScope.(index: Int, item: T) -> Unit,
)
```

Test coverage:
- Index passed to content remains correct after insert/remove/reorder.
- Index plus key behavior does not drift after mutations.

#### `stickyHeader`

```kotlin
fun stickyHeader(
    key: Any? = null,
    contentType: Any? = null,
    content: @Composable LazyItemScope.(Int) -> Unit,
)
```

Test coverage:
- Header pins correctly.
- Next header replaces previous header correctly.
- Sticky header index is correct if you use it.
- Scroll-to-item and visible-item calculations remain sane with sticky headers present.

### 3. `key` and `contentType`

These are not separate composables, but they are important enough to test explicitly.

#### `key`

What it affects:
- Item identity
- State preservation
- Scroll-position maintenance across dataset changes

Test coverage:
- Stable unique keys preserve row-local state after reorder.
- Missing or unstable keys cause the expected state reassignment behavior.
- Insert/remove before first visible item keeps the same keyed item visible.
- Duplicate keys are not allowed and should be treated as invalid usage.

#### `contentType`

What it affects:
- Composition reuse compatibility

Test coverage:
- Heterogeneous rows still render correctly with and without explicit content types.
- Different content types do not reuse incompatible UI incorrectly.
- If your app does not use explicit `contentType`, a dedicated correctness pass is usually enough; performance-focused testing is optional.

## `rememberLazyListState`

### Stable overload

```kotlin
@Composable
fun rememberLazyListState(
    initialFirstVisibleItemIndex: Int = 0,
    initialFirstVisibleItemScrollOffset: Int = 0,
): LazyListState
```

Test coverage:
- Default initial position.
- Non-zero initial item index.
- Non-zero initial scroll offset.
- Opening directly at deep items such as row `1000`.
- Important note: changing these initial parameters later does not recreate the state automatically.

### Experimental overloads

```kotlin
@ExperimentalFoundationApi
fun rememberLazyListState(
    initialFirstVisibleItemIndex: Int = 0,
    initialFirstVisibleItemScrollOffset: Int = 0,
    prefetchStrategy: LazyListPrefetchStrategy = remember { LazyListPrefetchStrategy() },
): LazyListState

@ExperimentalFoundationApi
fun rememberLazyListState(
    cacheWindow: LazyLayoutCacheWindow,
    initialFirstVisibleItemIndex: Int = 0,
    initialFirstVisibleItemScrollOffset: Int = 0,
): LazyListState
```

Test coverage:
- Only if your app uses them.
- Prefetch strategy changes should be tested for correctness under fast scrolling and nested lists.
- Cache-window changes should be tested for memory/perf/regression behavior, not just visual correctness.

## `LazyListState`

Important public properties and functions in `1.11.0-beta01`:

```kotlin
val firstVisibleItemIndex: Int
val firstVisibleItemScrollOffset: Int
val layoutInfo: LazyListLayoutInfo
val interactionSource: InteractionSource
val isScrollInProgress: Boolean
var canScrollForward: Boolean
var canScrollBackward: Boolean
val scrollIndicatorState: ScrollIndicatorState?

suspend fun scrollToItem(index: Int, scrollOffset: Int = 0)
fun requestScrollToItem(index: Int, scrollOffset: Int = 0)
suspend fun animateScrollToItem(index: Int, scrollOffset: Int = 0)
```

### State property coverage

| Property | What to validate |
|---|---|
| `firstVisibleItemIndex` | Correct on first open, after manual scroll, after programmatic scroll, after insert/remove around the top, with header/footer present |
| `firstVisibleItemScrollOffset` | Correct sign and behavior for partially visible first item, especially after `scrollOffset` programmatic requests |
| `layoutInfo` | Visible range is plausible, `totalItemsCount` is correct, viewport bounds make sense after resize |
| `interactionSource` | Only if your UI reacts to drag interactions |
| `isScrollInProgress` | True during animated/manual scroll, false after settling |
| `canScrollForward` / `canScrollBackward` | Correct at top/start, middle, bottom/end |
| `scrollIndicatorState` | Only if your desktop build exposes a visible scroll indicator UI based on it |

### Scrolling function coverage

#### `scrollToItem(index, scrollOffset)`

Test coverage:
- Scroll to top, middle, end.
- Deep target like item `1000`.
- Target with small rows.
- Target with very tall rows.
- Target with large item spacing.
- Target with header/footer present.
- Repeated calls keep working consistently.

#### `animateScrollToItem(index, scrollOffset)`

Test coverage:
- Same coverage as `scrollToItem`.
- Verify animation finishes with target actually visible.
- Verify repeated clicks during or after animation do not wedge the list.

#### `requestScrollToItem(index, scrollOffset)`

What it is for:
- Requesting a position for the next remeasure, especially around dataset changes.

Test coverage:
- Usually only if your app uses it directly.
- Dataset update + requested reposition in the same frame.
- Scroll in progress gets canceled correctly.

## `LazyListLayoutInfo`

Public properties in `1.11.0-beta01`:

```kotlin
val visibleItemsInfo: List<LazyListItemInfo>
val viewportStartOffset: Int
val viewportEndOffset: Int
val totalItemsCount: Int
val viewportSize: IntSize
val orientation: Orientation
val reverseLayout: Boolean
val beforeContentPadding: Int
val afterContentPadding: Int
val mainAxisItemSpacing: Int
```

Test coverage:
- `visibleItemsInfo` updates while scrolling and after resize.
- `totalItemsCount` includes all declared lazy items, including header/footer `item {}` blocks.
- `beforeContentPadding` and `afterContentPadding` match configured `contentPadding`.
- `mainAxisItemSpacing` matches arrangement spacing.
- `orientation` and `reverseLayout` reflect actual list configuration.
- `viewportStartOffset` and `viewportEndOffset` behave correctly with content padding.

## `LazyListItemInfo`

Public properties in `1.11.0-beta01`:

```kotlin
val index: Int
val key: Any
val offset: Int
val size: Int
val contentType: Any?
```

Test coverage:
- `index` matches lazy index, not necessarily your domain-data index.
- `key` remains attached to the same logical item after reorder.
- `offset` moves monotonically during scroll in the expected direction.
- `size` reflects actual measured size for tiny, normal, and large items.
- `contentType` matches what you provided if you use it.

## `LazyItemScope`

Useful public modifiers in item content:

```kotlin
fun Modifier.fillParentMaxSize(fraction: Float = 1f): Modifier
fun Modifier.fillParentMaxWidth(fraction: Float = 1f): Modifier
fun Modifier.fillParentMaxHeight(fraction: Float = 1f): Modifier
fun Modifier.animateItem(
    fadeInSpec: FiniteAnimationSpec<Float>? = ...,
    placementSpec: FiniteAnimationSpec<IntOffset>? = ...,
    fadeOutSpec: FiniteAnimationSpec<Float>? = ...,
): Modifier
```

Test coverage:
- `fillParentMaxHeight` and `fillParentMaxWidth` in nested-scroll scenarios.
- Near-zero and full-size fractions.
- `animateItem` with keyed rows during insert/remove/reorder.
- Animated placement should not attach wrong content to wrong row.

This area matters because regular `fillMaxHeight` / `fillMaxWidth` are not enough inside lazy items on the main scroll axis. Nested lazy layouts are a known risk area and should always get a dedicated pass.

## Optional Experimental APIs

### `LazyListPrefetchStrategy`

Relevant only if you use custom prefetching.

Important parts:
- `onScroll(delta, layoutInfo)`
- `onVisibleItemsUpdated(layoutInfo)`
- `onNestedPrefetch(firstVisibleItemIndex)`
- `LazyListPrefetchStrategy(nestedPrefetchItemCount: Int = 2)`

Test coverage:
- Fast scrolling does not produce obviously stale or missing content.
- Nested list prefetch count behaves reasonably for rows inside columns.
- No obvious memory/perf regression after repeated deep scrolls.

### `LazyLayoutCacheWindow`

Relevant only if you pass a cache window into `rememberLazyListState`.

Test coverage:
- Correctness under repeated scrolls.
- Memory and progressive slowdown checks.
- Nested list behavior if the cache window is tuned aggressively.

## Minimum Test Matrix By API

If you want the minimum practical matrix that still maps back to the public API, cover at least:

- `LazyColumn` with:
  - `contentPadding = 0`
  - non-zero `contentPadding`
  - `reverseLayout = false`
  - `reverseLayout = true`
  - normal spacing
  - very large spacing
  - `userScrollEnabled = false`
- `LazyRow` with:
  - normal manual horizontal scrolling
  - programmatic horizontal scrolling
  - resize while scrolling
- `LazyListScope`:
  - `item`
  - `items(count)`
  - `items(list)`
  - `itemsIndexed`
  - `stickyHeader`
  - stable `key`
  - explicit `contentType`
- `LazyListState`:
  - `initialFirstVisibleItemIndex`
  - `initialFirstVisibleItemScrollOffset`
  - `scrollToItem`
  - `animateScrollToItem`
  - `requestScrollToItem` if used
- `LazyItemScope`:
  - `fillParentMaxHeight` for nested scroll cases
  - `animateItem` if your UI uses animated insert/remove/reorder
- `LazyListLayoutInfo` / `LazyListItemInfo`:
  - visible range
  - total item count
  - viewport offsets
  - item size and item offset

## What You Can Usually Skip

You usually do not need dedicated direct test cases for:
- Deprecated overloads
- Internal lazy-list classes such as `LazyList`, `LazyListMeasureResult`, or internal scroll-position classes
- Prefetch internals, unless your app explicitly opts into custom prefetch behavior

## Suggested Test-Case Labels

Good labels for your test suite:
- `lazycolumn_contentPadding_top_bottom`
- `lazycolumn_reverseLayout_initial_position`
- `lazycolumn_itemsCount_declared_order`
- `lazycolumn_itemsList_stableKeys_reorder_state`
- `lazycolumn_stickyHeader_pin_and_replace`
- `lazycolumn_scrollToItem_header_footer_indexing`
- `lazycolumn_animateScrollToItem_tall_rows`
- `lazycolumn_userScrollDisabled_programmaticScrollStillWorks`
- `lazycolumn_layoutInfo_totalItemsCount`
- `lazycolumn_nested_fillParentMaxHeight`
- `lazyrow_manual_scroll_and_resize`
- `lazyrow_programmatic_scroll_end_reachable`

## Sources

Official docs:
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/package-summary
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/LazyListState
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/LazyListLayoutInfo
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/LazyListItemInfo
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/LazyItemScope

Version-specific source inspected for Compose `1.11.0-beta01`:
- local source checkout of `compose-multiplatform-core` used for the demos and edge-case investigation
