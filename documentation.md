# Quickom Conference SDK Documentation

## 1. Introduction

The Quickom Conference SDK allows developers to integrate high-quality video conferencing into Android applications using a Flutter-based engine. It supports two primary roles: **Host** and **Joiner**.

---

## 2. Installation

### For Android

#### A. Settings Gradle Configuration

Copy SDK/repo/ folder to your project and add the following repositories to your `settings.gradle.kts` file to allow the project to resolve SDK dependencies.

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://storage.googleapis.com/download.flutter.io") }
        maven { url = uri("https://jitpack.io") }

        // Repository for SDK artifacts
        maven { url = uri("../SDK/repo") }
    }
}

```

---

#### B. Build Gradle Configuration

Add the SDK dependencies to your app-level build.gradle.kts. Use debugImplementation for development and releaseImplementation for production builds.

```kotlin
dependencies {
    debugImplementation("com.beowulfchain.flutter_sdk_packer:flutter_debug:1.0")
    releaseImplementation("com.beowulfchain.flutter_sdk_packer:flutter_release:1.0")
}

```

---

#### C. Application Manifest

Add following permission to <manifest> in AndroidMainifest.xml
```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.CHANGE_NETWORK_STATE" />
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE />
```

Add following feature to <manifest> in AndroidManifest.xml
```xml
<uses-feature android:name="android.hardware.camera"
    android:required="false" />
<uses-feature android:name="android.hardware.camera.autofocus"
    android:required="false" />
<uses-feature android:name="android.hardware.microphone"
    android:required="false" />
<uses-feature
    android:name="android.hardware.touchscreen"
    android:required="false" />
<uses-feature
    android:name="android.software.leanback"
    android:required="false" />

<uses-feature android:name="android.hardware.usb.host" />
```

### For iOS

#### A. Setting Framework Configuration
- Copy iOSFrameworks folder and add Release folder to your iOS project.
- Due to Github Large File limitation, download Flutter.xcframework from following url: https://assets.x16z.xyz/Flutter.xcframework.zip, unzip and add to Release folder.
- In iOS Project General > Frameworks, Libraries, and Embedded Content, change Embed to Embed & Sign for following xcframework
```
App.xcframework

audio_session.xcframework

connectivity_plus.xcframework

device_info_plus.xcframework

flutter_inappwebview_ios.xcframework

flutter_webrtc.xcframework

Flutter.xcframework

FlutterPluginRegistrant.xcframework

fluttertoast.xcframework

image_gallery_saver_plus.xcframework

image_picker_ios.xcframework

keep_screen_on.xcframework

livekit_client.xcframework

OrderedSet.xcframework

package_info_plus.xcframework

path_provider_foundation.xcframework

permission_handler_apple.xcframework

share_plus.xcframework

shared_preferences_foundation.xcframework

sqflite_darwin.xcframework

video_player_avfoundation.xcframework

video_player_pip.xcframework

