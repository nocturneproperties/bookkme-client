//
//  Colors.swift
//  iosApp
//
//  Created by Antiufieiev Michael on 29.12.2024.
//  Copyright © 2024 BookkMe. All rights reserved.
//

import shared
import SwiftUI


class AppColors {
    
    static var background: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkBackground,
                light: DesignSystem.colors().lightBackground
            )
        }
    }
    static var primary: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkPrimaryText,
                light: DesignSystem.colors().lightPrimaryText
            )
        }
    }
    static var secondary: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkSecondaryText,
                light: DesignSystem.colors().lightSecondaryText
            )
        }
    }
    static var hintText: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkHintText,
                light: DesignSystem.colors().lightHintText
            )
        }
    }
    static var elevated: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkElevated,
                light: DesignSystem.colors().lightElevated
            )
        }
    }
    static var actionText: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkActionText,
                light: DesignSystem.colors().lightActionText
            )
        }
    }
    static var actionTextDisabled: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkActionTextDisabled,
                light: DesignSystem.colors().lightActionTextDisabled
            )
        }
    }
    static var inactive: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkInactive,
                light: DesignSystem.colors().lightInactive
            )
        }
    }
    static var header: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkHeader,
                light: DesignSystem.colors().lightHeader
            )
        }
    }
    static var success: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkSuccess,
                light: DesignSystem.colors().lightSuccess
            )
        }
    }
    static var inactiveToggle: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkInactiveToggle,
                light: DesignSystem.colors().lightInactiveToggle
            )
        }
    }
    static var buttonPrimary: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkButton,
                light: DesignSystem.colors().lightButton
            )
        }
    }
    static var buttonActive: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkButtonActive,
                light: DesignSystem.colors().lightButtonActive
            )
        }
    }
    static var buttonInactive: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkButtonInactive,
                light: DesignSystem.colors().lightButtonInactive
            )
        }
    }
    static var error: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkError,
                light: DesignSystem.colors().lightError
            )
        }
    }
    static var warning: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkWarning,
                light: DesignSystem.colors().lightWarning
            )
        }
    }
    static var divider: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkDivider,
                light: DesignSystem.colors().lightDivider
            )
        }
    }
	static var onAction: Color {
		get {
			createColor(
				dark: DesignSystem.colors().darkOnAction,
				light: DesignSystem.colors().lightOnAction
			)
		}
	}
    
    static func createColor(dark:shared.ColorResource, light:shared.ColorResource) -> Color {
        return Color(
            UIColor { traits in
                traits.userInterfaceStyle == .dark ? dark.getUIColor() : light.getUIColor()
            }
        )
    }
    static var chartBlue: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkChartBlue,
                light: DesignSystem.colors().lightChartBlue
            )
        }
    }
    static var chartOrange: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkChartOrange,
                light: DesignSystem.colors().lightChartOrange
            )
        }
    }
    static var chartPurple: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkChartPurple,
                light: DesignSystem.colors().lightChartPurple
            )
        }
    }
    static var chartTeal: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkChartTeal,
                light: DesignSystem.colors().lightChartTeal
            )
        }
    }
    static var chartPink: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkChartPink,
                light: DesignSystem.colors().lightChartPink
            )
        }
    }
    static var chartGray: Color {
        get {
            createColor(
                dark: DesignSystem.colors().darkChartGray,
                light: DesignSystem.colors().lightChartGray
            )
        }
    }
}
