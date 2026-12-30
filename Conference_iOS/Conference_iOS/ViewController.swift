//
//  ViewController.swift
//  Conference_iOS
//
//  Created by Kinh Tran on 30/7/26.
//

import UIKit
import SwiftUI
import Flutter
import FlutterPluginRegistrant

// MARK: - App Colors & Theme Setup
struct AppTheme {
    static let purple80 = Color(red: 0.816, green: 0.737, blue: 1.0)
    static let purpleGrey80 = Color(red: 0.8, green: 0.76, blue: 0.86)
    static let pink80 = Color(red: 0.937, green: 0.722, blue: 0.784)
    
    static let purple40 = Color(red: 0.4, green: 0.314, blue: 0.643)
    static let purpleGrey40 = Color(red: 0.384, green: 0.357, blue: 0.443)
    static let pink40 = Color(red: 0.49, green: 0.322, blue: 0.376)
}

// URL logo hiện ở thanh nút dưới, phải hợp với theme đang truyền ("light" -> logo tối).
// Để rỗng thì SDK không hiện logo.
private let demoLogoUrl = ""

// 2. Giả lập danh sách contact
private let mockupContactList: [[String: String]] = [
    ["contactName": "iName Jenny", "contactAvatar": "https://i.pravatar.cc/400?img=65", "contactId": "C001"],
    ["contactName": "iName Võ Nam", "contactAvatar": "https://i.pravatar.cc/400?img=47", "contactId": "C002"],
    ["contactName": "iName Ngọc Lan", "contactAvatar": "https://i.pravatar.cc/400?img=34", "contactId": "C003"]
]

// MARK: - Flutter Engine Manager
class FlutterManager {
    static let shared = FlutterManager()
    
    var flutterEngine: FlutterEngine?
    var channel: FlutterMethodChannel?

    // Tick "End call summary": kết thúc cuộc gọi thì hiện màn hình tổng kết của app
    var showEndCallSummary = true
    // Thông tin cuộc gọi đang mở, dùng cho màn hình tổng kết
    var currentCallAlias = ""
    var currentCallIsVideo = false
    // SDK có thể báo onEndConference hơn một lần cho cùng một cuộc gọi: chỉ hiện tổng kết một lần
    var endCallSummaryShown = false

    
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
                let reason = args?["reason"] as? String
                let durationMs = (args?["duration"] as? NSNumber)?.intValue ?? 0
                print("[DemoApp] onEndConference with reason = \(reason ?? ""), duration = \(durationMs)")
                guard let self else { result(true); return }
                self.finishActivityFromFlutter()
                if self.showEndCallSummary,
                   self.endCallSummaryShown || self.presentEndCallSummary(reason: reason, durationMs: durationMs) {
                    // Tổng kết đã phủ lên màn hình cuộc gọi: trả false để SDK không tự dismiss
                    // màn hình cuộc gọi (dismiss nó sẽ kéo theo cả màn hình tổng kết).
                    // Lần báo trùng cũng trả false, nếu không SDK sẽ đóng mất màn tổng kết.
                    self.endCallSummaryShown = true
                    result(false)
                } else {
                    result(true)
                }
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
            case "onAddParticipant":
                let friendId = (call.arguments as? [String: Any])?["friend"] as? String
                print("[DemoApp] onAddParticipant friendId = \(friendId ?? "")")
                result(nil)
            default:
                result(FlutterMethodNotImplemented)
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

    /// Hiện màn hình tổng kết mờ dần đè lên màn hình cuộc gọi (đang được present),
    /// nên không lộ màn hình chính ở giữa. Bấm Đóng thì dismiss cả hai cùng lúc.
    /// Trả về false nếu màn hình cuộc gọi chưa hiện (không có gì để đè lên).
    private func presentEndCallSummary(reason: String?, durationMs: Int) -> Bool {
        guard let conferenceVC = flutterEngine?.viewController,
              conferenceVC.presentingViewController != nil,
              conferenceVC.presentedViewController == nil else {
            return false
        }

        let info = EndCallSummaryInfo(
            alias: currentCallAlias,
            isVideoCall: currentCallIsVideo,
            durationMs: durationMs,
            reason: reason
        )
        let summaryView = EndCallSummaryView(info: info) { [weak conferenceVC] in
            // Dismiss từ màn hình gốc: gỡ màn cuộc gọi và màn tổng kết trong một lần
            conferenceVC?.presentingViewController?.dismiss(animated: true)
        }
        let summaryVC = UIHostingController(rootView: summaryView)
        summaryVC.modalPresentationStyle = .fullScreen
        summaryVC.modalTransitionStyle = .crossDissolve
        conferenceVC.present(summaryVC, animated: true)
        return true
    }
}

