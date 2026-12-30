package com.beowulfchain.conferencetv.demoapp
import android.Manifest
import android.app.ActivityOptions
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import com.beowulfchain.conferencetv.demoapp.ui.theme.DemoAppTheme

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.fillMaxSize

import androidx.tv.material3.Text
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface

import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugins.GeneratedPluginRegistrant
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// URL logo hiện ở thanh nút dưới, phải hợp với theme đang truyền ("light" -> logo tối).
// Để rỗng thì SDK không hiện logo.
private const val DEMO_LOGO_URL = ""

class MainActivity : ComponentActivity() {
    private var userIndex = 0

    // Tick "End call summary": kết thúc cuộc gọi thì hiện màn hình tổng kết của app
    private var showEndCallSummary by mutableStateOf(true)

    // Thông tin cuộc gọi đang mở, dùng cho màn hình tổng kết
    private var currentCallAlias = ""
    private var currentCallIsVideo = false
    // SDK có thể báo onEndConference hơn một lần cho cùng một cuộc gọi: chỉ hiện tổng kết một lần
    private var endCallSummaryShown = false

    private val mockRemoteUsers = listOf(
        mapOf("name" to "Hoàng Hà", "avatar" to "https://i.pravatar.cc/400?img=14"),
        mapOf("name" to "Jenny Phạm", "avatar" to "https://i.pravatar.cc/400?img=65"),
        mapOf("name" to "Võ Nam", "avatar" to "https://i.pravatar.cc/400?img=47"),
        mapOf("name" to "Ngọc Lan", "avatar" to "https://i.pravatar.cc/400?img=34"),
        mapOf("name" to "Minh Trí", "avatar" to "https://i.pravatar.cc/400?img=12"),
        mapOf("name" to "Thu Thảo", "avatar" to "https://i.pravatar.cc/400?img=5")
    )

