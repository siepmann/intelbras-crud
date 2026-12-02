import SwiftUI

/// Aviso flutuante no rodapé; some sozinho depois de alguns segundos.
struct FeedbackToast: View {
    let message: FeedbackMessage

    var body: some View {
        Text(message.text)
            .font(.app(14, .semibold))
            .foregroundStyle(.white)
            .multilineTextAlignment(.center)
            .padding(.horizontal, AppSpacing.lg)
            .padding(.vertical, AppSpacing.md)
            .background(message.style == .error ? AppColor.error : AppColor.surfaceDark, in: Capsule())
            .padding(.horizontal, AppSpacing.lg)
            .padding(.bottom, AppSpacing.xl)
            .accessibilityElement(children: .combine)
    }
}

private struct FeedbackOverlay: ViewModifier {
    @ObservedObject var center: FeedbackCenter

    func body(content: Content) -> some View {
        content
            .overlay(alignment: .bottom) {
                if let message = center.current {
                    FeedbackToast(message: message)
                        .transition(.move(edge: .bottom).combined(with: .opacity))
                        .task(id: message.id) {
                            try? await Task.sleep(for: .seconds(message.style == .error ? 4 : 2.5))
                            if !Task.isCancelled { center.dismiss(message) }
                        }
                }
            }
            .animation(.easeInOut(duration: 0.25), value: center.current)
    }
}

extension View {
    func feedbackOverlay(_ center: FeedbackCenter) -> some View {
        modifier(FeedbackOverlay(center: center))
    }
}
