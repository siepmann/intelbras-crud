import SwiftUI

struct DeviceRowModel: Identifiable, Equatable {
    let id: String
    let name: String
    let subtitle: String
    let kind: DeviceKind
    let isFavorite: Bool
}

/// Quadrado com borda que abre a linha, com o ícone do tipo do dispositivo.
struct DeviceTypeIcon: View {
    let kind: DeviceKind

    var body: some View {
        Image(kind.iconName)
            .frame(width: AppSize.icon, height: AppSize.icon)
            .foregroundStyle(AppColor.textPrimary)
            .frame(width: AppSize.deviceIcon, height: AppSize.deviceIcon)
            .background(AppColor.background, in: RoundedRectangle(cornerRadius: AppRadius.card))
            .overlay(RoundedRectangle(cornerRadius: AppRadius.card).stroke(AppColor.surfaceStrong, lineWidth: 1))
            .accessibilityLabel(kind.title)
    }
}

struct DeviceRow: View {
    let model: DeviceRowModel
    let onOpen: () -> Void
    let onToggleFavorite: () -> Void
    let onMore: () -> Void

    var body: some View {
        HStack(spacing: AppSpacing.md) {
            DeviceTypeIcon(kind: model.kind)

            VStack(alignment: .leading, spacing: 2) {
                Text(model.name)
                    .font(.app(16, .semibold))
                Text(model.subtitle)
                    .font(.app(14))
            }
            .foregroundStyle(AppColor.textPrimary)
            .lineLimit(1)
            .frame(maxWidth: .infinity, alignment: .leading)

            Button(action: onToggleFavorite) {
                Image(systemName: model.isFavorite ? "star.fill" : "star")
                    .foregroundStyle(model.isFavorite ? AppColor.primary : AppColor.textSecondary)
                    .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
            }
            .accessibilityLabel(model.isFavorite ? "Remover \(model.name) dos favoritos" : "Favoritar \(model.name)")

            Button(action: onMore) {
                Image("ic_more_vertical")
                    .foregroundStyle(AppColor.textPrimary)
                    .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
            }
            .accessibilityLabel("Mais ações de \(model.name)")
        }
        .padding(.leading, AppSpacing.lg)
        .padding(.trailing, AppSpacing.xs)
        .padding(.vertical, 10)
        .contentShape(Rectangle())
        .onTapGesture(perform: onOpen)
    }
}

/// Todos os dispositivos dentro de um único cartão, separados por divisores.
struct DeviceListCard: View {
    let devices: [DeviceRowModel]
    let onOpen: (DeviceRowModel) -> Void
    let onToggleFavorite: (DeviceRowModel) -> Void
    let onMore: (DeviceRowModel) -> Void

    var body: some View {
        AppCard {
            VStack(spacing: 0) {
                ForEach(Array(devices.enumerated()), id: \.element.id) { index, device in
                    if index > 0 {
                        Rectangle()
                            .fill(AppColor.surfaceStrong)
                            .frame(height: 1)
                            .padding(.horizontal, AppSpacing.lg)
                    }
                    DeviceRow(
                        model: device,
                        onOpen: { onOpen(device) },
                        onToggleFavorite: { onToggleFavorite(device) },
                        onMore: { onMore(device) }
                    )
                }
            }
        }
    }
}

#Preview("DeviceListCard") {
    DeviceListCard(
        devices: [
            DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: true),
            DeviceRowModel(id: "2", name: "Câmera Garagem", subtitle: "SN-998", kind: .video, isFavorite: false)
        ],
        onOpen: { _ in },
        onToggleFavorite: { _ in },
        onMore: { _ in }
    )
    .padding()
}