WebRTC.xcframework
```

- In iOS Build Settings > Other Linker Flags, add -ObjC

- In iOS Build Settings > Framework Search Paths, add path to Release folder, for example: 
```
$(SRCROOT)/../SDK/iOSFrameworks/Release
```

#### B. App Permissions

- Add following permission in app Info.plist
```
<key>NSCameraUsageDescription</key>
<string>To scan QR codes and to let people see you during meetings, QUICKOM needs access to your camera.</string>
<key>NSMicrophoneUsageDescription</key>
<string>For people to hear you during meetings, QUICKOM needs access to your microphone.</string>
```

---

## 3. Core Functions

### A. Host Conference

Used when a user wants to start and manage a room. This requires a `token` for authentication.

**Parameters:**

* `alias`: Room unique identifier.
* `name`: Host display name.
* `token`: Security token for hosting rights.
* `conferenceDomain`: Conference API endpoint.
* `storageDomain`: Asset storage endpoint.
* `locale`: Set desired language.
* `avatar`: URL to user avatar image.
* `remoteName`: Name of participant to call.
* `remoteAvatar`: URL to participant's avatar.
* `groupName`: Name of group to call.
* `groupMember`: List of member (with name and avatar) to call.
* `support2K`: set true to support 2K video
* `showVideoStats`: optional, default `false`. Set `true` to show a small label on every video tile with the actual resolution, frame rate and codec of that video (e.g. `720x1280 · 30 fps · H264`), refreshed about every 2 seconds. Your own video shows what is being sent; other participants' videos show what is being received. Intended for testing video quality; leave it off in production.
* `logo`: optional, String URL of the logo image shown in the bottom toolbar of the conference screen (TV / tablet layout; not shown on phones). If omitted or empty, no logo is shown. **The logo URL must match the `theme` you pass in**: for `"dark"` theme (dark background) use a light/white logo, for `"light"` theme (light background) use a dark logo. The SDK does not switch logos when the theme changes, so if you change the theme, also use a logo that fits the new theme. The image is displayed in a 50x30 box with `BoxFit.contain` (scaled to fit, aspect ratio kept), so use an image with a transparent background.
* `reconnectTimeout`: maximum time (in seconds, integer) the SDK waits to reconnect after the network is lost, optional. Default `30`, allowed range `10`–`120` (values outside the range are clamped). If the connection is not restored within this time, the conference ends and `onEndConference` is sent with reason `NETWORK`.
* `contactId`: set contactId in your system
* `contactList`: input contactList in your system, this is optional

'groupName' and 'groupMember' is preferred, if not provided, remoteName and remoteAvatar will be used normally

### B. Join Conference

Used for participants entering an existing room. No token is required.

**Parameters:**

* `alias`: Existing room identifier.
* `name`: Participant display name.
* `conferenceDomain`: Conference API endpoint.
* `storageDomain`: Asset storage endpoint.
* `locale`: Set desired language.
* `avatar`: URL to user avatar image.
* `remoteName`: Name of participant to call.
* `remoteAvatar`: URL to participant's avatar.
* `groupName`: Name of group to call.
* `groupMember`: List of member (with name and avatar) to call.
* `support2K`: set true to support 2K video
* `showVideoStats`: optional, default `false`. Set `true` to show a small label on every video tile with the actual resolution, frame rate and codec of that video (e.g. `720x1280 · 30 fps · H264`), refreshed about every 2 seconds. Your own video shows what is being sent; other participants' videos show what is being received. Intended for testing video quality; leave it off in production.
* `logo`: optional, String URL of the logo image shown in the bottom toolbar of the conference screen (TV / tablet layout; not shown on phones). If omitted or empty, no logo is shown. **The logo URL must match the `theme` you pass in**: for `"dark"` theme (dark background) use a light/white logo, for `"light"` theme (light background) use a dark logo. The SDK does not switch logos when the theme changes, so if you change the theme, also use a logo that fits the new theme. The image is displayed in a 50x30 box with `BoxFit.contain` (scaled to fit, aspect ratio kept), so use an image with a transparent background.
* `reconnectTimeout`: maximum time (in seconds, integer) the SDK waits to reconnect after the network is lost, optional. Default `30`, allowed range `10`–`120` (values outside the range are clamped). If the connection is not restored within this time, the conference ends and `onEndConference` is sent with reason `NETWORK`.
* `contactId`: set contactId in your system, this is optional
* `contactList`: input contactList in your system, this is optional

'groupName' and 'groupMember' is preferred, if not provided, remoteName and remoteAvatar will be used normally

---

## 4. Implementation Example (Android/Kotlin)

### Setup

The `FlutterEngine` must be pre-warmed and cached with the ID `"quickom_engine_id"`.

```kotlin
 // 1. Create flutter engine
val flutterEngine = FlutterEngine(this)

try {
    GeneratedPluginRegistrant.registerWith(flutterEngine)
} catch (e: Exception) {
    Log.e("SDK", "Cannot register plugin", e)
}
 // 2. Handle call from method channel
MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "quickom/conference")
    .setMethodCallHandler { call, result ->
        when (call.method) {

        }
    }
 // 3. Execute flutter engine entry point
flutterEngine.dartExecutor.executeDartEntrypoint(
        DartExecutor.DartEntrypoint.createDefault()
    )
 // 4. Cache flutterEngine with quickom_engine_id
