import SwiftUI

/// Campo de formulário com o título como rótulo flutuante (dentro do campo vazio e sobre a borda quando preenchido/focado), mensagem de erro e, opcionalmente, botão de mostrar/ocultar o texto.
struct AppTextField: View {
    let title: LocalizedStringResource
    @Binding var text: String
    var error: String?
    var isSecure = false
    @Binding var isRevealed: Bool
    var keyboard: UIKeyboardType = .default
    var autocapitalization: TextInputAutocapitalization = .sentences
    @FocusState private var isFocused: Bool

    init(
        title: LocalizedStringResource,
        text: Binding<String>,
        error: String? = nil,
        isSecure: Bool = false,
        isRevealed: Binding<Bool> = .constant(true),
        keyboard: UIKeyboardType = .default,
        autocapitalization: TextInputAutocapitalization = .sentences
    ) {
        self.title = title
        self._text = text
        self.error = error
        self.isSecure = isSecure
        self._isRevealed = isRevealed
        self.keyboard = keyboard
        self.autocapitalization = autocapitalization
    }

    var body: some View {
        VStack(alignment: .leading, spacing: AppSpacing.xs) {
            HStack(spacing: AppSpacing.sm) {
                input
                if isSecure {
                    Button { isRevealed.toggle() } label: {
                        revealIcon
                            .foregroundStyle(AppColor.textSecondary)
                            .frame(width: AppSize.minTouchTarget, height: AppSize.minTouchTarget)
                    }
                    .accessibilityLabel(Text(isRevealed ? Strings.Form.hidePassword : Strings.Form.showPassword))
                }
            }
            .padding(.leading, AppSpacing.lg)
            .padding(.trailing, isSecure ? AppSpacing.xs : AppSpacing.lg)
            .frame(minHeight: 56)
            .background(AppColor.background, in: RoundedRectangle(cornerRadius: AppRadius.card))
            .overlay(
                RoundedRectangle(cornerRadius: AppRadius.card)
                    .stroke(error == nil ? AppColor.borderField : AppColor.error, lineWidth: 1)
            )
            .overlay(alignment: .topLeading) { floatingLabel }

            if let error {
                Text(error)
                    .font(.app(12))
                    .foregroundStyle(AppColor.error)
            }
        }
        .foregroundStyle(AppColor.textPrimary)
    }

    @ViewBuilder
    private var revealIcon: some View {
        if isRevealed {
            Image(systemName: "eye")
        } else {
            Image("ic_visibility_off")
        }
    }

    private var isFloating: Bool { isFocused || !text.isEmpty }

    private var floatingLabel: some View {
        Text(title)
            .font(.app(isFloating ? 12 : 16))
            .foregroundStyle(error == nil ? AppColor.textSecondary : AppColor.error)
            .padding(.horizontal, isFloating ? AppSpacing.xs : 0)
            .background(isFloating ? AppColor.background : .clear)
            .padding(.leading, isFloating ? AppSpacing.md : AppSpacing.lg)
            .offset(y: isFloating ? -8 : 17)
            .allowsHitTesting(false)
            .animation(.easeOut(duration: 0.15), value: isFloating)
    }

    @ViewBuilder
    private var input: some View {
        if isSecure && !isRevealed {
            SecureField("", text: $text)
                .focused($isFocused)
                .font(.app(16))
                .keyboardType(keyboard)
        } else {
            TextField("", text: $text)
                .focused($isFocused)
                .font(.app(16))
                .keyboardType(keyboard)
                .textInputAutocapitalization(autocapitalization)
                .autocorrectionDisabled()
        }
    }
}

#Preview("AppTextField") {
    VStack {
        AppTextField(title: "Nome", text: .constant("Central Sala"))
        AppTextField(title: "Senha", text: .constant(""), error: "A senha deve ter 4 ou 6 dígitos", isSecure: true)
    }
    .padding()
}
