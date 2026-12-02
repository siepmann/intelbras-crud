import SwiftUI

struct DeviceRowModel: Identifiable, Equatable {
    let id: String
    let name: String
    let subtitle: String
    let kind: DeviceKind
    let isFavorite: Bool
    var syncState: DeviceSyncState = .synced
}

/// Situação do dispositivo em relação ao servidor; só `pending` e `failed` mostram selo.
enum DeviceSyncState: Equatable {
    case synced
    case pending
    case failed
}

/// Selo "Pendente" (aguardando conexão) ou "Falhou" (o servidor recusou o envio).
struct SyncBadge: View {
    let state: DeviceSyncState

    var body: some View {
        if let title {
            Text(title)
                .font(.app(12, .semibold))
                .foregroundStyle(isFailed ? AppColor.error : AppColor.textPrimary)
                .padding(.horizontal, AppSpacing.sm)
                .padding(.vertical, 2)
                .background(isFailed ? AppColor.error.opacity(0.1) : AppColor.surfaceStrong, in: Capsule())
                .fixedSize()
        }
    }

    private var isFailed: Bool { state == .failed }

    private var title: LocalizedStringResource? {
        switch state {
        case .synced: return nil
        case .pending: return Strings.Sync.pending
        case .failed: return Strings.Sync.failed
        }
    }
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
            .accessibilityLabel(Text(kind.title))
    }
}

struct DeviceRow: View {
    let model: DeviceRowModel
    let onOpen: () -> Void
    let onMore: () -> Void

    var body: some View {
        HStack(spacing: AppSpacing.md) {
            DeviceTypeIcon(kind: model.kind)

            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: AppSpacing.sm) {
                    Text(model.name)
                        .font(.app(16, .semibold))
                    SyncBadge(state: model.syncState)
                }
                Text(model.subtitle)
                    .font(.app(14))
            }
            .foregroundStyle(AppColor.textPrimary)
            .lineLimit(1)
            .frame(maxWidth: .infinity, alignment: .leading)

            Button(action: onMore) {
                Image("ic_more_vertical")
                    .foregroundStyle(AppColor.textPrimary)
                    .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
            }
            .accessibilityLabel(Text(Strings.Dashboard.moreActions(for: model.name)))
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
        onMore: { _ in }
    )
    .padding()
}