FlutterEngineCache.getInstance().put("quickom_engine_id", flutterEngine)
```

Initialize SDK (required), must call after FlutterEngine pre-warmed and cached.

```kotlin
startupSDK();
```

```kotlin
fun startupSDK() {
    val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
    engine?.let {
        MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
            "startupSDK",
            null
        )
    }
}
```

### Method Channel

* **Channel Name:** `quickom/conference`

---

### Methods (Native to Flutter)

#### 1. openConference

Joins the conference and simultaneously opens the conference user interface.

```kotlin
fun onHostButtonClicked(alias: String, name: String, token: String, avatar: String, remoteName: String, remoteAvatar: String) {
    val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
    val locale = "en"
    val conferenceDomain = "https://realtime-staging.api.datagram.network"
    val storageDomain = "https://storage.beowulfchain.com"

    // 1. Pass data to Flutter via MethodChannel
    engine?.let {
        // Send data to Flutter before hand
        // "quickom/conference" must match with channel in Flutter side
        MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
            "openConference",
            mapOf(
                "alias" to testAlias,
                "name" to testName,
                "token" to testToken,
                "conferenceDomain" to conferenceDomain,
                "storageDomain" to storageDomain,
                "locale" to locale,
                "avatar" to "https://i.pravatar.cc/400?img=36",
                "contactId" to "C001",
                "contactList" to mockupContactList,
                "remoteName" to "Hoàng Hà",
                "remoteAvatar" to "https://i.pravatar.cc/400?img=14",
                "videoOnStarted" to true,
                "support2K" to true,
                "showVideoStats" to false, // true: show resolution/fps on each video
                "logo" to "https://your-domain.com/logo_white.png", // logo matching the theme; omit to hide
                "reconnectTimeout" to 30
            )
        )
    }
    // 2. Launch the Flutter Activity
    startActivity(
        FlutterActivity
            .withCachedEngine("quickom_engine_id")
            .build(this@MainActivity)
    )
}

```

#### 2. startConference

Starts the conference in the background without opening the conference user interface immediately.

```kotlin
fun startConferenceInBackground(alias: String, name: String, token: String, avatar: String, remoteName: String, remoteAvatar: String) {
    val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
    val locale = "en"
    val conferenceDomain = "https://realtime-staging.api.datagram.network"
    val storageDomain = "https://storage.beowulfchain.com"

    engine?.let {
        MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
            "startConference",
            mapOf(
                "alias" to alias,
                "name" to name,
                "token" to token,
                "conferenceDomain" to conferenceDomain,
                "storageDomain" to storageDomain,
                "locale" to locale,
                "avatar" to avatar,
                "contactId" to "C001",
                "contactList" to mockupContactList,
                "remoteName" to remoteName,
                "remoteAvatar" to remoteAvatar,
                "videoOnStarted" to true,
                "support2K" to true,
                "showVideoStats" to false, // true: show resolution/fps on each video
                "logo" to "https://your-domain.com/logo_white.png", // logo matching the theme; omit to hide
                "reconnectTimeout" to 30
            )
        )
    }
}

```

#### 3. nativeEndConference

Allows the native side to programmatically terminate the conference.

```kotlin
methodChannel?.invokeMethod("nativeEndConference", null)

```

#### 4. getMicrophoneStatus / getCameraStatus / getSpeakerStatus

Retrieves the current status of the hardware components. Returns a boolean value (`true` for ON, `false` for OFF).

```kotlin
methodChannel?.invokeMethod("getMicrophoneStatus", null, object : MethodChannel.Result {
    override fun success(result: Any?) {
        val isMuted = result as? Boolean ?: false
        Log.d("Conference", "Microphone enabled: $isMuted")
    }
    override fun error(code: String, msg: String?, details: Any?) {}
    override fun notImplemented() {}
})

```

#### 5. getConferenceDuration

Retrieves the total elapsed time of the current conference in milliseconds.

```kotlin
methodChannel?.invokeMethod("getConferenceDuration", null, object : MethodChannel.Result {
    override fun success(result: Any?) {
        val durationMs = result as? Long ?: 0L
        Log.d("Conference", "Duration: $durationMs ms")
    }
    override fun error(code: String, msg: String?, details: Any?) {}
    override fun notImplemented() {}
})

```

#### 6. setMicrophoneStatus

Sets the microphone status to either on or off.

```kotlin
val mapArgs = mapOf("enabled" to uiState.microStatus)
methodChannel?.invokeMethod("setMicrophoneStatus", mapArgs, null)

```

#### 7. setCameraStatus

Sets the camera status to either on or off.

```kotlin
val mapArgs = mapOf("enabled" to uiState.cameraStatus)
methodChannel?.invokeMethod("setCameraStatus", mapArgs, null)

```

#### 8. setSpeakerStatus

Sets the speaker status to either on or off.

```kotlin
val mapArgs = mapOf("enabled" to uiState.speakerStatus)
methodChannel?.invokeMethod("setSpeakerStatus", mapArgs, null)

