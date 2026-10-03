package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.coursecreator.aarif.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Glossy Courses", appName)
  }

  @Test
  fun `course and episode models have default parameters`() {
    val course = com.aistudio.coursecreator.aarif.data.model.Course(
      id = "test_1",
      title = "Test Course",
      price = 499.0
    )
    assertEquals("Test Course", course.title)
    assertEquals(0, course.episodeCount)

    val ep = com.aistudio.coursecreator.aarif.data.model.Episode(
      id = "ep_1",
      courseId = "test_1",
      episodeNumber = 1,
      title = "Intro",
      videoUrl = "https://www.youtube.com/watch?v=fiz16n6W9k0"
    )
    assertEquals(1, ep.episodeNumber)
    assertEquals("fiz16n6W9k0", com.aistudio.coursecreator.aarif.ui.components.extractYouTubeId(ep.videoUrl))
  }
}
