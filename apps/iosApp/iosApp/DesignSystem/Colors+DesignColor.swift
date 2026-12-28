//
//  AppColors+DesignColor.swift
//  iosApp
//

import SwiftUI
import shared

extension ColorToken {
    var color: Color {
		switch self {
		case ColorToken.background:
			AppColors.background
		case ColorToken.primarytext:
			AppColors.primary
		case ColorToken.secondarytext:
			AppColors.secondary
		case ColorToken.hinttext:
			AppColors.hintText
		case ColorToken.elevated:
			AppColors.elevated
		case ColorToken.actiontext:
			AppColors.actionText
		case ColorToken.divider:
			AppColors.divider
		case ColorToken.actiontextdisabled:
			AppColors.actionTextDisabled
		case ColorToken.inactive:
			AppColors.inactive
		case ColorToken.header:
			AppColors.header
		case ColorToken.success:
			AppColors.success
		case ColorToken.error:
			AppColors.error
		case ColorToken.warning:
			AppColors.warning
		case ColorToken.inactivetoggle:
			AppColors.inactiveToggle
		case ColorToken.button:
			AppColors.buttonPrimary
		case ColorToken.buttonactive:
			AppColors.buttonActive
		case ColorToken.buttoninactive:
			AppColors.buttonInactive
		case ColorToken.onaction:
			AppColors.onAction
		case ColorToken.chartblue:
			AppColors.chartBlue
		case ColorToken.chartorange:
			AppColors.chartOrange
		case ColorToken.chartpurple:
			AppColors.chartPurple
		case ColorToken.chartteal:
			AppColors.chartTeal
		case ColorToken.chartpink:
			AppColors.chartPink
		case ColorToken.chartgray:
			AppColors.chartGray
		default:
			AppColors.background
		}
    }
}
