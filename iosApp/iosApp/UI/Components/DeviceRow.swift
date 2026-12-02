import SwiftUI

struct DeviceRowModel: Identifiable, Equatable {
    let id: String
    let name: String
    let subtitle: String
    let kind: DeviceKind
    let isFavorite: Bool
}

struct DeviceRow: View {
    let model: DeviceRowModel
    let onToggleFavorite: () -> Void

    var body: some View {
        HStack(spacing: AppSpacing.md) {
            Image(systemName: model.kind.iconName)
                .font(AppFont.icon)
                .foregroundStyle(model.kind.tint)
                .frame(width: AppSize.deviceIcon, height: AppSize.deviceIcon)
                .background(AppColor.primarySoft, in: Circle())
                .accessibilityHidden(true)

            VStack(alignment: .leading, spacing: AppSpacing.xs) {
                Text(model.name)
                    .font(AppFont.title)
                    .foregroundStyle(AppColor.textPrimary)
                    .lineLimit(1)
                Text(model.subtitle)
                    .font(AppFont.subtitle)
                    .foregroundStyle(AppColor.textSecondary)
                    .lineLimit(1)
            }
            .accessibilityElement(children: .combine)

            Spacer(minLength: AppSpacing.sm)

            Button(action: onToggleFavorite) {
                Image(systemName: model.isFavorite ? "star.fill" : "star")
                    .foregroundStyle(model.isFavorite ? AppColor.primary : AppColor.textSecondary)
                    .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel(model.isFavorite ? "Remover dos favoritos" : "Adicionar aos favoritos")
        }
        .padding(.vertical, AppSpacing.xs)
    }
}

#Preview("DeviceRow") {
    VStack {
        DeviceRow(
            model: DeviceRowModel(
                id: "1", name: "Central Sala", subtitle: "AA:BB:CC:DD:EE:FF", kind: .alarm, isFavorite: true
            ),
            onToggleFavorite: {}
        )
        DeviceRow(
            model: DeviceRowModel(id: "2", name: "Câmera Garagem", subtitle: "SN-998", kind: .video, isFavorite: false),
            onToggleFavorite: {}
        )
    }
    .padding()
}
