import SwiftUI
import shared

struct BlockedTimeNotice: View {

    let notice: BlockedTimeNoticePresentation

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(alignment: .top, spacing: 10) {
                Image(systemName: "calendar.badge.exclamationmark")
                    .font(.body)
                    .foregroundStyle(AppColors.error)
                NoticeLines(title: notice.title.localized(), details: notice.hint.localized())
            }
            Button {
                _ = notice.onClick()
            } label: {
                HStack(spacing: 12) {
                    NoticeLines(title: notice.appointment.localized(), details: notice.services)
                    Image(systemName: "chevron.right")
                        .font(.subheadline)
                        .bold()
                        .foregroundStyle(.tertiary)
                }
                .padding(.leading, 12)
                .padding(.trailing, 24)
                .padding(.vertical, 8)
                .frame(minHeight: 44)
                .background(RoundedRectangle(cornerRadius: 8).fill(AppColors.elevated))
                .contentShape(RoundedRectangle(cornerRadius: 8))
            }
            .buttonStyle(.plain)
        }
        .padding(12)
        .background(RoundedRectangle(cornerRadius: 16).fill(AppColors.error.opacity(0.12)))
    }
}

private struct NoticeLines: View {

    let title: String
    let details: String

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.subheadline)
                .fontWeight(.medium)
                .foregroundStyle(AppColors.primary)
            Text(details)
                .font(.footnote)
                .foregroundStyle(AppColors.secondary)
        }
        .multilineTextAlignment(.leading)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
