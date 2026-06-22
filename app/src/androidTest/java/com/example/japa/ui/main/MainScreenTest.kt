package com.example.japa.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for [com.example.japa.ui.main.MainScreen]. */
class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setup() {
    composeTestRule.setContent {
      MainScreenContent(
          japaCount = 5,
          malaCount = 2,
          onIncrement = {},
          onDecrement = {},
          onResetJapaClick = {},
          onResetMalaClick = {}
      )
    }
  }

  @Test
  fun testCounterDisplays() {
    composeTestRule.onNodeWithText("5").assertExists()
    composeTestRule.onNodeWithText("of 108").assertExists()
    composeTestRule.onNodeWithText("2").assertExists()
  }
}
