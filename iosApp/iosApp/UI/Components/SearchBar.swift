import SwiftUI

struct SearchBar: View {
    @Binding var text: String
    var placeholder: LocalizedStringKey = "Buscar dispositivos"

    var body: some View {
        HStack(spacing: AppSpacing.sm) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(AppColor.textSecondary)
                .accessibilityHidden(true)

            TextField(placeholder, text: $text)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .submitLabel(.search)

            if !text.isEmpty {
                Button {
                    text = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(AppColor.textSecondary)
                        .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Limpar busca")
            }
        }
        .padding(.horizontal, AppSpacing.md)
        .frame(minHeight: AppSize.minTouchTarget)
        .background(AppColor.surfaceStrong, in: RoundedRectangle(cornerRadius: AppRadius.field))
    }
}

#Preview("SearchBar") {
    VStack {
        SearchBar(text: .constant(""))
        SearchBar(text: .constant("sala"))
    }
    .padding()
}