```

#### 9. onResponseFriendList

Sends a list of friends to the conference to be displayed within the UI.

```kotlin
val friendList = listOf(
    mapOf("name" to "Jenny", "avatar" to "https://i.pravatar.cc/400?img=65", "id" to "123"),
    mapOf("name" to "Võ Nam", "avatar" to "https://i.pravatar.cc/400?img=47", "id" to "124"),
    mapOf("name" to "Ngọc Lan", "avatar" to "https://i.pravatar.cc/400?img=34", "id" to "125")
)
val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
engine?.let {
    MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
        "onResponseFriendList",
        friendList
    )
}

```

#### 10. onRequestContactInfo

Send contact info (contactName, contactAvatar) to the conference to be display within the UI instead of name, avatar that your friend set when they join conference.

```kotlin
"onRequestContactInfo" -> {
    val contactId = call.argument<String>("contactId") ?: ""
    Log.d("DemoApp", "onRequstContactInfo with contactId = $contactId")
    result.success(null)

    // Tìm contact có contactId trùng khớp
    val contact = mockupContactList.firstOrNull { it["contactId"] == contactId }

    val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
    engine?.let {
        MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
            "onResponseContactInfo",
            contact  // Nếu tìm thấy sẽ gửi Map, nếu không thấy sẽ gửi null
        )
    }
}
```

#### 11. blockContactCamera

Allow host to block contact's camera

```kotlin
val mapArgs = mapOf("contactId" to "123")
methodChannel?.invokeMethod("blockContactCamera", mapArgs, null)

```


#### 12. unblockContactCamera

Allow host to unblock contact's camera

```kotlin
val mapArgs = mapOf("contactId" to "123")
methodChannel?.invokeMethod("unblockContactCamera", mapArgs, null)

```

#### 13. blockContactMicrophone

Allow host to block contact's microphone

```kotlin
val mapArgs = mapOf("contactId" to "123")
methodChannel?.invokeMethod("blockContactMicrophone", mapArgs, null)

```


#### 14. unblockContactMicrophone

Allow host to unblock contact's microphone

```kotlin
val mapArgs = mapOf("contactId" to "123")
methodChannel?.invokeMethod("unblockContactMicrophone", mapArgs, null)

```

---

### Events (Flutter to Native Listener)

Native code can handle incoming events triggered from the conference engine via `MethodCallHandler`:

```kotlin
methodChannel.setMethodCallHandler { call, result ->
    when (call.method) {
        "onConferenceConnecting" -> {
            Log.d("ConferenceScreen", "Conference is connecting...")
            result.success(null)
        }

        "onConferenceJoined" -> {
            Log.d("ConferenceScreen", "Conference joined successfully. Everyone in conference can see you now.")
            result.success(null)
        }
        
        "onConferenceConnected" -> {
            Log.d("ConferenceScreen", "Conference connected successfully. At least one other participant has joined.")
            result.success(null)
        }
        
        "onEndConference" -> {
            // reason: "HOST_END" (host ended), "KICKED" (removed by host),
            // "NETWORK" (not reconnected within reconnectTimeout)
            val reason = call.argument<String>("reason") ?: ""
            Log.d("ConferenceScreen", "onEndConference with reason = $reason")
            finishActivityFromFlutter()
            result.success(null)
        }
        
        "onShowConference" -> {
            Log.d("ConferenceScreen", "Conference screen is now visible.")
            result.success(null)
        }
        
        "onHideConference" -> {
            Log.d("ConferenceScreen", "Conference screen hidden. Use 'openConference' to make it visible again.")
            result.success(null)
        }
        
        "onUpdateParticipant" -> {
            val participantList = call.argument<List<Map<String, Any>>>("participants")
            Log.d("ConferenceScreen", "onUpdateParticipant = $participantList")
            result.success(null)
        }
        
        "onChatReceived" -> {
            val chatInfo = call.argument<Map<String, Any>>("chat")
            Log.d("ConferenceScreen", "onChatReceived = $chatInfo")
            result.success(null)
        }
        
        "onRequestFriendList" -> {
            Log.d("ConferenceScreen", "onRequestFriendList")
            result.success(null)

            // Simulating fetching data from Server or local storage:
            val friendList = listOf(
                mapOf("name" to "Jenny", "avatar" to "https://i.pravatar.cc/400?img=65", "id" to "123"),
                mapOf("name" to "Võ Nam", "avatar" to "https://i.pravatar.cc/400?img=47", "id" to "124"),
                mapOf("name" to "Ngọc Lan", "avatar" to "https://i.pravatar.cc/400?img=34", "id" to "125")
            )

            val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
            engine?.let {
                MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
                    "onResponseFriendList",
                    friendList
                )
            }
        }

        "onRequestContactInfo" -> {
            val contactId = call.argument<String>("contactId") ?: ""
            Log.d("DemoApp", "onRequstContactInfo with contactId = $contactId")
            result.success(null)

            // Tìm contact có contactId trùng khớp
            val contact = mockupContactList.firstOrNull { it["contactId"] == contactId }

            val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
            engine?.let {
                MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
                    "onResponseContactInfo",
                    contact  // Nếu tìm thấy sẽ gửi Map, nếu không thấy sẽ gửi null
                )
            }
        }
        
        "onAddParticipant" -> {
            val friendId = call.argument<Map<String, Any>>("friend")
            Log.d("ConferenceScreen", "onAddParticipant friendId = $friendId")
            result.success(null)
        }

        "onError" -> {
            // See section 6. Error Codes
            val code = call.argument<Int>("code") ?: 0
            val name = call.argument<String>("name") ?: ""
            val message = call.argument<String>("message") ?: ""   // Vietnamese, can be shown to user
            val detail = call.argument<String>("detail")           // technical info (HTTP status, exception type)
            Log.e("ConferenceScreen", "onError code = $code, name = $name, detail = $detail")
            result.success(null)
        }
        
        else -> result.notImplemented()
    }
}

