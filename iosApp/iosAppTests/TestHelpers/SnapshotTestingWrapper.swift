import SnapshotTesting
import SwiftUI
import XCTest

extension XCTestCase {

    var snapshotTarget: String {
        ProcessInfo.processInfo.environment["SIMULATOR_MODEL_IDENTIFIER"]
            ?? ProcessInfo.processInfo.environment["TARGET_NAME"]
            ?? "unknown"
    }

    var snapshotPrecision: Float { 0.93 }

    /// Grava as imagens de referência quando `SNAPSHOT_RECORDING=true`; do contrário só grava as que faltam.
    private var snapshotRecordMode: SnapshotTestingConfiguration.Record {
        ProcessInfo.processInfo.environment["SNAPSHOT_RECORDING"] == "true" ? .all : .missing
    }

    func assertSnapshot<V: View>(
        matching view: V,
        size: CGSize,
        style: UIUserInterfaceStyle = .light,
        file: StaticString = #filePath,
        testName: String = #function,
        line: UInt = #line
    ) {
        let hostingController = UIHostingController(rootView: view)
        hostingController.overrideUserInterfaceStyle = style
        hostingController.view.frame = CGRect(origin: .zero, size: size)

        let fileUrl = URL(fileURLWithPath: "\(file)", isDirectory: false)
        let fileName = fileUrl.deletingPathExtension().lastPathComponent
        // Fica fora da pasta `iosAppTests` para não aparecer no navegador do Xcode.
        let directory = fileUrl.deletingLastPathComponent().path
            .replacingOccurrences(of: "/iosAppTests/", with: "/Snapshots/")
        let snapshotDirectory = "\(directory)/\(fileName)"

        withSnapshotTesting(record: snapshotRecordMode) {
            let failure = verifySnapshot(
                of: hostingController,
                as: .image(precision: snapshotPrecision, size: size),
                named: snapshotTarget,
                snapshotDirectory: snapshotDirectory,
                timeout: 2,
                file: file,
                testName: testName
            )
            if let message = failure {
                XCTFail(message, file: file, line: line)
            }
        }
    }
}
