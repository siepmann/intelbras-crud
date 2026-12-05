import SwiftUI

struct DeviceFormView: View {
    @ObservedObject var viewModel: DeviceFormViewModel

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            header

            ScrollView {
                VStack(alignment: .leading, spacing: AppSpacing.lg) {
                    if !viewModel.isEditing { kindPicker }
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
        }
        .foregroundStyle(AppColor.textPrimary)
        .padding(.horizontal, AppSpacing.lg)
        .background(AppColor.background.ignoresSafeArea())
        .toolbar(.hidden, for: .navigationBar)
    }

    private var header: some View {
        HStack(spacing: AppSpacing.md) {
            Button(action: viewModel.cancel) {
                Image("ic_close")
                    .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
            }
            .accessibilityLabel(Text(Strings.Common.close))

            Text(viewModel.title)
                .font(.app(20, .semibold))
                .accessibilityAddTraits(.isHeader)

            Spacer()

            Button { Task { await viewModel.submit() } } label: {
                if viewModel.isSaving {
                    ProgressView().tint(AppColor.primary)
                } else {
                    Text(Strings.Common.save).font(.app(16, .semibold))
                }
            }
            .foregroundStyle(AppColor.primary)
            .frame(minWidth: AppSize.minTouchTarget, minHeight: AppSize.minTouchTarget)
            .disabled(viewModel.isSaving)
        }
        .padding(.top, AppSpacing.sm)
    }

    private var kindPicker: some View {
        VStack(alignment: .leading, spacing: AppSpacing.sm) {
            Text(Strings.Form.deviceType)
                .font(.app(14, .semibold))

            HStack(spacing: 0) {
                segment(title: Strings.Kind.alarm, kind: .alarm)
                segment(title: Strings.Kind.videoType, kind: .video)
            }
            .padding(4)
            .background(AppColor.surfaceStrong, in: RoundedRectangle(cornerRadius: AppRadius.card))
        }
    }

    private func segment(title: LocalizedStringResource, kind: DeviceKind) -> some View {
        let isSelected = viewModel.input.kind == kind
        return Button { viewModel.input.kind = kind } label: {
            Text(title)
                .font(.app(14, .semibold))
                .foregroundStyle(isSelected ? AppColor.primary : AppColor.textPrimary)
                .frame(maxWidth: .infinity, minHeight: 40)
                .background(
                    isSelected ? AppColor.background : .clear,
                    in: RoundedRectangle(cornerRadius: AppRadius.card)
                )
                .contentShape(RoundedRectangle(cornerRadius: AppRadius.card))
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }

    @ViewBuilder
    private var fields: some View {
        AppTextField(title: Strings.Form.name, text: $viewModel.input.name, error: viewModel.errorMessage(for: .name))
        switch viewModel.input.kind {
        case .alarm:
            AppTextField(
                title: Strings.Form.macAddress,
                text: $viewModel.input.macAddress,
                error: viewModel.errorMessage(for: .macAddress),
                keyboard: .asciiCapable,
                autocapitalization: .characters
            )
            AppTextField(
                title: Strings.Form.password,
                text: $viewModel.input.password,
                error: viewModel.errorMessage(for: .password),
                isSecure: true,
                isRevealed: $viewModel.isPasswordVisible,
                keyboard: .numberPad
            )
        case .video:
            AppTextField(
                title: Strings.Form.serial,
                text: $viewModel.input.serial,
                error: viewModel.errorMessage(for: .serial),
                autocapitalization: .characters
            )
            AppTextField(
                title: Strings.Form.username,
                text: $viewModel.input.username,
                error: viewModel.errorMessage(for: .username),
                autocapitalization: .never
            )
            AppTextField(
                title: Strings.Form.password,
                text: $viewModel.input.password,
                error: viewModel.errorMessage(for: .password),
                isSecure: true,
                isRevealed: $viewModel.isPasswordVisible
            )
        }
    }
}

#Preview("DeviceFormView") {
    NavigationStack {
        DeviceFormView(viewModel: DeviceFormViewModel(service: SharedDeviceFormService()))
    }
}
