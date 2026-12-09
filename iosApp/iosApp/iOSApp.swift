import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() {
        // Starts Koin (initKoin function in shared/.../di/Koin.kt).
        // Swift does not support Kotlin default parameters, so nil is passed explicitly.
        KoinKt.doInitKoin(configuration: nil)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