// MARK: - JsonBin Network Service
class JsonBinService {
    private let binId = "6a02ae07adc21f119a88e73c"
    private let apiKey = "$2a$10$qCQqFLr1PHPdys8PfcD8VePPddlez/Sy.siIhIthT3jRmG0HxrS5u"
    
    func fetchToken(shortCode: String) async -> String? {
        guard let url = URL(string: "https://api.jsonbin.io/v3/b/\(binId)/latest") else { return nil }
        
        var request = URLRequest(url: url)
        request.httpMethod = "GET"
        request.addValue(apiKey, forHTTPHeaderField: "X-Master-Key")
        request.addValue("false", forHTTPHeaderField: "X-Bin-Meta")
        
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            guard let httpResponse = response as? HTTPURLResponse, httpResponse.statusCode == 200 else {
                return nil
            }
            if let json = try JSONSerialization.jsonObject(with: data) as? [String: Any] {
                return json[shortCode] as? String
            }
        } catch {
            print("Error fetching token: \(error)")
        }
        return nil
    }
}

// MARK: - SwiftUI Demo Screen
struct TVDemoScreen: View {
    @State private var alias: String = "NtSYP"
    @State private var name: String = "Kim Yến"
    @State private var token: String = "0004"
    @State private var isVideoCall: Bool = true
    @State private var support2K: Bool = true
    @State private var showVideoStats: Bool = false
    @State private var showEndCallSummary: Bool = FlutterManager.shared.showEndCallSummary
    
    @State private var userIndex = 0
    @State private var alertMessage: String?
    @State private var showAlert = false
    @State private var isLoading = false
    
    let presentingViewController: UIViewController
    
    private let mockRemoteUsers: [[String: String]] = [
        ["name": "Hoàng Hà", "avatar": "https://i.pravatar.cc/400?img=14"],
        ["name": "Jenny Phạm", "avatar": "https://i.pravatar.cc/400?img=65"],
        ["name": "Võ Nam", "avatar": "https://i.pravatar.cc/400?img=47"],
        ["name": "Ngọc Lan", "avatar": "https://i.pravatar.cc/400?img=34"],
        ["name": "Minh Trí", "avatar": "https://i.pravatar.cc/400?img=12"],
        ["name": "Thu Thảo", "avatar": "https://i.pravatar.cc/400?img=5"]
    ]
    
    private let tokenService = JsonBinService()
    
    @FocusState private var focusedField: Field?
    enum Field {
        case alias, name, token
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                Text("Demo Conference TV")
                    .font(.largeTitle)
                    .fontWeight(.bold)
                    .padding(.bottom, 40)
                
                // Alias Input
                VStack(alignment: .leading, spacing: 4) {
                    Text("Alias")
                        .font(.caption)
                        .foregroundColor(.blue)
                    TextField("", text: $alias)
                        .textFieldStyle(RoundedBorderTextFieldStyle())
                        .foregroundColor(.blue)
                        .focused($focusedField, equals: .alias)
                        .submitLabel(.next)
                        .onSubmit {
                            focusedField = .name
                        }
                }
                .frame(maxWidth: 300)
                
                // Name Input
                VStack(alignment: .leading, spacing: 4) {
                    Text("Name")
                        .font(.caption)
                        .foregroundColor(.blue)
                    TextField("", text: $name)
                        .textFieldStyle(RoundedBorderTextFieldStyle())
                        .foregroundColor(.blue)
                        .focused($focusedField, equals: .name)
                        .submitLabel(.next)
                        .onSubmit {
                            focusedField = .token
                        }
                }
                .frame(maxWidth: 300)
                
