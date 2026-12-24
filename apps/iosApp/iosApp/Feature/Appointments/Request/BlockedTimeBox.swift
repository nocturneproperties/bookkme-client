import SwiftUI
import shared

struct BlockedTimeBox: View {

    let blockedTime: BlockedTimePresentation

    var body: some View {
        Button {
            _ = blockedTime.onClick()
        } label: {
            HStack(spacing: 10) {
                Image(systemName: "calendar.badge.exclamationmark")
                    .font(.body)
                    .foregroundStyle(AppColors.error)
                VStack(alignment: .leading, spacing: 2) {
                    Text(blockedTime.title.localized())
                        .font(.subheadline)
                        .fontWeight(.medium)
                        .foregroundStyle(AppColors.primary)
                    Text(blockedTime.details.localized())
                        .font(.footnote)
                        .foregroundStyle(AppColors.secondary)
                }
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
                Image(systemName: "chevron.right")
                    .font(.subheadline)
                    .bold()
                    .foregroundStyle(.tertiary)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(RoundedRectangle(cornerRadius: 16).fill(AppColors.error.opacity(0.12)))
            .contentShape(RoundedRectangle(cornerRadius: 16))
        }
        .buttonStyle(.plain)
    }
}
