//
//  EndCallSummaryView.swift
//  Conference_iOS
//
//  Màn hình tổng kết do app chủ tự làm, hiện sau khi SDK báo onEndConference.
//

import SwiftUI

struct EndCallSummaryInfo {
    let alias: String
    let isVideoCall: Bool
    let durationMs: Int
    /// Lý do SDK gửi kèm onEndConference (nil = người dùng tự rời).
    let reason: String?
}

struct EndCallSummaryView: View {
    let info: EndCallSummaryInfo
    let onClose: () -> Void

    var body: some View {
        VStack(spacing: 8) {
            Image(systemName: "phone.down.circle.fill")
                .font(.system(size: 64))
                .foregroundColor(.red)
                .padding(.bottom, 8)

            Text("Cuộc gọi đã kết thúc")
                .font(.largeTitle)
                .fontWeight(.bold)

            Text(Self.endReasonText(info.reason))
                .font(.body)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)

            Text(Self.formatCallDuration(info.durationMs))
                .font(.system(size: 56, weight: .bold).monospacedDigit())
                .padding(.top, 24)
            Text("Thời lượng")
                .font(.subheadline)
                .foregroundColor(.secondary)

            VStack(spacing: 6) {
                summaryRow(label: "Phòng", value: info.alias.isEmpty ? "-" : info.alias)
                summaryRow(label: "Loại cuộc gọi", value: info.isVideoCall ? "Gọi video" : "Gọi thoại")
            }
            .padding(.top, 16)

            Button(action: onClose) {
                Text("Đóng")
                    .frame(width: 140, height: 44)
                    .background(Color.blue)
                    .foregroundColor(.white)
                    .cornerRadius(22)
            }
            .padding(.top, 32)
        }
        .padding(32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color(.systemBackground).ignoresSafeArea())
    }

    private func summaryRow(label: String, value: String) -> some View {
        HStack(spacing: 4) {
            Text("\(label):")
                .foregroundColor(.secondary)
            Text(value)
                .fontWeight(.semibold)
        }
    }

    /// Lý do SDK gửi kèm onEndConference -> câu hiển thị cho người dùng.
    static func endReasonText(_ reason: String?) -> String {
        switch reason {
        case nil, ""?: return "Bạn đã rời cuộc gọi"
        case "HOST_END"?: return "Chủ phòng đã kết thúc cuộc gọi"
        case "KICKED"?: return "Bạn đã bị mời ra khỏi cuộc gọi"
        case "NETWORK"?: return "Cuộc gọi bị ngắt do mất kết nối mạng"
        case "MICROPHONE_PERMISSION_DENIED"?: return "Không vào được cuộc gọi vì chưa cấp quyền micro"
        case let other?: return "Cuộc gọi đã kết thúc (\(other))"
        }
    }

    /// 0 ms (bên kia chưa kết nối) -> "00:00"; dưới 1 giờ -> "mm:ss"; còn lại "h:mm:ss".
    static func formatCallDuration(_ durationMs: Int) -> String {
        let totalSeconds = max(durationMs / 1000, 0)
        let hours = totalSeconds / 3600
        let minutes = (totalSeconds % 3600) / 60
        let seconds = totalSeconds % 60
        if hours > 0 {
            return String(format: "%d:%02d:%02d", hours, minutes, seconds)
        }
        return String(format: "%02d:%02d", minutes, seconds)
    }
}
