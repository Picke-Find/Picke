import ComposeApp
import KakaoSDKShare
import KakaoSDKTemplate
import SwiftUI
import UIKit

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(kakaoShareBridge: KakaoShareBridgeImpl())
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}

final class KakaoShareBridgeImpl: NSObject, KakaoShareBridge {
    func shareFeed(
        title: String,
        description: String,
        imageUrl: String,
        linkUrl: String,
        buttonTitle: String,
        onComplete: @escaping (KotlinBoolean) -> Void
    ) {
        let complete: (Bool) -> Void = { isShared in
            DispatchQueue.main.async { onComplete(KotlinBoolean(bool: isShared)) }
        }
        guard let imageURL = URL(string: imageUrl), let shareURL = URL(string: linkUrl) else {
            complete(false)
            return
        }

        let link = Link(webUrl: shareURL, mobileWebUrl: shareURL)
        let template = FeedTemplate(
            content: Content(
                title: title,
                imageUrl: imageURL,
                description: description,
                link: link
            ),
            buttons: [Button(title: buttonTitle, link: link)]
        )
        ShareApi.shared.shareDefault(templatable: template) { sharingResult, _ in
            guard let sharingURL = sharingResult?.url else {
                complete(false)
                return
            }
            UIApplication.shared.open(sharingURL) { isOpened in complete(isOpened) }
        }
    }
}