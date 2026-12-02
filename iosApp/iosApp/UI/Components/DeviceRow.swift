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
        HStack(spacing: AppTheme.Spacing.md) {
            Image(systemName: model.kind.iconName)
                .font(.title3)
                .foregroundStyle(model.kind.tint)
                .frame(width: 40, height: 40)
                .background(model.kind.tint.opacity(0.15), in: Circle())
                .accessibilityHidden(true)

            VStack(alignment: .leading, spacing: AppTheme.Spacing.xs) {
                Text(model.name)
                    .font(AppTheme.Typography.title)
                    .lineLimit(1)
                Text(model.subtitle)
                    .font(AppTheme.Typography.subtitle)
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
            }
            .accessibilityElement(children: .combine)

            Spacer(minLength: AppTheme.Spacing.sm)

            Button(action: onToggleFavorite) {
                Image(systemName: model.isFavorite ? "star.fill" : "star")
                    .foregroundStyle(model.isFavorite ? AppTheme.Palette.favorite : .secondary)
                    .frame(width: 44, height: 44)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel(model.isFavorite ? "Remover dos favoritos" : "Adicionar aos favoritos")
        }
        .padding(.vertical, AppTheme.Spacing.xs)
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
