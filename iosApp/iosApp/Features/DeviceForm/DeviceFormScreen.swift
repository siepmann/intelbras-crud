import SwiftUI

/// Mantém o ViewModel vivo enquanto a rota está na pilha, mesmo se o coordinator reavaliar o destino.
struct DeviceFormScreen: View {
    @StateObject private var viewModel: DeviceFormViewModel

    init(viewModel: @autoclosure @escaping () -> DeviceFormViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel())
    }

    var body: some View {
        DeviceFormView(viewModel: viewModel)
            .task { await viewModel.load() }
    }
}
