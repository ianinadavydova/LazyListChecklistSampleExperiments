package org.example.lazylistchecklist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.example.lazylistchecklist.samples.AnimatedPlacementSample
import org.example.lazylistchecklist.samples.AnimatedPlacementBugSample
import org.example.lazylistchecklist.samples.FocusEdgeTraversalSample
import org.example.lazylistchecklist.samples.FocusTraversalViewportBugSample
import org.example.lazylistchecklist.samples.FullViewportGraphicsSample
import org.example.lazylistchecklist.samples.RecreatedStateSample
import org.example.lazylistchecklist.samples.ReverseLayoutChecksSample
import org.example.lazylistchecklist.samples.ReversePartialScrollBugSample
import org.example.lazylistchecklist.samples.RowDialogsAndPopupsSample
import org.example.lazylistchecklist.samples.ScreenReaderRowsSample
import org.example.lazylistchecklist.samples.BasicRenderingSample
import org.example.lazylistchecklist.samples.AnimatedContentSample
import org.example.lazylistchecklist.samples.DataRenderingApiSample
import org.example.lazylistchecklist.samples.DataUpdatesSample
import org.example.lazylistchecklist.samples.InteractiveRowsSample
import org.example.lazylistchecklist.samples.KeyboardPageScrollSample
import org.example.lazylistchecklist.samples.LazyColumnHappyPathsSample
import org.example.lazylistchecklist.samples.LazyColumnInteractionEdgesSample
import org.example.lazylistchecklist.samples.LazyColumnLayoutEdgesSample
import org.example.lazylistchecklist.samples.LazyColumnComplexParametersSample
import org.example.lazylistchecklist.samples.InfiniteContentPaddingSample
import org.example.lazylistchecklist.samples.InfiniteSpacingSample
import org.example.lazylistchecklist.samples.NegativeInitialIndexSample
import org.example.lazylistchecklist.samples.LazyListIntOverflowCrashSample
import org.example.lazylistchecklist.samples.LazyListLayoutInfoSidebarSample
import org.example.lazylistchecklist.samples.LazyRowSample
import org.example.lazylistchecklist.samples.LeftToRightRowSample
import org.example.lazylistchecklist.samples.LeftToRightTextSample
import org.example.lazylistchecklist.samples.ManualScrollingSample
import org.example.lazylistchecklist.samples.MultipleListsSample
import org.example.lazylistchecklist.samples.NetworkPicturesSample
import org.example.lazylistchecklist.samples.EndlessAutoScrollSample
import org.example.lazylistchecklist.samples.FlingBehaviorSample
import org.example.lazylistchecklist.samples.PlainLazyColumnFocusSample
import org.example.lazylistchecklist.samples.ProjectFocusTraversalSample
import org.example.lazylistchecklist.samples.ProgrammaticScrollingSample
import org.example.lazylistchecklist.samples.ProjectFilesSample
import org.example.lazylistchecklist.samples.RandomPixelPicturesSample
import org.example.lazylistchecklist.samples.RenderedGraphicsSample
import org.example.lazylistchecklist.samples.RendererGradientStressSample
import org.example.lazylistchecklist.samples.RightToLeftColumnSample
import org.example.lazylistchecklist.samples.RightToLeftTextSample
import org.example.lazylistchecklist.samples.SimpleReverseLayoutsSample
import org.example.lazylistchecklist.samples.SvgIconsSample
import org.example.lazylistchecklist.samples.StableKeysSample
import org.example.lazylistchecklist.samples.StateReinitScrollRegressionSample
import org.example.lazylistchecklist.samples.InteractiveContentRegressionSample
import org.example.lazylistchecklist.samples.StickyHeadersSample
import org.example.lazylistchecklist.samples.UnspecifiedSpacingSample
import org.example.lazylistchecklist.samples.VariableHeightStressSample
import org.example.lazylistchecklist.samples.OverscrollEffectSample
import org.example.lazylistchecklist.samples.PointerEventInspectorSample
import org.example.lazylistchecklist.samples.ScrollIndicatorOverflowSample
import org.example.lazylistchecklist.samples.ZeroViewportPaddingSemanticsSample