```

## 5. Implementation Example (iOS/Swift/SwiftUI)

### Setup

The `FlutterEngine` must be pre-warmed and cached with the ID `"quickom_engine_id"`.

Create FlutterManager class to manage Flutter interaction

```swift
class FlutterManager {
    static let shared = FlutterManager()
    
    var flutterEngine: FlutterEngine?
    var channel: FlutterMethodChannel?
    
    private init() {}
    
    func setupEngine() {
        let engine = FlutterEngine(name: "quickom_engine_id")
        engine.run()
        
        // Đăng ký các plugin đã cài đặt
        GeneratedPluginRegistrant.register(with: engine)
        
        let binaryMessenger = engine.binaryMessenger
        let channel = FlutterMethodChannel(name: "quickom/conference", binaryMessenger: binaryMessenger)
        
        channel.setMethodCallHandler { [weak self] (call: FlutterMethodCall, result: @escaping FlutterResult) in
            switch call.method {
            
            }
        }
        
        self.flutterEngine = engine
        self.channel = channel
        
        startupSDK()
    }
    
    func startupSDK() {
        channel?.invokeMethod("startupSDK", arguments: nil)
    }
    
    func finishActivityFromFlutter() {
        flutterEngine?.navigationChannel.invokeMethod("setInitialRoute", arguments: "/")
    }
}
```

Must call setupEngine in AppDelegate
```
func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
    // Override point for customization after application launch.
    
    // Warm up Flutter Engine ngay khi app vừa khởi chạy
    FlutterManager.shared.setupEngine()
    
    return true
}
```

### Method Channel

* **Channel Name:** `quickom/conference`

---

### Methods (Native to Flutter)

#### 1. openConference

Joins the conference and simultaneously opens the conference user interface.

```swift
private func onHostButtonClicked(alias: String, name: String, token: String) {
        let conferenceDomain = "https://realtime-staging.api.datagram.network"
        let storageDomain = "https://storage.beowulfchain.com"
        let locale = "vi"
        
        let testAlias = alias
        let testName = name
        let testToken = token
        
        Task {
            if let testToken = testToken, !testAlias.isEmpty {
                let remoteUser = mockRemoteUsers[userIndex % mockRemoteUsers.count]
                userIndex += 1
                let remoteName = remoteUser["name"] ?? ""
                let remoteAvatar = remoteUser["avatar"] ?? ""
                
                let localUser = mockRemoteUsers[(userIndex + 2) % mockRemoteUsers.count]
                let localName = localUser["name"] ?? testName
                let localAvatar = localUser["avatar"] ?? ""
                
                print("[DemoApp] onHostButtonClicked, testAlias = \(testAlias), testName = \(testName), testToken = \(testToken)")
                
                let arguments: [String: Any] = [
                    "alias": testAlias,
                    "name": localName,
                    "token": testToken,
                    "conferenceDomain": conferenceDomain,
                    "storageDomain": storageDomain,
                    "locale": locale,
                    "avatar": localAvatar,
                    "remoteName": remoteName,
                    "remoteAvatar": remoteAvatar,
                    "videoOnStarted": true,
                    "showVideoStats": false, // true: show resolution/fps on each video
                    "logo": "https://your-domain.com/logo_dark.png", // dark logo for light theme; omit to hide
                    "reconnectTimeout": 30,
                    "theme": "light"
                ]
                
                FlutterManager.shared.channel?.invokeMethod("openConference", arguments: arguments)
                
                presentFlutterViewController()
            } else {
                alertMessage = "Token and alias is required"
                showAlert = true
            }
        }
    }

