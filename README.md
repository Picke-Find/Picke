# Picke

Picke(픽케)의 Compose Multiplatform 프로젝트입니다. Android·iOS·웹을 한 코드로 개발합니다.

- Kotlin 2.4.21, Compose Multiplatform 1.12.2, material3 1.9.0, Gradle 9.3.1, AGP 9.1.1
- 타깃: 웹(`wasmJs`), Android(compileSdk 37, minSdk 26), iOS(`iosArm64`, `iosSimulatorArm64`)

## 폴더 구조

```
composeApp/                 # 공용 모듈
└── src/
    ├── commonMain/         # 세 플랫폼 공용: 화면, 테마
    ├── mobileMain/         # Android·iOS 공용: 전체 폰트
    ├── iosMain/            # iOS 전용: MainViewController
    └── wasmJsMain/         # 웹 전용: 진입점, index.html, 서브셋 폰트
domain/                     # domain 모듈 (빌드 파일만 있고 소스는 synced/domain)
data/                       # data 모듈: API 호출, 저장소 (domain에만 의존)
androidApp/                 # Android 앱 껍데기 (MainActivity)
iosApp/                     # iOS 앱 껍데기 (Xcode 프로젝트)
synced/                     # Picke-android에서 복사한 소스 (직접 고치지 않음)
├── domain/                 # domain 모듈의 소스
└── theme/                  # composeApp에 소스 폴더로 붙여 씀
tools/
├── sync-from-android.sh    # synced/ 다시 복사
└── import-fonts.sh         # 폰트 복사와 웹용 서브셋 만들기
```

화면과 로직은 `commonMain`에 한 벌만 둡니다. 플랫폼마다 다른 것은 진입점과 폰트입니다.

| | 웹 | Android | iOS |
| --- | --- | --- | --- |
| 진입점 | `wasmJsMain`의 `Main.kt` | `androidApp`의 `MainActivity` | `iosApp`의 `ContentView.swift` |
| 폰트 | 서브셋 | 전체 | 전체 |

## 준비

- JDK 17 이상
- Android: Android SDK. 루트의 `local.properties`에 `sdk.dir`이 있거나 `ANDROID_HOME`이 설정돼 있어야 합니다. Android Studio로 열면 `sdk.dir`이 자동으로 들어갑니다.
- iOS: Xcode
- 웹: 따로 설치할 것이 없습니다. 첫 빌드 때 Gradle이 Node.js·Yarn·Binaryen을 내려받습니다. 배포에는 `npx`(Node.js)가 필요합니다.

## 실행

### 웹

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

브라우저가 열리고 `http://localhost:8080`에서 실행됩니다. 소스를 고칠 때 자동으로 다시 빌드하려면 `--continuous`를 붙입니다.

### Android

```bash
./gradlew :androidApp:installDebug
```

debug 빌드의 applicationId는 `com.picke.app.kmp`라 기존 Picke 앱과 한 기기에 함께 설치됩니다.

### iOS

`iosApp/iosApp.xcodeproj`를 Xcode로 열어 실행합니다. 빌드 중에 Gradle이 공용 프레임워크 `ComposeApp`을 만듭니다. 번들 ID와 팀 ID는 `iosApp/Configuration/Config.xcconfig`에서 바꿉니다.

`iosApp`은 Xcode가 없는 환경에서 작성해 빌드를 아직 확인하지 못했습니다.

## 웹 배포 (Cloudflare Pages)

CI가 없어서 로컬에서 빌드한 뒤 CLI로 올립니다. 배포 주소와 프로젝트 이름은 저장소에 적지 않습니다.

배포용 빌드:

```bash
./gradlew :composeApp:wasmJsBrowserDistribution
```

결과는 `composeApp/build/dist/wasmJs/productionExecutable/`에 정적 파일(html, js, wasm, 폰트)로 나옵니다.

처음 한 번:

1. Cloudflare 계정을 만들고 로그인합니다.

   ```bash
   npx wrangler login
   ```

2. Pages 프로젝트를 만듭니다. `<프로젝트 이름>`이 기본 배포 주소의 앞부분이 됩니다.

   ```bash
   npx wrangler pages project create <프로젝트 이름> --production-branch main
   ```

배포할 때마다 배포용 빌드를 한 뒤 올립니다.

```bash
npx wrangler pages deploy composeApp/build/dist/wasmJs/productionExecutable --project-name <프로젝트 이름> --branch main
```

- `--branch main`이 운영 배포입니다. 다른 이름을 넣으면 미리보기 주소로 올라갑니다. 이 값은 Cloudflare의 배포 구분이고 git 브랜치와는 상관없습니다.
- 화면 주소는 `#` 뒤에 붙는 방식이라 호스팅 쪽 경로 설정이 필요 없습니다.

## 설정값

서버 주소 같은 값은 루트의 `local.properties`(커밋하지 않음)에 두고, 빌드가 `com.picke.config.AppConfig` 상수로 만듭니다. 세 플랫폼이 같은 값을 씁니다.

1. `local.properties.example`의 키를 `local.properties`에 넣고 값을 채웁니다.
2. 키를 추가할 때는 `local.properties.example`과 `composeApp/build.gradle.kts`의 `appConfigKeys`에 함께 추가합니다.

웹 빌드에 들어간 값은 모두 브라우저에 공개됩니다. 공개돼도 되는 값만 넣습니다. 파일이나 키가 없으면 빈 문자열로 빌드됩니다.

## Picke-android에서 가져오는 것

두 스크립트 모두 기본으로 옆 폴더 `../Picke-android`를 읽고, 다른 위치면 경로를 인자로 줍니다.

### domain·테마 토큰

```bash
tools/sync-from-android.sh
```

- `synced/` 안의 파일은 직접 고치지 않습니다. Picke-android에서 고친 뒤 스크립트를 다시 실행합니다.
- 복사한 원본 커밋은 `synced/SOURCE.md`에 기록됩니다.
- `Theme.kt`·`Type.kt`는 Android 전용 코드가 있어 복사하지 않고 `commonMain`에 따로 둡니다. Android에서 타이포 값을 바꾸면 이쪽 `Type.kt`도 같이 고칩니다.

### 폰트

Pretendard 5개 굵기를 가져옵니다. 한 번 가져온 파일이 저장소에 들어 있으므로, 글자 범위나 폰트 버전을 바꿀 때만 다시 실행합니다.

| 대상 | 위치 | 한글 범위 |
| --- | --- | --- |
| Android·iOS | `composeApp/src/mobileMain/composeResources/font/` | 전체 폰트 그대로 |
| 웹 Regular·Medium | `composeApp/src/wasmJsMain/composeResources/font/` | 11,172자 전체 |
| 웹 SemiBold·Bold·ExtraBold | 같은 폴더 | 2,350자 (KS X 1001). 범위 밖 글자는 빈 네모로 보임 |

웹은 첫 로딩을 줄이려고 서브셋을 씁니다. Compose 웹은 woff2를 읽지 못할 가능성이 높아 OTF로 두고, 전송 압축은 호스팅에 맡깁니다.

서브셋을 만들려면 `pyftsubset`(fonttools)이 필요합니다.

```bash
python3 -m venv .venv && .venv/bin/pip install fonttools
```

```bash
PATH="$PWD/.venv/bin:$PATH" tools/import-fonts.sh
```

폰트 파일 이름이나 리소스 패키지(`compose.resources`의 `packageOfResClass`)를 바꾸면 `index.html`의 사전 로딩 경로도 함께 바꿉니다.