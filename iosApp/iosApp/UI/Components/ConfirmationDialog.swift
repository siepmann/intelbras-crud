import SwiftUI

/// Diálogo de confirmação sobre fundo escurecido, com ação destrutiva e cancelar.
struct ConfirmationDialog: View {
    let title: LocalizedStringResource
    let message: LocalizedStringResource
    var confirmTitle = Strings.Common.confirm
    var cancelTitle = Strings.Common.cancel
    var isBusy = false
    let onConfirm: () -> Void
    let onCancel: () -> Void

    var body: some View {
        ZStack {
            Color.black.opacity(0.4)
                .ignoresSafeArea()
                .onTapGesture { if !isBusy { onCancel() } }

            VStack(alignment: .leading, spacing: AppSpacing.lg) {
                Text(title)
                    .font(.app(20, .semibold))
                    .accessibilityAddTraits(.isHeader)
                Text(message)
                    .font(.app(16))

                VStack(spacing: AppSpacing.md) {
                    Button(action: onConfirm) {
                        Group {
                            if isBusy {
                                ProgressView().tint(.white)
                            } else {
                                Text(confirmTitle).font(.app(16, .semibold))
                            }
                        }
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity, minHeight: AppSize.field)
                        .background(AppColor.error, in: Capsule())
                    }
                    .disabled(isBusy)

                    Button(action: onCancel) {
                        Text(cancelTitle)
                            .font(.app(16, .semibold))
                            .foregroundStyle(AppColor.textPrimary)
                            .frame(maxWidth: .infinity, minHeight: AppSize.field)
                            .overlay(Capsule().stroke(AppColor.borderButton, lineWidth: 1))
                    }
                    .disabled(isBusy)
                }
            }
            .foregroundStyle(AppColor.textPrimary)
            .padding(AppSpacing.xl)
            .background(AppColor.surface, in: RoundedRectangle(cornerRadius: 16))
            .padding(.horizontal, AppSpacing.xl)
        }
        .accessibilityAddTraits(.isModal)
    }
}

#Preview("ConfirmationDialog") {
    ConfirmationDialog(
        title: "Remover dispositivo?",
        message: "Você tem certeza que deseja remover este dispositivo?",
        onConfirm: {},
        onCancel: {}
    )
}