```

#### 3. nativeEndConference

Allows the native side to programmatically terminate the conference.

```swift
FlutterManager.shared.channel?.invokeMethod("nativeEndConference", arguments: nil)

```

#### 4. getMicrophoneStatus / getCameraStatus / getSpeakerStatus

Retrieves the current status of the hardware components. Returns a boolean value (`true` for ON, `false` for OFF).

```swift
FlutterManager.shared.channel?.invokeMethod("getMicrophoneStatus", arguments: nil) { result in
    if let error = result as? FlutterError {
        // Tương đương hàm error() trong Kotlin
        print("Error: \(error.message ?? "")")
    } else if FlutterMethodNotImplemented.equals(result) {
        // Tương đương hàm notImplemented() trong Kotlin
        print("Method not implemented")
    } else {
        // Tương đương hàm success() trong Kotlin
        let isMuted = result as? Bool ?? false
        print("Conference - Microphone enabled: \(isMuted)")
    }
}

```

#### 5. getConferenceDuration

Retrieves the total elapsed time of the current conference in milliseconds.

```swift
FlutterManager.shared.channel?.invokeMethod("getConferenceDuration", arguments: nil) { result in
    if let error = result as? FlutterError {
        print("Error: \(error.message ?? "")")
    } else if FlutterMethodNotImplemented.equals(result) {
        print("Method not implemented")
    } else {
        // Flutter gửi số nguyên (int/long) sang Swift dưới dạng Int64 hoặc Int
        let durationMs = (result as? Int64) ?? (result as? Int).map { Int64($0) } ?? 0
        print("Conference - Duration: \(durationMs) ms")
    }
}

```

#### 6. setMicrophoneStatus

Sets the microphone status to either on or off.

```swift
let mapArgs: [String: Any] = ["enabled": true]
FlutterManager.shared.channel?.invokeMethod("setMicrophoneStatus", arguments: mapArgs)

```

#### 7. setCameraStatus

Sets the camera status to either on or off.

```swift
let mapArgs: [String: Any] = ["enabled": true]
FlutterManager.shared.channel?.invokeMethod("setCameraStatus", arguments: mapArgs)

```

#### 8. setSpeakerStatus

Sets the speaker status to either on or off.

```swift
let mapArgs: [String: Any] = ["enabled": true]
FlutterManager.shared.channel?.invokeMethod("setSpeakerStatus", arguments: mapArgs)

```

#### 9. onResponseFriendList

Sends a list of friends to the conference to be displayed within the UI.

```swift
let friendList: [[String: String]] = [
    ["name": "Jenny", "avatar": "https://i.pravatar.cc/400?img=65", "id": "123"],
    ["name": "Võ Nam", "avatar": "https://i.pravatar.cc/400?img=47", "id": "124"],
    ["name": "Ngọc Lan", "avatar": "https://i.pravatar.cc/400?img=34", "id": "125"]
]

FlutterManager.shared.channel?.invokeMethod("onResponseFriendList", arguments: friendList)
```

#### 10. onRequestContactInfo

Send contact info (contactName, contactAvatar) to the conference to be display within the UI instead of name, avatar that your friend set when they join conference.
```swift
case "onRequestContactInfo":
    // 1. Lấy contactId từ arguments (Flutter MethodCall)
    let args = call.arguments as? [String: Any]
    let contactId = args?["contactId"] as? String ?? ""
    print("DemoApp: onRequestContactInfo with contactId = \(contactId)")
    
    // Báo cho Flutter biết native đã nhận request thành công
    result(nil)

    // 2. Tìm contact trùng khớp
    let contact = mockupContactList.first(where: { $0["contactId"] == contactId })

    self?.channel?.invokeMethod("onResponseContactInfo", arguments: contact)
