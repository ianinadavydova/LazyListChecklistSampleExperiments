package org.example.lazylistchecklist

enum class DemoScreen(
    val route: String,
    val title: String,
    val summary: String,
) {
    BasicRendering(
        route = "basic-rendering",
        title = "1. Basic Rendering",
        summary = "Initial render, order, header/footer placement, spacing, padding, and dataset-size checks.",
    ),
    ManualScrolling(
        route = "manual-scrolling",
        title = "2. Manual Scrolling",
        summary = "Long-list smoke for trackpad, wheel, inertial scrolling, gaps, jumps, and resize behavior.",
    ),
    ProgrammaticScrolling(
        route = "programmatic-scrolling",
        title = "3. Programmatic Scrolling",
        summary = "scrollToItem, animateScrollToItem, reopen at item 1000, tiny/tall/spaced rows, and offset checks.",
    ),
    MultipleLists(
        route = "multiple-lists",
        title = "3b. Multiple Lists",
        summary = "Two independent LazyColumns stacked one after another, each with its own controls and state.",
    ),
    DataRenderingApi(
        route = "data-rendering-api",
        title = "4. Data Rendering API",
        summary = "Dedicated sample for item {}, items(count), items(list), declared order, and attached LazyListState.",
    ),
    DataUpdates(
        route = "data-updates",
        title = "5. Data Updates",
        summary = "Insert, remove, append, replace, and content-update operations with a stable-key list.",
    ),
    StableKeys(
        route = "stable-keys",
        title = "6. Stable Keys And State",
        summary = "Row-local state preservation across reorder, with a stable-keys toggle for direct comparison.",
    ),
    InteractiveRows(
        route = "interactive-rows",
        title = "7. Interactive Rows",
        summary = "Buttons, checkboxes, and text fields inside rows without the reordering complexity.",
    ),
    RenderedGraphics(
        route = "rendered-graphics",
        title = "8. Rendered Graphics",
        summary = "Minimal LazyColumn rows with Canvas-rendered graphics only.",
    ),
    SvgIcons(
        route = "svg-icons",
        title = "9. SVG Icons",
        summary = "Minimal LazyColumn rows with local SVG icon resources only.",
    ),
    NetworkPictures(
        route = "network-pictures",
        title = "10. Network Pictures",
        summary = "Minimal LazyColumn rows with network-loaded WEBP, JPEG, and PNG images.",
    ),
    AnimatedContent(
        route = "animated-content",
        title = "11. Animated Content",
        summary = "Minimal LazyColumn rows with pure Compose animation and video-like previews.",
    ),
    StickyHeaders(
        route = "sticky-headers",
        title = "12. Sticky Headers",
        summary = "Minimal stickyHeader sample to verify pinned sections and index behavior around section headers.",
    ),
    LazyRow(
        route = "lazy-row",
        title = "13. LazyRow",
        summary = "Horizontal manual/programmatic scrolling and card-order checks on macOS.",
    ),
    RandomPixelPictures(
        route = "random-pixel-pictures",
        title = "14. Random Pixel Pictures",
        summary = "5000 rows where every item renders a different deterministic random-pixel picture.",
    ),
    ProjectFiles(
        route = "project-files",
        title = "15. Project Files",
        summary = "300 real projects/files from disk in a project-picker style list with mixed icons.",
    ),
    ScreenReaderRows(
        route = "screen-reader-rows",
        title = "16. Screen Reader Rows",
        summary = "Minimal LazyColumn rows with merged semantics, focusable items, and click actions.",
    ),
    ReverseLayoutChecks(
        route = "reverse-layout-checks",
        title = "17. Reverse Layout Checks",
        summary = "Reverse LazyColumn and LazyRow scenarios for partial scrolling, offsets, and RTL checks.",
    ),
    FocusEdgeTraversal(
        route = "focus-edge-traversal",
        title = "18. Focus Edge Traversal",
        summary = "Focus the first or last visible row and walk past the viewport edge with keyboard navigation.",
    ),
    AnimatedPlacement(
        route = "animated-placement",
        title = "19. Animated Placement",
        summary = "Stable-key list with animateItem() reorder actions to expose jumps, overlaps, or missing rows.",
    ),
    RecreatedState(
        route = "recreated-state",
        title = "20. Recreated State",
        summary = "Recreate LazyListState with text-field rows and an optional dynamic modifier on row 0.",
    ),
    FullViewportGraphics(
        route = "full-viewport-graphics",
        title = "21. Full Viewport Graphics",
        summary = "Canvas-rendered rows that use fillParentMaxHeight() so each item takes the full list viewport.",
    ),
    RowDialogsAndPopups(
        route = "row-dialogs-and-popups",
        title = "22. Row Dialogs And Popups",
        summary = "LazyColumn rows that open either an AlertDialog or a row-anchored Popup on click.",
    ),
    KeyboardPageScroll(
        route = "keyboard-page-scroll",
        title = "23. Keyboard Page Scroll",
        summary = "Minimal focusable LazyColumn using built-in PageUp/PageDown handling without custom key code.",
    ),
    EndlessAutoScroll(
        route = "endless-auto-scroll",
        title = "24. Endless Auto Scroll",
        summary = "Minimal LazyColumn that scrolls forever and jumps back to the top when it reaches the end.",
    ),
    ProjectFocusTraversal(
        route = "project-focus-traversal",
        title = "25. Project Focus Traversal",
        summary = "Project-like rows with a main action plus trailing actions to test Tab focus across the viewport edge.",
    ),
    PlainLazyColumnFocus(
        route = "plain-lazycolumn-focus",
        title = "26. Plain LazyColumn Focus Repro",
        summary = "Tiny repro with plain LazyColumn rows, one main target, one dynamic star, and one stable menu target.",
    ),
    RendererGradientStress(
        route = "renderer-gradient-stress",
        title = "27. Renderer Gradient Stress",
        summary = "Renderer switch controls plus a 5,000,000-item gradient LazyColumn for deep-scroll stress testing.",
    ),
    LeftToRightRow(
        route = "left-to-right-row",
        title = "28. Left To Right Row",
        summary = "Explicit LTR LazyRow sample for comparison with RTL and reverse-layout horizontal cases.",
    ),
    LeftToRightText(
        route = "left-to-right-text",
        title = "29. Left To Right Text",
        summary = "Explicit LTR text sample with paths, versions, and punctuation in a plain LazyColumn.",
    ),
    RightToLeftText(
        route = "right-to-left-text",
        title = "30. Right To Left Text",
        summary = "Explicit RTL text sample with Arabic-like text, numbers, paths, and punctuation in a plain LazyColumn.",
    ),
    RightToLeftColumn(
        route = "right-to-left-column",
        title = "31. Right To Left Column",
        summary = "Explicit RTL LazyColumn sample with structured rows for comparison against standard LTR vertical layouts.",
    ),
    SimpleReverseLayouts(
        route = "simple-reverse-layouts",
        title = "32. Simple Reverse Layouts",
        summary = "Minimal reverse LazyColumn and LazyRow samples without the heavier QA instrumentation.",
    ),
    LazyColumnHappyPaths(
        route = "lazycolumn-happy-paths",
        title = "33. LazyColumn Happy Paths",
        summary = "Full-signature LazyColumn happy paths with explicit defaults, padding, reverse layout, and mixed content.",
    ),
    LazyColumnLayoutEdges(
        route = "lazycolumn-layout-edges",
        title = "34. LazyColumn Layout Edges",
        summary = "Full-signature LazyColumn layout edge cases for padding, spacing, alignment, tiny viewport, and reverse layout.",
    ),
    LazyColumnInteractionEdges(
        route = "lazycolumn-interaction-edges",
        title = "35. LazyColumn Interaction Edges",
        summary = "Full-signature LazyColumn interaction edges for explicit state, disabled scroll, null overscroll, and custom fling.",
    ),
    StateReinitScrollRegression(
        route = "state-reinit-scroll-regression",
        title = "36. State Reinit Scroll Regression",
        summary = "Desktop issue #3551 repro shape: replace LazyListState after a non-scrollable list, then try wheel scrolling again.",
    ),
    InteractiveContentRegression(
        route = "interactive-content-regression",
        title = "37. Interactive Content Regression",
        summary = "Reduced desktop regression shapes with alternating BasicTextField rows and a dynamic modifier on row 0.",
    ),
    ReversePartialScrollBug(
        route = "reverse-partial-scroll-bug",
        title = "38. Reverse Partial Scroll Bug",
        summary = "Tiny reverse-layout half-step repro for the ignored desktop partial-scroll tests in vertical, horizontal, and RTL row modes.",
    ),
    FocusTraversalViewportBug(
        route = "focus-traversal-viewport-bug",
        title = "39. Focus Traversal Viewport Bug",
        summary = "Small-viewport focus-beyond-bounds repro for keyboard traversal at the lazy-list viewport edge.",
    ),
    AnimatedPlacementBug(
        route = "animated-placement-bug",
        title = "40. Animated Placement Bug",
        summary = "Tighter animateItem() repro with reorder actions, reverseLayout, and variable heights in a small viewport.",
    ),
    LazyColumnComplexParameters(
        route = "lazycolumn-complex-parameters",
        title = "41. LazyColumn Complex Parameters",
        summary = "One parameter-dense LazyColumn screen with explicit modifier, state, padding, reverse layout, arrangement, alignment, fling, scroll enablement, and mixed content.",
    ),
    LazyListLayoutInfoSidebar(
        route = "lazylist-layoutinfo-sidebar",
        title = "42. LazyListLayoutInfo Sidebar",
        summary = "Docs-style sidebar plus a live LazyListLayoutInfo viewer with both a tiny dataset and an Int.MAX_VALUE virtual LazyColumn.",
    ),
    VariableHeightStress(
        route = "variable-height-stress",
        title = "43. Variable Height Stress",
        summary = "50,000 rows with deterministic random heights, including 0.dp items, huge items, and jump buttons for programmatic scroll checks.",
    ),
    LazyListIntOverflowCrash(
        route = "lazylist-int-overflow-crash",
        title = "44. LazyList Int Overflow Crash",
        summary = "Minimum repro for the crash shape: item { } plus items(count = Int.MAX_VALUE) inside one LazyColumn.",
    ),
    NegativeInitialIndex(
        route = "negative-initial-index",
        title = "45. Negative Initial Index",
        summary = "Potential crash repro for rememberLazyListState(initialFirstVisibleItemIndex = -1) on a plain LazyColumn.",
    ),
    ZeroViewportPaddingSemantics(
        route = "zero-viewport-padding-semantics",
        title = "46. Zero Viewport Padding Semantics",
        summary = "Zero-height LazyColumn plus large content padding to expose misleading visible items and negative semantics viewport math.",
    ),
    ScrollIndicatorOverflow(
        route = "scroll-indicator-overflow",
        title = "47. Scroll Indicator Overflow",
        summary = "Plain Int.MAX_VALUE-item LazyColumn showing scrollIndicatorState overflow under huge virtual content.",
    ),
    InfiniteContentPadding(
        route = "infinite-content-padding",
        title = "48. Infinite Content Padding",
        summary = "Trigger-based repro for LazyColumn contentPadding using Dp.Infinity on the main axis.",
    ),
    InfiniteSpacing(
        route = "infinite-spacing",
        title = "49. Infinite Spacing",
        summary = "Trigger-based repro for LazyColumn verticalArrangement = Arrangement.spacedBy(Dp.Infinity).",
    ),
    UnspecifiedSpacing(
        route = "unspecified-spacing",
        title = "50. Unspecified Spacing",
        summary = "Trigger-based repro for LazyColumn verticalArrangement = Arrangement.spacedBy(Dp.Unspecified).",
    ),
    FlingBehavior(
        route = "fling-behavior",
        title = "51. Fling Behavior",
        summary = "Dedicated LazyColumn flingBehavior demo with deterministic programmatic fling triggers for default and custom behaviors.",
    ),
    OverscrollEffect(
        route = "overscroll-effect",
        title = "52. Overscroll Effect",
        summary = "Dedicated LazyColumn overscrollEffect demo with platform default, explicit null, and a visible custom offset effect.",
    ),
    PointerEventInspector(
        route = "pointer-event-inspector",
        title = "53. Pointer Event Inspector",
        summary = "Live pointer logger for LazyColumn scroll input, showing Compose event type, scrollDelta, panOffset, and the Desktop native event class.",
    ),
}

const val DEMO_MENU_TAG = "demo-menu"
const val DEMO_MENU_BUTTON_TAG = "demo-menu-button"

fun demoOptionTag(screen: DemoScreen): String = "demo-option-${screen.route}"

fun sampleRootTag(screen: DemoScreen): String = "sample-root-${screen.route}"
