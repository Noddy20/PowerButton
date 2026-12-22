package com.core.screenshottesting

import com.github.takahirom.roborazzi.AndroidComposePreviewTester
import com.github.takahirom.roborazzi.ComposePreviewTester
import com.github.takahirom.roborazzi.ComposePreviewTester.TestParameter.JUnit4TestParameter.AndroidPreviewJUnit4TestParameter
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.ThresholdValidator

/**
 * Runs every @Preview the way Roborazzi's default tester does, but lets a
 * screenshot differ from its reference in up to [CHANGE_THRESHOLD] of its
 * pixels. Robolectric anti-aliases curved edges, such as a dialog's rounded
 * corners, slightly differently on macOS and Linux, so a reference recorded on
 * one fails an exact comparison on the other. Any visible change to text,
 * colour or layout touches far more pixels than this and still fails.
 */
@OptIn(ExperimentalRoborazziApi::class)
class ScreenshotTester :
    ComposePreviewTester<AndroidPreviewJUnit4TestParameter> by AndroidComposePreviewTester(TolerantCapturer)

@OptIn(ExperimentalRoborazziApi::class)
private object TolerantCapturer : AndroidComposePreviewTester.Capturer {
    private val default = AndroidComposePreviewTester.DefaultCapturer()

    override fun capture(parameter: AndroidComposePreviewTester.CaptureParameter) {
        val options = parameter.roborazziOptions
        default.capture(
            parameter.copy(
                roborazziOptions = options.copy(
                    compareOptions = options.compareOptions.copy(
                        resultValidator = ThresholdValidator(CHANGE_THRESHOLD)
                    )
                )
            )
        )
    }
}

/** The share of pixels, from 0 to 1, that may differ: about 2,600 on a Pixel 7. */
private const val CHANGE_THRESHOLD = 0.001f