```

#### 11. blockContactCamera

Allow host to block contact's camera

```swift
let mapArgs: [String: Any] = ["contactId": "123"]
FlutterManager.shared.channel?.invokeMethod("blockContactCamera", arguments: mapArgs)

```


#### 12. unblockContactCamera

Allow host to unblock contact's camera

```swift
let mapArgs: [String: Any] = ["contactId": "123"]
FlutterManager.shared.channel?.invokeMethod("unblockContactCamera", arguments: mapArgs)

```

#### 13. blockContactMicrophone

Allow host to block contact's microphone

```swift
let mapArgs: [String: Any] = ["contactId": "123"]
FlutterManager.shared.channel?.invokeMethod("blockContactMicrophone", arguments: mapArgs)

```


#### 14. unblockContactMicrophone

Allow host to unblock contact's microphone

```swift
let mapArgs: [String: Any] = ["contactId": "123"]
FlutterManager.shared.channel?.invokeMethod("unblockContactMicrophone", arguments: mapArgs)

```

---

### Events (Flutter to Native Listener)

Native code can handle incoming events triggered from the conference engine via `MethodCallHandler`:

```swift
channel.setMethodCallHandler { [weak self] (call: FlutterMethodCall, result: @escaping FlutterResult) in
    switch call.method {
    case "onConferenceConnecting":
        print("[DemoApp] onConferenceConnecting")
        result(nil)
    case "onConferenceJoined":
        print("[DemoApp] onConferenceJoined")
        result(nil)
    case "onConferenceConnected":
        print("[DemoApp] onConferenceConnected")
        result(nil)
    case "onEndConference":
        let args = call.arguments as? [String: Any]
        // reason: "HOST_END" (host ended), "KICKED" (removed by host),
        // "NETWORK" (not reconnected within reconnectTimeout)
        let reason = args?["reason"] as? String ?? ""
        print("[DemoApp] onEndConference with reason = \(reason)")
        self?.finishActivityFromFlutter()
        result(true)
    case "onShowConference":
        print("[DemoApp] onShowConference")
        result(nil)
    case "onHideConference":
        print("[DemoApp] onHideConference")
        result(nil)
    case "onUpdateParticipant":
        let participantList = (call.arguments as? [String: Any])?["participants"] as? [[String: Any]]
        print("[DemoApp] onUpdateParticipant = \(String(describing: participantList))")
        result(nil)
    case "onChatReceived":
        let chatInfo = (call.arguments as? [String: Any])?["chat"] as? [String: Any]
        print("[DemoApp] onChatReceived = \(String(describing: chatInfo))")
        result(nil)
    case "onRequestFriendList":
        print("[DemoApp] onRequestFriendList")
        result(nil)
        
        let friendList: [[String: Any]] = [
            ["name": "Jenny", "avatar": "https://i.pravatar.cc/400?img=65", "id": "18fcb3d0-ef4d-4084-853f-1f013ea858ca"],
            ["name": "Võ Nam", "avatar": "https://i.pravatar.cc/400?img=47", "id": "f007df73-3715-43ff-bd41-1054cfe20630"],
            ["name": "Ngọc Lan", "avatar": "https://i.pravatar.cc/400?img=34", "id": "9590941f-67b4-4d66-a851-2ba25338d47b"]
        ]
        
        self?.channel?.invokeMethod("onResponseFriendList", arguments: friendList)
    case "onAddParticipant":
        let friendId = (call.arguments as? [String: Any])?["friend"] as? String
        print("[DemoApp] onAddParticipant friendId = \(friendId ?? "")")
        result(nil)
    case "onError":
        // See section 6. Error Codes
        let args = call.arguments as? [String: Any]
        let code = args?["code"] as? Int ?? 0
        let name = args?["name"] as? String ?? ""
        let message = args?["message"] as? String ?? ""   // Vietnamese, can be shown to user
        let detail = args?["detail"] as? String           // technical info (HTTP status, exception type)
        print("[DemoApp] onError code = \(code), name = \(name), message = \(message), detail = \(detail ?? "")")
        result(nil)
    default:
        result(FlutterMethodNotImplemented)
    }
}