                // Token Input
                VStack(alignment: .leading, spacing: 4) {
                    Text("Token")
                        .font(.caption)
                        .foregroundColor(.blue)
                    TextField("", text: $token)
                        .textFieldStyle(RoundedBorderTextFieldStyle())
                        .foregroundColor(.blue)
                        .focused($focusedField, equals: .token)
                        .submitLabel(.done)
                        .onSubmit {
                            focusedField = nil
                        }
                }
                .frame(maxWidth: 300)
                
                // Video call checkbox: bỏ tick = cuộc gọi thoại (videoOnStarted = false)
                Button(action: {
                    isVideoCall.toggle()
                }) {
                    HStack(spacing: 8) {
                        Image(systemName: isVideoCall ? "checkmark.square.fill" : "square")
                            .font(.title2)
                            .foregroundColor(isVideoCall ? .blue : .gray)
                        Text("Gọi video")
                            .foregroundColor(.primary)
                        Spacer()
                    }
                }
                .buttonStyle(.plain)
                .frame(maxWidth: 300)
                
                // 2K checkbox: tick = gửi camera 2560x1440 (support2K = true), bỏ tick = 720p
                Button(action: {
                    support2K.toggle()
                }) {
                    HStack(spacing: 8) {
                        Image(systemName: support2K ? "checkmark.square.fill" : "square")
                            .font(.title2)
                            .foregroundColor(support2K ? .blue : .gray)
                        Text("Hỗ trợ 2K")
                            .foregroundColor(.primary)
                        Spacer()
                    }
                }
                .buttonStyle(.plain)
                .frame(maxWidth: 300)
                
                // Hiện độ phân giải + fps trên từng ô video (showVideoStats)
                Button(action: {
                    showVideoStats.toggle()
                }) {
                    HStack(spacing: 8) {
                        Image(systemName: showVideoStats ? "checkmark.square.fill" : "square")
                            .font(.title2)
                            .foregroundColor(showVideoStats ? .blue : .gray)
                        Text("Hiện độ phân giải / fps")
                            .foregroundColor(.primary)
                        Spacer()
                    }
                }
                .buttonStyle(.plain)
                .frame(maxWidth: 300)
                
                // End call summary checkbox: tick = kết thúc cuộc gọi thì hiện màn hình tổng kết
                Button(action: {
                    showEndCallSummary.toggle()
                    FlutterManager.shared.showEndCallSummary = showEndCallSummary
                }) {
                    HStack(spacing: 8) {
                        Image(systemName: showEndCallSummary ? "checkmark.square.fill" : "square")
                            .font(.title2)
                            .foregroundColor(showEndCallSummary ? .blue : .gray)
                        Text("End call summary")
                            .foregroundColor(.primary)
                        Spacer()
                    }
                }
                .buttonStyle(.plain)
                .frame(maxWidth: 300)
                
                Spacer().frame(height: 24)
                
