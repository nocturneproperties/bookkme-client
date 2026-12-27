package me.bookk.designsystem.theme

import com.varabyte.kobweb.compose.ui.graphics.Color
import dev.icerock.moko.resources.ColorResource
import me.bookk.android.designsystem.resources.DesignSystem

class WebColors(
    val background: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val hintText: Color,
    val elevated: Color,
    val divider: Color,
    val actionTextDisabled: Color,
    val actionText: Color,
    val inactive: Color,
    val blurredBackground: Color,
    val header: Color,
    val success: Color,
    val error: Color,
    val warning: Color,
    val inactiveToggle: Color,
    val button: Color,
    val buttonInactive: Color,
    val buttonActive: Color,
    val onAction: Color,
    val chart: ChartColors,
) {
    companion object {
        val light = WebColors(
            background = DesignSystem.colors.lightBackground.web(),
            primaryText = DesignSystem.colors.lightPrimaryText.web(),
            secondaryText = DesignSystem.colors.lightSecondaryText.web(),
            hintText = DesignSystem.colors.lightHintText.web(),
            elevated = DesignSystem.colors.lightElevated.web(),
            divider = DesignSystem.colors.lightDivider.web(),
            actionTextDisabled = DesignSystem.colors.lightActionTextDisabled.web(),
            actionText = DesignSystem.colors.lightActionText.web(),
            inactive = DesignSystem.colors.lightInactive.web(),
            blurredBackground = DesignSystem.colors.lightBlurredBackground.web(),
            header = DesignSystem.colors.lightHeader.web(),
            success = DesignSystem.colors.lightSuccess.web(),
            error = DesignSystem.colors.lightError.web(),
            warning = DesignSystem.colors.lightWarning.web(),
            inactiveToggle = DesignSystem.colors.lightInactiveToggle.web(),
            button = DesignSystem.colors.lightButton.web(),
            buttonInactive = DesignSystem.colors.lightButtonInactive.web(),
            buttonActive = DesignSystem.colors.lightButtonActive.web(),
            onAction = DesignSystem.colors.lightOnAction.web(),
            chart = ChartColors(
                blue = DesignSystem.colors.lightChartBlue.web(),
                orange = DesignSystem.colors.lightChartOrange.web(),
                purple = DesignSystem.colors.lightChartPurple.web(),
                teal = DesignSystem.colors.lightChartTeal.web(),
                pink = DesignSystem.colors.lightChartPink.web(),
                gray = DesignSystem.colors.lightChartGray.web(),
            ),
        )

        val dark = WebColors(
            background = DesignSystem.colors.darkBackground.web(),
            primaryText = DesignSystem.colors.darkPrimaryText.web(),
            secondaryText = DesignSystem.colors.darkSecondaryText.web(),
            hintText = DesignSystem.colors.darkHintText.web(),
            elevated = DesignSystem.colors.darkElevated.web(),
            divider = DesignSystem.colors.darkDivider.web(),
            actionTextDisabled = DesignSystem.colors.darkActionTextDisabled.web(),
            actionText = DesignSystem.colors.darkActionText.web(),
            inactive = DesignSystem.colors.darkInactive.web(),
            blurredBackground = DesignSystem.colors.darkBlurredBackground.web(),
            header = DesignSystem.colors.darkHeader.web(),
            success = DesignSystem.colors.darkSuccess.web(),
            error = DesignSystem.colors.darkError.web(),
            warning = DesignSystem.colors.darkWarning.web(),
            inactiveToggle = DesignSystem.colors.darkInactiveToggle.web(),
            button = DesignSystem.colors.darkButton.web(),
            buttonInactive = DesignSystem.colors.darkButtonInactive.web(),
            buttonActive = DesignSystem.colors.darkButtonActive.web(),
            onAction = DesignSystem.colors.darkOnAction.web(),
            chart = ChartColors(
                blue = DesignSystem.colors.darkChartBlue.web(),
                orange = DesignSystem.colors.darkChartOrange.web(),
                purple = DesignSystem.colors.darkChartPurple.web(),
                teal = DesignSystem.colors.darkChartTeal.web(),
                pink = DesignSystem.colors.darkChartPink.web(),
                gray = DesignSystem.colors.darkChartGray.web(),
            ),
        )
    }
}

class ChartColors(
    val blue: Color,
    val orange: Color,
    val purple: Color,
    val teal: Color,
    val pink: Color,
    val gray: Color,
)

private fun ColorResource.web(): Color {
    return Color.rgba(lightColor.red, lightColor.green, lightColor.blue, lightColor.alpha)
}