    // Giả lập danh sách contact
    // tạm thời support 2 field là contactName và contactAvatar
    private val mockupContactList = listOf(
        mapOf("contactName" to "cName Jenny", "contactAvatar" to "https://i.pravatar.cc/400?img=65", "contactId" to "C001"),
        mapOf("contactName" to "cName Võ Nam", "contactAvatar" to "https://i.pravatar.cc/400?img=47", "contactId" to "C002"),
        mapOf("contactName" to "cName Ngọc Lan", "contactAvatar" to "https://i.pravatar.cc/400?img=34", "contactId" to "C003")
    )

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DemoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    TVDemoScreen()
                }
            }
        }

        // 1. Create flutter engine
        val flutterEngine = FlutterEngine(this)

        try {
            GeneratedPluginRegistrant.registerWith(flutterEngine)
        } catch (e: Exception) {
            Log.e("SDK", "Cannot register plugin", e)
        }
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "quickom/conference")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "onConferenceConnecting" -> {
                        Log.d("DemoApp", "onConferenceConnecting")
                        result.success(null)
                    }
                    "onConferenceJoined" -> {
                        Log.d("DemoApp", "onConferenceJoined")
                        result.success(null)
                    }
                    "onConferenceConnected" -> {
                        Log.d("DemoApp", "onConferenceConnected")
                        result.success(null)
                    }
                    "onEndConference" -> {
                        val reason = call.argument<String>("reason")
                        val durationMs = (call.argument<Any>("duration") as? Number)?.toLong() ?: 0L
                        Log.d("DemoApp", "onEndConference with reason = $reason, duration = $durationMs")
                        if (showEndCallSummary && !endCallSummaryShown) {
                            endCallSummaryShown = true
                            // Mở tổng kết TRƯỚC khi trả kết quả: nó phủ lên FlutterActivity,
                            // sau đó SDK mới đóng FlutterActivity ở bên dưới (không nhìn thấy),
                            // nên không bị chớp màn hình chính giữa hai màn.
                            openEndCallSummary(reason = reason, durationMs = durationMs)
                        }
                        finishActivityFromFlutter()
                        result.success(true)
                    }
                    "onShowConference" -> {
                        Log.d("DemoApp", "onShowConference")
                        result.success(null)
                    }
                    "onHideConference" -> {
                        Log.d("DemoApp", "onHideConference")
                        result.success(null)
                    }
                    "onUpdateParticipant" -> {
                        val participantList = call.argument<List<Map<String,Any>>>("participants");
                        Log.d("DemoApp", "onUpdateParticipant = $participantList")
                        result.success(null)
                    }
                    "onChatReceived" -> {
                        val chatInfo = call.argument<Map<String,Any>>("chat");
                        Log.d("DemoApp", "onChatReceived = $chatInfo")
                        result.success(null)
                    }
                    "onRequestFriendList" -> {
                        Log.d("DemoApp", "onRequestFriendList")
                        result.success(null)

                        // Giả lập sau khi xử lý xong hoặc lấy data từ Server về:
                        val friendList = listOf(
                            mapOf("name" to "Jenny", "avatar" to "https://i.pravatar.cc/400?img=65", "id" to "18fcb3d0-ef4d-4084-853f-1f013ea858ca"),
                            mapOf("name" to "Võ Nam", "avatar" to "https://i.pravatar.cc/400?img=47", "id" to "f007df73-3715-43ff-bd41-1054cfe20630"),
                            mapOf("name" to "Ngọc Lan", "avatar" to "https://i.pravatar.cc/400?img=34", "id" to "9590941f-67b4-4d66-a851-2ba25338d47b")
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
                        val friendId = call.argument<String>("friend")
                        Log.d("DemoApp", "onAddParticipant friendId = $friendId")
                        result.success(null)
                    }
                    else -> result.notImplemented()
                }
            }
        flutterEngine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint.createDefault()
        )

        // 2. Cache flutterEngine with quickom_engine_id
        FlutterEngineCache.getInstance().put("quickom_engine_id", flutterEngine)

        startupSDK();
    }

    private fun openEndCallSummary(reason: String?, durationMs: Long) {
        val intent = EndCallSummaryActivity.newIntent(
            context = this,
            alias = currentCallAlias,
            isVideoCall = currentCallIsVideo,
            durationMs = durationMs,
            reason = reason,
        )
        // Màn tổng kết mờ dần lên trên màn cuộc gọi; màn cuộc gọi đứng yên (exit = 0)
        val options = ActivityOptions.makeCustomAnimation(this, android.R.anim.fade_in, 0)
        startActivity(intent, options.toBundle())
    }

    private fun finishActivityFromFlutter() {
        val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
        engine?.navigationChannel?.setInitialRoute("/")
    }

    @Composable
    fun TVDemoScreen() {
        val focusManager = LocalFocusManager.current

        var alias by remember { mutableStateOf("NtSYP") }
        var name by remember { mutableStateOf("Kim Yến") }
        var token by remember { mutableStateOf("0004") }
        var isVideoCall by remember { mutableStateOf(false) }
        var support2K by remember { mutableStateOf(true) }
        var showVideoStats by remember { mutableStateOf(false) }

        val interactionVideoCall = remember { MutableInteractionSource() }
        val isVideoCallFocused by interactionVideoCall.collectIsFocusedAsState()

        val interactionSupport2K = remember { MutableInteractionSource() }
        val isSupport2KFocused by interactionSupport2K.collectIsFocusedAsState()

        val interactionVideoStats = remember { MutableInteractionSource() }
        val isVideoStatsFocused by interactionVideoStats.collectIsFocusedAsState()

        val interactionEndCallSummary = remember { MutableInteractionSource() }
        val isEndCallSummaryFocused by interactionEndCallSummary.collectIsFocusedAsState()

        val interactionHost = remember { MutableInteractionSource() }
        val isHostFocused by interactionHost.collectIsFocusedAsState()

        val interactionJoin = remember { MutableInteractionSource() }
        val isJoinFocused by interactionJoin.collectIsFocusedAsState()

        val joinLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
//            if (permissions.values.all { it }) {
//                onJoinButtonClicked(alias = alias, name = name);
//            }
            onJoinButtonClicked(alias = alias, name = name, isVideoCall = isVideoCall, support2K = support2K, showVideoStats = showVideoStats);
        }

        val hostLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