```

---

## 6. Error Codes

### A. onError event

The SDK reports errors to the host app through the `onError` event on channel `quickom/conference`.

**Arguments:**

* `code` (Int): error code. The first digit is the group: `1` configuration, `2` authentication/token, `3` permission & device, `4` network & media connection (WSS/ICE), `5` server, `6` file upload, `7` in-call role.
* `name` (String): constant name of the error.
* `message` (String): Vietnamese message that can be shown to the end user.
* `detail` (String, nullable): technical information (HTTP status, exception type). Never contains token or personal data.

Codes and names are a public contract: new codes may be added, existing codes never change meaning.

| Code | Name | Cause | `message` | Suggested handling |
|------|------|-------|-----------|--------------------|
| 1001 | `INVALID_ARGUMENT` | Missing `alias`, `conferenceDomain` or `storageDomain` in `startConference` / `openConference` | Thiếu hoặc sai tham số cấu hình cuộc gọi | Check the arguments; configure domains for the environment |
| 2001 | `AUTH_FAILED` | Authorization service returned HTTP 401/403: token invalid, expired or not allowed to join the room | Phiên đăng nhập không hợp lệ hoặc đã hết hạn | Get a new token from the account system and call again |
| 3001 | `PERMISSION_MICROPHONE_DENIED` | `RECORD_AUDIO` not granted when joining; the call continues without outgoing audio | Chưa được cấp quyền sử dụng micro | Request the permission, then call `setMicrophoneStatus(true)` |
| 3002 | `PERMISSION_CAMERA_DENIED` | `CAMERA` not granted when joining a video call; the call continues without outgoing video | Chưa được cấp quyền sử dụng camera | Request the permission, then call `setCameraStatus(true)` |
| 3003 | `DEVICE_UNAVAILABLE` | Permission granted but the microphone/camera cannot be opened (no device, used by another app, driver error). `detail` says `microphone` or `camera` | Không mở được camera hoặc micro trên thiết bị | Check the device (USB/Bluetooth), close apps using it, try again |
| 4001 | `NETWORK_UNAVAILABLE` | Cannot reach the authorization service: no network, DNS failure, timeout | Không kết nối được tới máy chủ. Vui lòng kiểm tra mạng | Check the device network and call again |
| 4002 | `MEDIA_CONNECT_FAILED` | Authorized, but cannot connect to the signaling/media server (WSS, ICE) | Không thiết lập được kết nối cuộc gọi | Call `nativeEndConference` and retry; if it repeats, check firewall and UDP/TCP ports of the media infrastructure |
| 5001 | `SERVER_REQUEST_REJECTED` | Authorization service returned HTTP 4xx other than 401/403 (bad request, room not found…) | Máy chủ từ chối yêu cầu | Check the room alias and arguments; keep `detail` for support |
| 5002 | `SERVER_ERROR` | Authorization service returned HTTP 5xx or an invalid response | Máy chủ đang gặp sự cố. Vui lòng thử lại sau | Retry later; report to the infrastructure operator if it persists |
| 6001 | `UPLOAD_FAILED` | Uploading a chat image to the storage service failed (network, HTTP error, no download link) | Gửi ảnh không thành công | Let the user resend the image; check `storageDomain` |
| 7001 | `ROLE_NOT_ALLOWED` | `blockContactCamera` / `unblockContactCamera` / `blockContactMicrophone` / `unblockContactMicrophone` called when the user is not the host | Chỉ chủ phòng được thực hiện thao tác này | Hide participant management for non-host users |
| 7002 | `PARTICIPANT_NOT_FOUND` | `contactId` is not a participant of the current call | Không tìm thấy thành viên trong cuộc gọi | Refresh the participant list from `onUpdateParticipant` and retry |

### B. End reasons (onEndConference)

Call end reasons are not sent through `onError`; they come in the `reason` argument of `onEndConference`. The event also carries `duration` (Long, milliseconds): call duration captured when the call ends, counted from the first time the other side connected, `0` if the other side never connected.

| `reason` | Cause | Suggested handling |
|----------|-------|--------------------|
| `null` | The user ended/left the call on the call screen, or the host app called `nativeEndConference` | Close the call screen, save call history |
| `HOST_END` | The host ended the call for everyone | Inform the user |
| `KICKED` | The host removed this participant from the call | Inform the user |
| `NETWORK` | Not reconnected within `reconnectTimeout` (default 30 seconds), or the media client ran out of reconnect attempts | Check the network; call again |
| Other string | Other disconnect reason from the media client (`DisconnectReason` name, e.g. `DisconnectReason.joinFailure`) | Collect device logs and send them to the vendor |
