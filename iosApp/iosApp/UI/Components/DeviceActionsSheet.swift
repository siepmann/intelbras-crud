import SwiftUI

enum DeviceAction: Equatable, CaseIterable {
    case info
    case edit
    case toggleFavorite
    case delete
}

/// Bottom sheet com as ações de um dispositivo; o título é o tipo (Alarme ou Câmera).
struct DeviceActionsSheet: View {
    let device: DeviceRowModel
    let onSelect: (DeviceAction) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(device.kind.title)
                .font(.app(16, .semibold))
                .frame(maxWidth: .infinity)
                .padding(.top, AppSpacing.xl)
                .padding(.bottom, AppSpacing.xl)
                .accessibilityAddTraits(.isHeader)

            ForEach(DeviceAction.allCases, id: \.self) { action in
                if action == .delete {
                    Rectangle()
                        .fill(AppColor.surfaceStrong)
                        .frame(height: 1)
                        .padding(.horizontal, AppSpacing.lg)
                }
                row(for: action)
            }
        }
        .padding(.bottom, AppSpacing.xl)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AppColor.background)
    }

    private func row(for action: DeviceAction) -> some View {
        Button { onSelect(action) } label: {
            HStack(spacing: AppSpacing.lg) {
                Image(icon(for: action))
                    .frame(width: AppSize.icon, height: AppSize.icon)
                Text(title(for: action))
                    .font(.app(16))
                Spacer()
            }
            .padding(.horizontal, AppSpacing.xl)
            .frame(minHeight: 56)
            .contentShape(Rectangle())
        }
        .foregroundStyle(action == .delete ? AppColor.error : AppColor.textPrimary)
    }

    private func title(for action: DeviceAction) -> String {
        switch action {
        case .info: return "Informações"
        case .edit: return "Editar dispositivo"
        case .toggleFavorite: return device.isFavorite ? "Remover favorito" : "Marcar favorito"
        case .delete: return "Remover dispositivo"
        }
    }

    private func icon(for action: DeviceAction) -> String {
        switch action {
        case .info: return "ic_info"
        case .edit: return "ic_edit"
        case .toggleFavorite: return device.isFavorite ? "ic_unbookmark" : "ic_bookmark"
        case .delete: return "ic_delete"
        }
    }
}

#Preview("DeviceActionsSheet") {
    DeviceActionsSheet(
        device: DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABB", kind: .alarm, isFavorite: false),
        onSelect: { _ in }
    )
}
