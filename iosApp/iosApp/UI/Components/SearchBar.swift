import SwiftUI

struct SearchBar: View {
    @Binding var text: String
    var isFocused: FocusState<Bool>.Binding?

    var body: some View {
        HStack(spacing: AppSpacing.md) {
            Image("ic_search")
                .foregroundStyle(AppColor.textPrimary)
                .accessibilityHidden(true)

            field

            if !text.isEmpty {
                Button {
                    text = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(AppColor.textPrimary)
                        .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
                }
                .accessibilityLabel(Text(Strings.Dashboard.clearSearch))
            }
        }
        .padding(.leading, AppSpacing.lg)
        .padding(.trailing, text.isEmpty ? AppSpacing.lg : 0)
        .frame(minHeight: AppSize.field)
        .background(AppColor.surface, in: Capsule())
        .overlay(Capsule().stroke(AppColor.surfaceStrong, lineWidth: 1))
    }

    @ViewBuilder
    private var field: some View {
        let prompt = Text(Strings.Dashboard.search).foregroundColor(AppColor.textSecondary)
        let textField = TextField("", text: $text, prompt: prompt)
            .font(.app(14))
            .foregroundStyle(AppColor.textPrimary)
            .tint(AppColor.primary)
            .autocorrectionDisabled()
            .submitLabel(.search)
        if let isFocused {
            textField.focused(isFocused)
        } else {
            textField
        }
    }
}

#Preview("SearchBar") {
    VStack {
        SearchBar(text: .constant(""))
        SearchBar(text: .constant("sala"))
    }
    .padding()
}