//            if (permissions.values.all { it }) {
//                onHostButtonClicked(alias = alias, name = name, token = token);
//            }
            onHostButtonClicked(alias = alias, name = name, token = token, isVideoCall = isVideoCall, support2K = support2K, showVideoStats = showVideoStats);
        }

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Demo Conference TV",
                style = MaterialTheme.typography.headlineLarge, // Large font for TV
                modifier = Modifier.padding(bottom = 40.dp)   // Space below the title
            )

            // Input Fields
            OutlinedTextField(
                value = alias,
                onValueChange = { alias = it },
                label = { Text("Alias") },
                modifier = Modifier.fillMaxWidth(0.6f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), // Hiển thị nút "Next" trên bàn phím
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) } // Nhấn enter/next sẽ nhảy xuống dưới
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    // Màu chữ khi người dùng nhập
                    focusedTextColor = Color.Blue,
                    unfocusedTextColor = Color.Blue,

                    // Màu của đường viền (Border)
                    focusedBorderColor = Color.Blue,
                    unfocusedBorderColor = Color.Gray,

                    // Màu của nhãn (Label) khi được chọn và không được chọn
                    focusedLabelColor = Color.Blue,
                    unfocusedLabelColor = Color.Gray,

                    // Màu của con trỏ (Cursor)
                    cursorColor = Color.Blue
                )

            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(0.6f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    // Màu chữ khi người dùng nhập
                    focusedTextColor = Color.Blue,
                    unfocusedTextColor = Color.Blue,

                    // Màu của đường viền (Border)
                    focusedBorderColor = Color.Blue,
                    unfocusedBorderColor = Color.Gray,

                    // Màu của nhãn (Label) khi được chọn và không được chọn
                    focusedLabelColor = Color.Blue,
                    unfocusedLabelColor = Color.Gray,

                    // Màu của con trỏ (Cursor)
                    cursorColor = Color.Blue
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = token,
                onValueChange = { token = it },
                label = { Text("Token") },
                modifier = Modifier.fillMaxWidth(0.6f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), // Hiển thị nút "Done" (Tích chọn hoàn thành)
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() } // Ẩn bàn phím và bỏ focus
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    // Màu chữ khi người dùng nhập
                    focusedTextColor = Color.Blue,
                    unfocusedTextColor = Color.Blue,

                    // Màu của đường viền (Border)
                    focusedBorderColor = Color.Blue,
                    unfocusedBorderColor = Color.Gray,

                    // Màu của nhãn (Label) khi được chọn và không được chọn
                    focusedLabelColor = Color.Blue,
                    unfocusedLabelColor = Color.Gray,

                    // Màu của con trỏ (Cursor)
                    cursorColor = Color.Blue
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Video call checkbox: bỏ tick = cuộc gọi thoại (videoOnStarted = false)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .then(
                        if (isVideoCallFocused) Modifier.border(2.dp, Color.Blue, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .toggleable(
                        value = isVideoCall,
                        onValueChange = { isVideoCall = it },
                        role = Role.Checkbox,
                        interactionSource = interactionVideoCall,
                        indication = null
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Checkbox(
                    checked = isVideoCall,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = Color.Blue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gọi video")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2K checkbox: tick = gửi camera 2560x1440 (support2K = true), bỏ tick = 720p
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .then(
                        if (isSupport2KFocused) Modifier.border(2.dp, Color.Blue, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .toggleable(
                        value = support2K,
                        onValueChange = { support2K = it },
                        role = Role.Checkbox,
                        interactionSource = interactionSupport2K,
                        indication = null
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Checkbox(
                    checked = support2K,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = Color.Blue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hỗ trợ 2K")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hiện độ phân giải + fps trên từng ô video (showVideoStats)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .then(
                        if (isVideoStatsFocused) Modifier.border(2.dp, Color.Blue, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .toggleable(
                        value = showVideoStats,
                        onValueChange = { showVideoStats = it },
                        role = Role.Checkbox,
                        interactionSource = interactionVideoStats,
                        indication = null
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Checkbox(
                    checked = showVideoStats,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = Color.Blue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hiện độ phân giải / fps")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // End call summary checkbox: tick = kết thúc cuộc gọi thì hiện màn hình tổng kết
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .then(
                        if (isEndCallSummaryFocused) Modifier.border(2.dp, Color.Blue, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .toggleable(
                        value = showEndCallSummary,
                        onValueChange = { showEndCallSummary = it },
                        role = Role.Checkbox,
                        interactionSource = interactionEndCallSummary,
                        indication = null
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Checkbox(
                    checked = showEndCallSummary,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = Color.Blue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("End call summary")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Buttons Row
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = {
                        hostLauncher.launch(callPermissions(isVideoCall))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red, // Màu nền nút
                        contentColor = Color.White  // Màu chữ/icon bên trong nút
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(100.dp)
                        .height(40.dp)
                        .then(
                            if (isHostFocused) Modifier.border(10.dp, Color.Blue, RoundedCornerShape(20.dp))
                            else Modifier
                        )
                ) {
                    Text("Host")
                }
                Button(
                    onClick = {
                        joinLauncher.launch(callPermissions(isVideoCall))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Green, // Màu nền nút
                        contentColor = Color.Black  // Màu chữ/icon bên trong nút
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(100.dp)
                        .height(40.dp)
                        .then(
                            if (isJoinFocused) Modifier.border(10.dp, Color.Blue, RoundedCornerShape(20.dp))
                            else Modifier
                        )
                ) {
                    Text("Join")
                }
            }
        }
    }

    // Cuộc gọi thoại chỉ cần quyền micro
    private fun callPermissions(isVideoCall: Boolean): Array<String> =
        if (isVideoCall) arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        else arrayOf(Manifest.permission.RECORD_AUDIO)

    fun startupSDK() {
        val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
        engine?.let {
            MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
                "startupSDK",
                null
            )
        }
    }

    fun onHostButtonClicked(alias: String, name: String, token: String, isVideoCall: Boolean, support2K: Boolean, showVideoStats: Boolean) {
        val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
//        val testAlias = "8ob37";
//        val testName = "KinhHost";
//        val testToken = "SFMyNTY.ZDRhNGJmNDMtNDZlOS00ZDU4LTgzMmUtNDA1ZjdjMzI3NWU1.Lk4Cm0d87gwD6hsSZ14Ycsv4EwrS1CdzxqzcHsmx7K0";
        val conferenceDomain = "https://signal.quickom.com";
        val storageDomain = "https://signal.quickom.com";
//        val storageDomain = "https://storage.beowulfchain.com";
//        val conferenceDomain = "https://signal-mytv.quickom.com";
//        val storageDomain = "https://storage.beowulfchain.com";

        val locale = "vi";

        // For testing purpose, we use jsonbin (https://jsonbin.io/) to fetch token from code
//        val testAlias = alias;
        val testAlias = "U9Qb1";
        val testName = name;

        val tokenService = JsonBinService()

        MainScope().launch {
//            val testToken = tokenService.fetchToken(token)
//            val testToken = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhbGlhcyI6IjM1dzVoIiwidXNlcl9pZCI6ImY2ZDYxMmIzLWZhYzctNDViMC04MGU2LTFiMTZlY2I3MTI1NCIsImhvc3QiOnRydWUsImV4cGlyZXNfaW4iOjYwfQ.hxqQfACEKTXeuNgGCsXlSUUqToQcIBZ5J2ACD267AyM"
//            val testToken = "SFMyNTY.NTEyMmE5ZTMtMzFhZC00MTZkLWE3OTgtN2U2OGMwMDE4NDU0.d3oQzFzUXuWWxR6hTNZWLSPiv5rt2w2z3Vod1ZwnLBA"
            val testToken = "SFMyNTY.YWQ0Y2U4Y2QtYmZiNS00ZTJlLWE0NDItZDVjMDdiZmMyN2M0.m3FDDE0UqoqrsQz9zqwx0tAJkIQyEEApzkvF_zcl7ws"
            if (testToken != null && testAlias.isNotEmpty()) {
                val remoteUser = mockRemoteUsers[userIndex % mockRemoteUsers.size]
                userIndex++ // Tăng index lên cho lần bấm sau
                val remoteName = remoteUser["name"]
                val remoteAvatar = remoteUser["avatar"]

                val localUser = mockRemoteUsers[(userIndex + 2) % mockRemoteUsers.size]
                val localName = localUser["name"]
                val localAvatar = localUser["avatar"]

                Log.d("DemoApp", "onHostButtonClicked, testAlias = $testAlias, testName = $testName, testToken = $testToken")
                currentCallAlias = testAlias
                currentCallIsVideo = isVideoCall
                endCallSummaryShown = false
                engine?.let {
                    // Send data to Flutter before hand
                    // "quickom/conference" must match with channel in Flutter side
                    MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
                        "openConference",
                        mapOf(
                            "alias" to testAlias,
                            "name" to localName,
                            "token" to testToken,
                            "conferenceDomain" to conferenceDomain,
                            "storageDomain" to storageDomain,
                            "locale" to locale,
                            "avatar" to localAvatar,
                            "contactId" to "C001",
                            "contactList" to mockupContactList,
                            "remoteName" to remoteName,
                            "remoteAvatar" to remoteAvatar,
                            "groupName" to "Family Group",
                            "groupMember" to mockRemoteUsers.subList(0, 3),
                            "videoOnStarted" to isVideoCall,
                            "theme" to "light",
                            "support2K" to support2K,
                            "showVideoStats" to showVideoStats,
                            "logo" to DEMO_LOGO_URL,
                        )
                    )
                }

                // Open FlutterActivity using engine with data
                startActivity(
                    FlutterActivity
                        .withCachedEngine("quickom_engine_id")
                        .build(this@MainActivity)
                )
            } else {
                Toast.makeText(this@MainActivity, "Token and alias is required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun onJoinButtonClicked(alias: String, name: String, isVideoCall: Boolean, support2K: Boolean, showVideoStats: Boolean) {
        val engine = FlutterEngineCache.getInstance().get("quickom_engine_id")
//        val testAlias = "088zv";
//        val testName = "KinhChen";
        val conferenceDomain = "https://signal.quickom.com";
        val storageDomain = "https://signal.quickom.com";
//        val storageDomain = "https://storage.beowulfchain.com";
        val locale = "vi";

//        val testAlias = alias;
        val testAlias = "U9Qb1";
        val testName = name;

        if (testAlias.isNotEmpty()) {
            Log.d("DemoApp", "onHostButtonClicked, testAlias = $testAlias, testName = $testName")
            currentCallAlias = testAlias
            currentCallIsVideo = isVideoCall
            endCallSummaryShown = false
            engine?.let {
                // Send data to Flutter before hand
                // "quickom/conference" must match with channel in Flutter side
                MethodChannel(it.dartExecutor.binaryMessenger, "quickom/conference").invokeMethod(
                    "openConference",
                    mapOf(
                        "alias" to testAlias,
                        "name" to testName,
                        "conferenceDomain" to conferenceDomain,
                        "storageDomain" to storageDomain,
                        "locale" to locale,
                        "avatar" to "https://i.pravatar.cc/400?img=14",
                        "contactId" to "C002",
                        "contactList" to mockupContactList,
                        "remoteName" to "Kim Yến",
                        "remoteAvatar" to "https://i.pravatar.cc/400?img=36",
                        "groupName" to "Family Group",
                        "groupMember" to mockRemoteUsers.subList(0, 3),
                        "videoOnStarted" to isVideoCall,
                        "theme" to "light",
                        "support2K" to support2K,
                        "showVideoStats" to showVideoStats,
                        "logo" to DEMO_LOGO_URL,
                    )
                )
            }

            // Open FlutterActivity using engine with data
            startActivity(
                FlutterActivity
                    .withCachedEngine("quickom_engine_id")
                    .build(this)
            )
        }
        else {
            Toast.makeText(this@MainActivity, "Alias is required", Toast.LENGTH_SHORT).show();
        }
    }
}


class JsonBinService {
    private val client = OkHttpClient()

    // Thay bằng thông tin từ tài khoản JSONbin của bạn
    private val binId = "6a02ae07adc21f119a88e73c"
    private val apiKey = "\$2a\$10\$qCQqFLr1PHPdys8PfcD8VePPddlez/Sy.siIhIthT3jRmG0HxrS5u";

    suspend fun fetchToken(shortCode: String): String? = withContext(Dispatchers.IO) {
        val url = "https://api.jsonbin.io/v3/b/$binId/latest"

        val request = Request.Builder()
            .url(url)
            .addHeader("X-Master-Key", apiKey)
            .addHeader("X-Bin-Meta", "false") // Chỉ lấy nội dung record, không lấy meta data
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val jsonData = response.body?.string()
                    if (jsonData != null) {
                        val jsonObject = JSONObject(jsonData)
                        // Trả về token tương ứng với mã code, nếu không có trả về null
                        return@withContext if (jsonObject.has(shortCode)) {
                            jsonObject.getString(shortCode)
                        } else null
                    }
                }
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}