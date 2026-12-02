import SwiftUI

struct DeviceFormView: View {
    @ObservedObject var viewModel: DeviceFormViewModel

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(alignment: .leading, spacing: AppSpacing.lg) {
                    kindPicker
                    fields
                    if let error = viewModel.submitError {
                        Text(error)
                            .font(.app(14))
                            .foregroundStyle(AppColor.error)
                    }
                }
                .padding(.vertical, AppSpacing.lg)
            }
            .scrollDismissesKeyboard(.interactively)

            saveButton
        }
        .foregroundStyle(AppColor.textPrimary)
        .padding(.horizontal, AppSpacing.lg)
        .background(AppColor.background.ignoresSafeArea())
        .navigationTitle("Adicionar dispositivo")
        .navigationBarTitleDisplayMode(.inline)
    }

    private var kindPicker: some View {
        HStack(spacing: AppSpacing.sm) {
            ForEach([DeviceKind.alarm, .video], id: \.self) { kind in
                let isSelected = viewModel.input.kind == kind
                Button { viewModel.input.kind = kind } label: {
                    Text(kind.title)
                        .font(.app(14))
                        .padding(.horizontal, 14)
                        .frame(minHeight: AppSize.chip)
                        .foregroundStyle(isSelected ? AppColor.primary : AppColor.textPrimary)
                        .background(isSelected ? AppColor.primarySoft : AppColor.surfaceStrong, in: Capsule())
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(isSelected ? .isSelected : [])
            }
        }
    }

    @ViewBuilder
    private var fields: some View {
        AppTextField(title: "Nome", text: $viewModel.input.name, error: viewModel.errorMessage(for: .name))
        switch viewModel.input.kind {
        case .alarm:
            AppTextField(
                title: "Endereço MAC",
                text: $viewModel.input.macAddress,
                error: viewModel.errorMessage(for: .macAddress),
                keyboard: .asciiCapable,
                autocapitalization: .characters
            )
            AppTextField(
                title: "Senha",
                text: $viewModel.input.password,
                error: viewModel.errorMessage(for: .password),
                isSecure: true,
                isRevealed: $viewModel.isPasswordVisible,
                keyboard: .numberPad
            )
        case .video:
            AppTextField(
                title: "Número de série",
                text: $viewModel.input.serial,
                error: viewModel.errorMessage(for: .serial),
                autocapitalization: .characters
            )
            AppTextField(
                title: "Usuário",
                text: $viewModel.input.username,
                error: viewModel.errorMessage(for: .username),
                autocapitalization: .never
            )
            AppTextField(
                title: "Senha",
                text: $viewModel.input.password,
                error: viewModel.errorMessage(for: .password),
                isSecure: true,
                isRevealed: $viewModel.isPasswordVisible
            )
        }
    }

    private var saveButton: some View {
        Button { Task { await viewModel.submit() } } label: {
            Group {
                if viewModel.isSaving {
                    ProgressView().tint(AppColor.textOnDark)
                } else {
                    Text("Salvar").font(.app(16, .semibold))
                }
            }
            .foregroundStyle(AppColor.textOnDark)
            .frame(maxWidth: .infinity, minHeight: AppSize.field)
            .background(AppColor.primary, in: Capsule())
        }
        .disabled(viewModel.isSaving)
        .padding(.vertical, AppSpacing.lg)
    }
}

#Preview("DeviceFormView") {
    NavigationStack {
        DeviceFormView(viewModel: DeviceFormViewModel(service: SharedDeviceFormService()))
    }
}
