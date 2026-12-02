import SwiftUI

struct SearchBar: View {
    @Binding var text: String
    var placeholder: LocalizedStringKey = "Buscar dispositivos"

    var body: some View {
        HStack(spacing: AppTheme.Spacing.sm) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)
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
                        .foregroundStyle(.secondary)
                        .frame(width: 44, height: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Limpar busca")
            }
        }
        .padding(.horizontal, AppTheme.Spacing.md)
        .frame(minHeight: 44)
        .background(AppTheme.Palette.fieldBackground, in: RoundedRectangle(cornerRadius: AppTheme.Radius.field))
    }
}

#Preview("SearchBar") {
    VStack {
        SearchBar(text: .constant(""))
        SearchBar(text: .constant("sala"))
    }
    .padding()
}