@Composable
@Preview
fun App(
    currentRendererLabel: String? = null,
    onRendererSelected: (RendererSelection) -> Unit = {},
) {
    MaterialTheme {
        var selectedDemo by remember { mutableStateOf<DemoScreen?>(null) }

        Surface(modifier = Modifier.fillMaxSize()) {
            if (selectedDemo == null) {
                DemoMenu(onSelect = { selectedDemo = it })
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (selectedDemo) {
                        DemoScreen.BasicRendering -> BasicRenderingSample { selectedDemo = null }
                        DemoScreen.ManualScrolling -> ManualScrollingSample { selectedDemo = null }
                        DemoScreen.ProgrammaticScrolling -> ProgrammaticScrollingSample { selectedDemo = null }
                        DemoScreen.MultipleLists -> MultipleListsSample { selectedDemo = null }
                        DemoScreen.DataRenderingApi -> DataRenderingApiSample { selectedDemo = null }
                        DemoScreen.DataUpdates -> DataUpdatesSample { selectedDemo = null }
                        DemoScreen.StableKeys -> StableKeysSample { selectedDemo = null }
                        DemoScreen.InteractiveRows -> InteractiveRowsSample { selectedDemo = null }
                        DemoScreen.RenderedGraphics -> RenderedGraphicsSample { selectedDemo = null }
                        DemoScreen.SvgIcons -> SvgIconsSample { selectedDemo = null }
                        DemoScreen.NetworkPictures -> NetworkPicturesSample { selectedDemo = null }
                        DemoScreen.AnimatedContent -> AnimatedContentSample { selectedDemo = null }
                        DemoScreen.StickyHeaders -> StickyHeadersSample { selectedDemo = null }
                        DemoScreen.LazyRow -> LazyRowSample { selectedDemo = null }
                        DemoScreen.RandomPixelPictures -> RandomPixelPicturesSample { selectedDemo = null }
                        DemoScreen.ProjectFiles -> ProjectFilesSample { selectedDemo = null }
                        DemoScreen.ScreenReaderRows -> ScreenReaderRowsSample { selectedDemo = null }
                        DemoScreen.ReverseLayoutChecks -> ReverseLayoutChecksSample { selectedDemo = null }
                        DemoScreen.FocusEdgeTraversal -> FocusEdgeTraversalSample { selectedDemo = null }
                        DemoScreen.AnimatedPlacement -> AnimatedPlacementSample { selectedDemo = null }
                        DemoScreen.RecreatedState -> RecreatedStateSample { selectedDemo = null }
                        DemoScreen.FullViewportGraphics -> FullViewportGraphicsSample { selectedDemo = null }
                        DemoScreen.RowDialogsAndPopups -> RowDialogsAndPopupsSample { selectedDemo = null }
                        DemoScreen.KeyboardPageScroll -> KeyboardPageScrollSample { selectedDemo = null }
                        DemoScreen.EndlessAutoScroll -> EndlessAutoScrollSample { selectedDemo = null }
                        DemoScreen.ProjectFocusTraversal -> ProjectFocusTraversalSample { selectedDemo = null }
                        DemoScreen.PlainLazyColumnFocus -> PlainLazyColumnFocusSample { selectedDemo = null }
                        DemoScreen.RendererGradientStress -> RendererGradientStressSample(
                            onBack = { selectedDemo = null },
                            currentRendererLabel = currentRendererLabel,
                            onRendererSelected = onRendererSelected,
                        )
                        DemoScreen.LeftToRightRow -> LeftToRightRowSample { selectedDemo = null }
                        DemoScreen.LeftToRightText -> LeftToRightTextSample { selectedDemo = null }
                        DemoScreen.RightToLeftText -> RightToLeftTextSample { selectedDemo = null }
                        DemoScreen.RightToLeftColumn -> RightToLeftColumnSample { selectedDemo = null }
                        DemoScreen.SimpleReverseLayouts -> SimpleReverseLayoutsSample { selectedDemo = null }
                        DemoScreen.LazyColumnHappyPaths -> LazyColumnHappyPathsSample { selectedDemo = null }
                        DemoScreen.LazyColumnLayoutEdges -> LazyColumnLayoutEdgesSample { selectedDemo = null }
                        DemoScreen.LazyColumnInteractionEdges -> LazyColumnInteractionEdgesSample { selectedDemo = null }
                        DemoScreen.StateReinitScrollRegression -> StateReinitScrollRegressionSample { selectedDemo = null }
                        DemoScreen.InteractiveContentRegression -> InteractiveContentRegressionSample { selectedDemo = null }
                        DemoScreen.ReversePartialScrollBug -> ReversePartialScrollBugSample { selectedDemo = null }
                        DemoScreen.FocusTraversalViewportBug -> FocusTraversalViewportBugSample { selectedDemo = null }
                        DemoScreen.AnimatedPlacementBug -> AnimatedPlacementBugSample { selectedDemo = null }
                        DemoScreen.LazyColumnComplexParameters -> LazyColumnComplexParametersSample { selectedDemo = null }
                        DemoScreen.LazyListLayoutInfoSidebar -> LazyListLayoutInfoSidebarSample { selectedDemo = null }
                        DemoScreen.VariableHeightStress -> VariableHeightStressSample { selectedDemo = null }
                        DemoScreen.LazyListIntOverflowCrash -> LazyListIntOverflowCrashSample() { selectedDemo = null }
                        DemoScreen.NegativeInitialIndex -> NegativeInitialIndexSample { selectedDemo = null }
                        DemoScreen.ZeroViewportPaddingSemantics -> ZeroViewportPaddingSemanticsSample { selectedDemo = null }
                        DemoScreen.ScrollIndicatorOverflow -> ScrollIndicatorOverflowSample { selectedDemo = null }
                        DemoScreen.InfiniteContentPadding -> InfiniteContentPaddingSample { selectedDemo = null }
                        DemoScreen.InfiniteSpacing -> InfiniteSpacingSample { selectedDemo = null }
                        DemoScreen.UnspecifiedSpacing -> UnspecifiedSpacingSample { selectedDemo = null }
                        DemoScreen.FlingBehavior -> FlingBehaviorSample { selectedDemo = null }
                        DemoScreen.OverscrollEffect -> OverscrollEffectSample { selectedDemo = null }
                        DemoScreen.PointerEventInspector -> PointerEventInspectorSample { selectedDemo = null }
                        null -> Unit
                    }

                    Button(
                        onClick = { selectedDemo = null },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .testTag(DEMO_MENU_BUTTON_TAG),
                    ) {
                        Text("Menu")
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoMenu(onSelect: (DemoScreen) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "LazyList Checklist Demo",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Focused manual-test samples for Compose Multiplatform LazyColumn and LazyRow on macOS.",
            style = MaterialTheme.typography.bodyLarge,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag(DEMO_MENU_TAG),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(DemoScreen.entries) { screen ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(screen) }
                        .testTag(demoOptionTag(screen)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = screen.title,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = screen.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
