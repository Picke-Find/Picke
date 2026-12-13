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
    func uploadImage(imageData: Data, onComplete: @escaping (String?) -> Void) {
        guard let image = UIImage(data: imageData) else {
            onComplete(nil)
            return
        }

        ShareApi.shared.imageUpload(image: image) { imageUploadResult, _ in
            let imageUrl = imageUploadResult?.infos.original.url.absoluteString
            DispatchQueue.main.async { onComplete(imageUrl) }
        }
    }

    func shareFeed(
        title: String,
        description: String,
        imageUrl: String,
        linkUrl: String,
        executionParams: [String: String],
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

        let link = Link(
            webUrl: shareURL,
            mobileWebUrl: shareURL,
            androidExecutionParams: executionParams,
            iosExecutionParams: executionParams
        )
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

    func shareText(
        text: String,
        linkUrl: String,
        executionParams: [String: String],
        buttonTitle: String,
        onComplete: @escaping (KotlinBoolean) -> Void
    ) {
        let complete: (Bool) -> Void = { isShared in
            DispatchQueue.main.async { onComplete(KotlinBoolean(bool: isShared)) }
        }
        guard let shareURL = URL(string: linkUrl) else {
            complete(false)
            return
        }

        let link = Link(
            webUrl: shareURL,
            mobileWebUrl: shareURL,
            androidExecutionParams: executionParams,
            iosExecutionParams: executionParams
        )
        let template = TextTemplate(
            text: text,
            link: link,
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