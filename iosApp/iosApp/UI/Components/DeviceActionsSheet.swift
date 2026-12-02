import SwiftUI

enum DeviceAction: Equatable, CaseIterable {
    case info
    case edit
    case delete
    case toggleFavorite
}

/// Bottom sheet com as ações de um dispositivo.
struct DeviceActionsSheet: View {
    let device: DeviceRowModel
    let onSelect: (DeviceAction) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(device.name)
                .font(.app(18, .semibold))
                .lineLimit(1)
                .padding(.horizontal, AppSpacing.lg)
                .padding(.vertical, AppSpacing.md)
                .accessibilityAddTraits(.isHeader)

            ForEach(DeviceAction.allCases, id: \.self) { action in
                Button { onSelect(action) } label: {
                    HStack(spacing: AppSpacing.md) {
                        Image(icon(for: action))
                            .frame(width: AppSize.icon, height: AppSize.icon)
                        Text(title(for: action))
                            .font(.app(16))
                        Spacer()
                    }
                    .padding(.horizontal, AppSpacing.lg)
                    .frame(minHeight: AppSize.field)
                    .contentShape(Rectangle())
                }
                .foregroundStyle(action == .delete ? AppColor.error : AppColor.textPrimary)
            }
        }
        .padding(.top, AppSpacing.sm)
        .padding(.bottom, AppSpacing.lg)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AppColor.background)
    }

    private func title(for action: DeviceAction) -> String {
        switch action {
        case .info: return "Informações"
        case .edit: return "Editar"
        case .delete: return "Excluir"
        case .toggleFavorite: return device.isFavorite ? "Remover dos favoritos" : "Favoritar"
        }
    }

    private func icon(for action: DeviceAction) -> String {
        switch action {
        case .info: return "ic_info"
        case .edit: return "ic_edit"
        case .delete: return "ic_delete"
        case .toggleFavorite: return device.isFavorite ? "ic_unbookmark" : "ic_bookmark"
        }
    }
}

#Preview("DeviceActionsSheet") {
    DeviceActionsSheet(
        device: DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABB", kind: .alarm, isFavorite: false),
        onSelect: { _ in }
    )
}
