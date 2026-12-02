import SwiftUI

/// Mantém o ViewModel vivo enquanto a rota está na pilha, mesmo se o coordinator reavaliar o destino.
struct DeviceDetailsScreen: View {
    @StateObject private var viewModel: DeviceDetailsViewModel

    init(viewModel: @autoclosure @escaping () -> DeviceDetailsViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel())
    }

    var body: some View {
        DeviceDetailsView(viewModel: viewModel)
    }
}
