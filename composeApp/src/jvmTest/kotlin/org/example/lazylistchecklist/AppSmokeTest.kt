package org.example.lazylistchecklist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.example.lazylistchecklist.samples.BASIC_RENDERING_LIST_TAG
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AppSmokeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appShowsChecklistMenu() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithText("1. Basic Rendering").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ProjectFocusTraversal)))
        composeTestRule.onNodeWithText("25. Project Focus Traversal").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.PlainLazyColumnFocus)))
        composeTestRule.onNodeWithText("26. Plain LazyColumn Focus Repro").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RendererGradientStress)))
        composeTestRule.onNodeWithText("27. Renderer Gradient Stress").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LeftToRightRow)))
        composeTestRule.onNodeWithText("28. Left To Right Row").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LeftToRightText)))
        composeTestRule.onNodeWithText("29. Left To Right Text").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RightToLeftText)))
        composeTestRule.onNodeWithText("30. Right To Left Text").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RightToLeftColumn)))
        composeTestRule.onNodeWithText("31. Right To Left Column").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.SimpleReverseLayouts)))
        composeTestRule.onNodeWithText("32. Simple Reverse Layouts").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnHappyPaths)))
        composeTestRule.onNodeWithText("33. LazyColumn Happy Paths").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnLayoutEdges)))
        composeTestRule.onNodeWithText("34. LazyColumn Layout Edges").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnInteractionEdges)))
        composeTestRule.onNodeWithText("35. LazyColumn Interaction Edges").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.StateReinitScrollRegression)))
        composeTestRule.onNodeWithText("36. State Reinit Scroll Regression").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.InteractiveContentRegression)))
        composeTestRule.onNodeWithText("37. Interactive Content Regression").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ReversePartialScrollBug)))
        composeTestRule.onNodeWithText("38. Reverse Partial Scroll Bug").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.FocusTraversalViewportBug)))
        composeTestRule.onNodeWithText("39. Focus Traversal Viewport Bug").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.AnimatedPlacementBug)))
        composeTestRule.onNodeWithText("40. Animated Placement Bug").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnComplexParameters)))
        composeTestRule.onNodeWithText("41. LazyColumn Complex Parameters").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyListLayoutInfoSidebar)))
        composeTestRule.onNodeWithText("42. LazyListLayoutInfo Sidebar").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.VariableHeightStress)))
        composeTestRule.onNodeWithText("43. Variable Height Stress").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyListIntOverflowCrash)))
        composeTestRule.onNodeWithText("44. LazyList Int Overflow Crash").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.NegativeInitialIndex)))
        composeTestRule.onNodeWithText("45. Negative Initial Index").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ZeroViewportPaddingSemantics)))
        composeTestRule.onNodeWithText("46. Zero Viewport Padding Semantics").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ScrollIndicatorOverflow)))
        composeTestRule.onNodeWithText("47. Scroll Indicator Overflow").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.InfiniteContentPadding)))
        composeTestRule.onNodeWithText("48. Infinite Content Padding").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.InfiniteSpacing)))
        composeTestRule.onNodeWithText("49. Infinite Spacing").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.UnspecifiedSpacing)))
        composeTestRule.onNodeWithText("50. Unspecified Spacing").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.FlingBehavior)))
        composeTestRule.onNodeWithText("51. Fling Behavior").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.OverscrollEffect)))
        composeTestRule.onNodeWithText("52. Overscroll Effect").assertIsDisplayed()
        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.PointerEventInspector)))
        composeTestRule.onNodeWithText("53. Pointer Event Inspector").assertIsDisplayed()
    }

    @Test
    fun canOpenProgrammaticScrollingSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ProgrammaticScrolling)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ProgrammaticScrolling)).assertIsDisplayed()
    }

    @Test
    fun basicRenderingKeepsCorrectFirstVisibleLabelAfterDatasetExpansion() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.BasicRendering)).performClick()
        composeTestRule.onNodeWithText("Rows 100").performClick()
        composeTestRule.onNodeWithTag(BASIC_RENDERING_LIST_TAG)
            .performScrollToNode(hasText("Row 50"))
        assertTrue(composeTestRule.onAllNodesWithText("header/footer only").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun canOpenDataUpdatesSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.DataUpdates)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.DataUpdates)).assertIsDisplayed()
    }

    @Test
    fun canOpenSvgIconsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.SvgIcons)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.SvgIcons)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.SvgIcons)).assertIsDisplayed()
    }

    @Test
    fun canOpenAnimatedContentSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.AnimatedContent)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.AnimatedContent)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.AnimatedContent)).assertIsDisplayed()
    }

    @Test
    fun canOpenLazyRowSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG).performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyRow)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LazyRow)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LazyRow)).assertIsDisplayed()
    }

    @Test
    fun canOpenRandomPixelPicturesSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RandomPixelPictures)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.RandomPixelPictures)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.RandomPixelPictures)).assertIsDisplayed()
    }

    @Test
    fun canOpenProjectFilesSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ProjectFiles)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ProjectFiles)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ProjectFiles)).assertIsDisplayed()
    }

    @Test
    fun canOpenScreenReaderRowsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ScreenReaderRows)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ScreenReaderRows)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ScreenReaderRows)).assertIsDisplayed()
    }

    @Test
    fun canOpenReverseLayoutChecksSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ReverseLayoutChecks)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ReverseLayoutChecks)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ReverseLayoutChecks)).assertIsDisplayed()
    }

    @Test
    fun canOpenFocusEdgeTraversalSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.FocusEdgeTraversal)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.FocusEdgeTraversal)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.FocusEdgeTraversal)).assertIsDisplayed()
    }

    @Test
    fun canOpenAnimatedPlacementSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.AnimatedPlacement)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.AnimatedPlacement)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.AnimatedPlacement)).assertIsDisplayed()
    }

    @Test
    fun canOpenRecreatedStateSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RecreatedState)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.RecreatedState)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.RecreatedState)).assertIsDisplayed()
    }

    @Test
    fun canOpenFullViewportGraphicsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.FullViewportGraphics)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.FullViewportGraphics)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.FullViewportGraphics)).assertIsDisplayed()
    }

    @Test
    fun canOpenRowDialogsAndPopupsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RowDialogsAndPopups)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.RowDialogsAndPopups)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.RowDialogsAndPopups)).assertIsDisplayed()
    }

    @Test
    fun canOpenKeyboardPageScrollSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.KeyboardPageScroll)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.KeyboardPageScroll)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.KeyboardPageScroll)).assertIsDisplayed()
    }

    @Test
    fun canOpenEndlessAutoScrollSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.EndlessAutoScroll)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.EndlessAutoScroll)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.EndlessAutoScroll)).assertIsDisplayed()
    }

    @Test
    fun canOpenProjectFocusTraversalSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ProjectFocusTraversal)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ProjectFocusTraversal)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ProjectFocusTraversal)).assertIsDisplayed()
    }

    @Test
    fun canOpenPlainLazyColumnFocusSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.PlainLazyColumnFocus)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.PlainLazyColumnFocus)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.PlainLazyColumnFocus)).assertIsDisplayed()
    }

    @Test
    fun canOpenRendererGradientStressSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RendererGradientStress)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.RendererGradientStress)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.RendererGradientStress)).assertIsDisplayed()
    }

    @Test
    fun canOpenLeftToRightRowSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LeftToRightRow)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LeftToRightRow)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LeftToRightRow)).assertIsDisplayed()
    }

    @Test
    fun canOpenLeftToRightTextSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LeftToRightText)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LeftToRightText)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LeftToRightText)).assertIsDisplayed()
    }

    @Test
    fun canOpenRightToLeftTextSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RightToLeftText)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.RightToLeftText)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.RightToLeftText)).assertIsDisplayed()
    }

    @Test
    fun canOpenRightToLeftColumnSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.RightToLeftColumn)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.RightToLeftColumn)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.RightToLeftColumn)).assertIsDisplayed()
    }

    @Test
    fun canOpenSimpleReverseLayoutsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.SimpleReverseLayouts)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.SimpleReverseLayouts)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.SimpleReverseLayouts)).assertIsDisplayed()
    }

    @Test
    fun canOpenLazyColumnHappyPathsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnHappyPaths)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LazyColumnHappyPaths)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LazyColumnHappyPaths)).assertIsDisplayed()
    }

    @Test
    fun canOpenLazyColumnLayoutEdgesSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnLayoutEdges)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LazyColumnLayoutEdges)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LazyColumnLayoutEdges)).assertIsDisplayed()
    }

    @Test
    fun canOpenLazyColumnInteractionEdgesSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyColumnInteractionEdges)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LazyColumnInteractionEdges)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LazyColumnInteractionEdges)).assertIsDisplayed()
    }

    @Test
    fun canOpenStateReinitScrollRegressionSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.StateReinitScrollRegression)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.StateReinitScrollRegression)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.StateReinitScrollRegression)).assertIsDisplayed()
    }

    @Test
    fun canOpenInteractiveContentRegressionSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.InteractiveContentRegression)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.InteractiveContentRegression)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.InteractiveContentRegression)).assertIsDisplayed()
    }

    @Test
    fun canOpenReversePartialScrollBugSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ReversePartialScrollBug)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ReversePartialScrollBug)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ReversePartialScrollBug)).assertIsDisplayed()
    }

    @Test
    fun canOpenFocusTraversalViewportBugSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.FocusTraversalViewportBug)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.FocusTraversalViewportBug)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.FocusTraversalViewportBug)).assertIsDisplayed()
    }

    @Test
    fun canOpenAnimatedPlacementBugSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.AnimatedPlacementBug)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.AnimatedPlacementBug)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.AnimatedPlacementBug)).assertIsDisplayed()
    }

    @Test
    fun canSwitchLazyListLayoutInfoSidebarToMaximumElements() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyListLayoutInfoSidebar)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LazyListLayoutInfoSidebar)).performClick()
        composeTestRule.onNodeWithText("Maximum elements").performClick()
        composeTestRule
            .onNodeWithText("A virtual list with Int.MAX_VALUE rows to stress LazyColumn count handling.")
            .assertIsDisplayed()
    }

    @Test
    fun canOpenVariableHeightStressSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.VariableHeightStress)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.VariableHeightStress)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.VariableHeightStress)).assertIsDisplayed()
    }

    @Test
    fun canOpenLazyListIntOverflowCrashSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.LazyListIntOverflowCrash)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.LazyListIntOverflowCrash)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.LazyListIntOverflowCrash)).assertIsDisplayed()
    }

    @Test
    fun canOpenNegativeInitialIndexSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.NegativeInitialIndex)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.NegativeInitialIndex)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.NegativeInitialIndex)).assertIsDisplayed()
    }

    @Test
    fun canOpenZeroViewportPaddingSemanticsSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ZeroViewportPaddingSemantics)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ZeroViewportPaddingSemantics)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ZeroViewportPaddingSemantics)).assertIsDisplayed()
    }

    @Test
    fun canOpenScrollIndicatorOverflowSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.ScrollIndicatorOverflow)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.ScrollIndicatorOverflow)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.ScrollIndicatorOverflow)).assertIsDisplayed()
    }

    @Test
    fun canOpenInfiniteContentPaddingSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.InfiniteContentPadding)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.InfiniteContentPadding)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.InfiniteContentPadding)).assertIsDisplayed()
    }

    @Test
    fun canOpenInfiniteSpacingSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.InfiniteSpacing)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.InfiniteSpacing)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.InfiniteSpacing)).assertIsDisplayed()
    }

    @Test
    fun canOpenUnspecifiedSpacingSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.UnspecifiedSpacing)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.UnspecifiedSpacing)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.UnspecifiedSpacing)).assertIsDisplayed()
    }

    @Test
    fun canOpenFlingBehaviorSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.FlingBehavior)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.FlingBehavior)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.FlingBehavior)).assertIsDisplayed()
    }

    @Test
    fun canOpenOverscrollEffectSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.OverscrollEffect)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.OverscrollEffect)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.OverscrollEffect)).assertIsDisplayed()
    }

    @Test
    fun canOpenPointerEventInspectorSample() {
        composeTestRule.setContent {
            App()
        }

        composeTestRule.onNodeWithTag(DEMO_MENU_TAG)
            .performScrollToNode(hasTestTag(demoOptionTag(DemoScreen.PointerEventInspector)))
        composeTestRule.onNodeWithTag(demoOptionTag(DemoScreen.PointerEventInspector)).performClick()
        composeTestRule.onNodeWithTag(sampleRootTag(DemoScreen.PointerEventInspector)).assertIsDisplayed()
    }

}
