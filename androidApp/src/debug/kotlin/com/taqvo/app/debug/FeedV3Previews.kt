package com.taqvo.app.debug

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.taqvo.app.feature.feed.FeedHomeSample
import com.taqvo.app.feature.feed.ToolsHubSample

// The v3 home screen and Ilovalar for the VS Code Compose Preview pane, which renders this module
// only. Debug builds only; the samples themselves live in shared (FeedPreviews.kt).

@Preview(name = "Home", widthDp = 390, heightDp = 844)
@Composable
private fun HomePreview() = FeedHomeSample(likesToday = 1, chips = false)

@Preview(name = "Home · help chips", widthDp = 390, heightDp = 844)
@Composable
private fun HomeChipsPreview() = FeedHomeSample(likesToday = 3, chips = true)

@Preview(name = "Home · goal met", widthDp = 390, heightDp = 844)
@Composable
private fun HomeGoalPreview() = FeedHomeSample(likesToday = 5, chips = false)

@Preview(name = "Ilovalar", widthDp = 390, heightDp = 844)
@Composable
private fun HubPreview() = ToolsHubSample(streak = 3, week = listOf(false, false, false, false, true, true, true))

@Preview(name = "Ilovalar · no streak", widthDp = 390, heightDp = 844)
@Composable
private fun HubEmptyPreview() = ToolsHubSample(streak = 0, week = List(7) { false })
