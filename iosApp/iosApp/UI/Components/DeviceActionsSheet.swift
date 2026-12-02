import SwiftUI

enum DeviceAction: Equatable {
    case info
    case edit
    case retrySync
    case discardChanges
    case toggleFavorite
    case delete
}

extension DeviceAction {
    /// Reenviar e descartar só fazem sentido para quem falhou ao sincronizar.
    static func available(for device: DeviceRowModel) -> [DeviceAction] {
        let sync: [DeviceAction] = device.syncState == .failed ? [.retrySync, .discardChanges] : []
        return [.info, .edit] + sync + [.toggleFavorite, .delete]
    }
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

            ForEach(DeviceAction.available(for: device), id: \.self) { action in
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
                icon(for: action)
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

    private func title(for action: DeviceAction) -> LocalizedStringResource {
        switch action {
        case .info: return Strings.Action.info
        case .edit: return Strings.Action.edit
        case .retrySync: return Strings.Action.retrySync
        case .discardChanges: return Strings.Action.discardChanges
        case .toggleFavorite: return device.isFavorite ? Strings.Action.unfavorite : Strings.Action.favorite
        case .delete: return Strings.Action.delete
        }
    }

    private func icon(for action: DeviceAction) -> Image {
        switch action {
        case .info: return Image("ic_info")
        case .edit: return Image("ic_edit")
        case .retrySync: return Image(systemName: "arrow.clockwise")
        case .discardChanges: return Image(systemName: "arrow.uturn.backward")
        case .toggleFavorite: return Image(device.isFavorite ? "ic_unbookmark" : "ic_bookmark")
        case .delete: return Image("ic_delete")
        }
    }
}

#Preview("DeviceActionsSheet") {
    DeviceActionsSheet(
        device: DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABB", kind: .alarm, isFavorite: false),
        onSelect: { _ in }
    )
}
