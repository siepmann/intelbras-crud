import SwiftUI

struct DeviceDetailsView: View {
    @ObservedObject var viewModel: DeviceDetailsViewModel

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            header
            content
        }
        .foregroundStyle(AppColor.textPrimary)
        .padding(.horizontal, AppSpacing.lg)
        .background(AppColor.background.ignoresSafeArea())
        .toolbar(.hidden, for: .navigationBar)
        .task { await viewModel.observe() }
    }

    private var header: some View {
        HStack(spacing: AppSpacing.md) {
            Button(action: viewModel.back) {
                Image(systemName: "arrow.left")
                    .font(.system(size: 20, weight: .regular))
                    .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
            }
            .accessibilityLabel(Text(Strings.Common.back))

            Text(Strings.Details.title)
                .font(.app(20, .semibold))
                .accessibilityAddTraits(.isHeader)
        }
        .padding(.top, AppSpacing.sm)
    }

    @ViewBuilder
    private var content: some View {
        switch viewModel.state {
        case .loading:
            StatusView(kind: .loading)
        case .notFound:
            StatusView(kind: .empty(message: Strings.Common.notFound.string))
        case .content(let model):
            ScrollView {
                VStack(spacing: AppSpacing.md) {
                    summary(model)
                    details(model.rows)
                }
                .padding(.vertical, AppSpacing.lg)
            }
        }
    }

    private func summary(_ model: DeviceDetailsModel) -> some View {
        AppCard {
            HStack(spacing: AppSpacing.md) {
                DeviceTypeIcon(kind: model.kind)
                VStack(alignment: .leading, spacing: 2) {
                    Text(model.name).font(.app(18, .semibold))
                    Text(Strings.Details.active).font(.app(14))
                }
                Spacer()
            }
            .padding(AppSpacing.lg)
        }
    }

    private func details(_ rows: [DeviceDetailRow]) -> some View {
        AppCard {
            VStack(spacing: AppSpacing.sm) {
                ForEach(rows) { row in
                    HStack(spacing: AppSpacing.sm) {
                        Text(row.label)
                        Spacer()
                        Text(row.value)
                        if row.isCopyable {
                            Button { viewModel.copyValue(of: row) } label: {
                                Image("ic_copy")
                                    .frame(width: AppSize.icon, height: AppSize.icon)
                            }
                            .accessibilityLabel(Text(Strings.Details.copy(row.label)))
                        }
                    }
                    .font(.app(16))
                    .frame(minHeight: AppSize.icon)
                }
            }
            .padding(AppSpacing.lg)
        }
    }
}

#Preview("DeviceDetailsView") {
    DeviceDetailsView(viewModel: DeviceDetailsViewModel(id: "1", service: SharedDeviceDetailsService()))
}
