import ComposeApp
import KakaoSDKCommon
import SwiftUI

@main
struct iOSApp: App {
    init() {
        KakaoSDK.initSDK(appKey: AppConfig.shared.KAKAO_DEBUG_APPKEY)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    DeepLinkInbox.shared.receive(url: url.absoluteString)
                }
        }
    }
}