                // Action Buttons
                HStack(spacing: 16) {
                    Button(action: {
                        onHostButtonClicked(alias: alias, name: name, token: token)
                    }) {
                        Text("Host")
                            .frame(width: 100, height: 40)
                            .background(Color.red)
                            .foregroundColor(.white)
                            .cornerRadius(20)
                    }
                    
                    Button(action: {
                        onJoinButtonClicked(alias: alias, name: name)
                    }) {
                        Text("Join")
                            .frame(width: 100, height: 40)
                            .background(Color.green)
                            .foregroundColor(.black)
                            .cornerRadius(20)
                    }
                }
            }
            .padding(32)
        }
        .alert(isPresented: $showAlert) {
            Alert(title: Text("Thông báo"), message: Text(alertMessage ?? ""), dismissButton: .default(Text("OK")))
        }
    }
    
    // MARK: - Host Action
    private func onHostButtonClicked(alias: String, name: String, token: String) {
        let conferenceDomain = "https://signal.quickom.com"
//        let storageDomain = "https://storage.beowulfchain.com"
        let storageDomain = "https://signal.quickom.com"
        let locale = "vi"
        
//        let testAlias = alias
        let testAlias = "U9Qb1"
        let testName = name
        
        Task {
//            let testToken = await tokenService.fetchToken(shortCode: token)
            let testToken = "SFMyNTY.NTEyMmE5ZTMtMzFhZC00MTZkLWE3OTgtN2U2OGMwMDE4NDU0.d3oQzFzUXuWWxR6hTNZWLSPiv5rt2w2z3Vod1ZwnLBA"
            if !testAlias.isEmpty {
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
                    "contactId": "C003",
                    "contactList": mockupContactList,
                    "remoteName": remoteName,
                    "remoteAvatar": remoteAvatar,
                    "groupName": "Family Group",
                    "groupMember": Array(mockRemoteUsers.prefix(4)),
                    "videoOnStarted": isVideoCall,
                    "theme": "light",
                    "support2K": support2K,
                    "showVideoStats": showVideoStats,
                    "logo": demoLogoUrl,
                ]
                
                FlutterManager.shared.currentCallAlias = testAlias
                FlutterManager.shared.currentCallIsVideo = isVideoCall
                FlutterManager.shared.endCallSummaryShown = false
                FlutterManager.shared.channel?.invokeMethod("openConference", arguments: arguments)
                
                presentFlutterViewController()
            } else {
                alertMessage = "Token and alias is required"
                showAlert = true
            }
        }
    }
    
    // MARK: - Join Action
    private func onJoinButtonClicked(alias: String, name: String) {
        let conferenceDomain = "https://signal.quickom.com"
//        let storageDomain = "https://storage.beowulfchain.com"
        let storageDomain = "https://signal.quickom.com"
        let locale = "vi"
        
//        let testAlias = alias
        let testAlias = "U9Qb1"
        let testName = name
        
        if !testAlias.isEmpty {
            print("[DemoApp] onJoinButtonClicked, testAlias = \(testAlias), testName = \(testName)")
            
            let arguments: [String: Any] = [
                "alias": testAlias,
                "name": testName,
                "conferenceDomain": conferenceDomain,
                "storageDomain": storageDomain,
                "locale": locale,
                "avatar": "https://i.pravatar.cc/400?img=14",
                "contactId": "C002",
                "contactList": mockupContactList,
                "remoteName": "Kim Yến",
                "remoteAvatar": "https://i.pravatar.cc/400?img=36",
                "groupName": "Family Group",
                "groupMember": Array(mockRemoteUsers.prefix(4)),
                "videoOnStarted": isVideoCall,
                "theme": "light",
                "support2K": support2K,
                "showVideoStats": showVideoStats,
                "logo": demoLogoUrl,
            ]
            
            FlutterManager.shared.currentCallAlias = testAlias
            FlutterManager.shared.currentCallIsVideo = isVideoCall
            FlutterManager.shared.endCallSummaryShown = false
            FlutterManager.shared.channel?.invokeMethod("openConference", arguments: arguments)
            
            presentFlutterViewController()
        } else {
            alertMessage = "Alias is required"
            showAlert = true
        }
    }
    
    private func presentFlutterViewController() {
        guard let flutterEngine = FlutterManager.shared.flutterEngine else { return }
        let flutterViewController = FlutterViewController(engine: flutterEngine, nibName: nil, bundle: nil)
        flutterViewController.modalPresentationStyle = .fullScreen
        presentingViewController.present(flutterViewController, animated: true, completion: nil)
    }
}

// MARK: - Main UIViewController
class ViewController: UIViewController {

    override func viewDidLoad() {
        super.viewDidLoad()
        
        // 1. Khởi tạo Flutter Engine & MethodChannel
//        FlutterManager.shared.setupEngine()
        
        // 2. Nhúng SwiftUI View vào UIViewController
        let swiftUIView = TVDemoScreen(presentingViewController: self)
        let hostingController = UIHostingController(rootView: swiftUIView)
        
        addChild(hostingController)
        hostingController.view.frame = view.bounds
        hostingController.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(hostingController.view)
        hostingController.didMove(toParent: self)
    }
}
