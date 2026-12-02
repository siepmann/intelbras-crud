import SwiftUI

enum DeviceFilterOption: CaseIterable, Identifiable {
    case all
    case favorites
    case video
    case alarm

    var id: Self { self }

    var title: String {
        switch self {
        case .all: return "Todos"
        case .favorites: return "Favoritos"
        case .video: return "Câmeras"
        case .alarm: return "Alarmes"
        }
    }
}

struct FilterChips: View {
    @Binding var selection: DeviceFilterOption

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: AppSpacing.sm) {
                ForEach(DeviceFilterOption.allCases) { option in
                    chip(for: option)
                }
            }
        }
    }

    private func chip(for option: DeviceFilterOption) -> some View {
        let isSelected = option == selection
        return Button {
            selection = option
        } label: {
            Text(option.title)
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

#Preview("FilterChips") {
    FilterChips(selection: .constant(.favorites))
        .padding()
}
