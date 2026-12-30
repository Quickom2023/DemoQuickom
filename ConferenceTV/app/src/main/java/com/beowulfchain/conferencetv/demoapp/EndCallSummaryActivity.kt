package com.beowulfchain.conferencetv.demoapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.beowulfchain.conferencetv.demoapp.ui.theme.DemoAppTheme

/**
 * Màn hình tổng kết do app chủ tự làm, hiện sau khi SDK báo onEndConference.
 *
 * Được mở đè lên FlutterActivity (trước khi SDK đóng nó), nên người dùng đi thẳng
 * từ màn hình cuộc gọi sang màn hình này, không lộ màn hình chính ở giữa.
 */
class EndCallSummaryActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_ALIAS = "alias"
        private const val EXTRA_IS_VIDEO = "isVideo"
        private const val EXTRA_DURATION_MS = "durationMs"
        private const val EXTRA_REASON = "reason"

        fun newIntent(
            context: Context,
            alias: String,
            isVideoCall: Boolean,
            durationMs: Long,
            reason: String?,
        ): Intent = Intent(context, EndCallSummaryActivity::class.java)
            .putExtra(EXTRA_ALIAS, alias)
            .putExtra(EXTRA_IS_VIDEO, isVideoCall)
            .putExtra(EXTRA_DURATION_MS, durationMs)
            .putExtra(EXTRA_REASON, reason)
    }

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val alias = intent.getStringExtra(EXTRA_ALIAS) ?: ""
        val isVideoCall = intent.getBooleanExtra(EXTRA_IS_VIDEO, false)
        val durationMs = intent.getLongExtra(EXTRA_DURATION_MS, 0L)
        val reason = intent.getStringExtra(EXTRA_REASON)

        setContent {
            DemoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    EndCallSummaryScreen(
                        alias = alias,
                        isVideoCall = isVideoCall,
                        durationMs = durationMs,
                        reason = reason,
                        onClose = { finish() },
                    )
                }
            }
        }
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EndCallSummaryScreen(
    alias: String,
    isVideoCall: Boolean,
    durationMs: Long,
    reason: String?,
    onClose: () -> Unit,
) {
    val closeFocus = remember { FocusRequester() }
    val closeInteraction = remember { MutableInteractionSource() }
    val isCloseFocused by closeInteraction.collectIsFocusedAsState()

    // TV điều khiển bằng remote: đặt sẵn focus vào nút Đóng
    LaunchedEffect(Unit) { closeFocus.requestFocus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Cuộc gọi đã kết thúc",
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = endReasonText(reason),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = formatCallDuration(durationMs),
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Thời lượng",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        SummaryRow(label = "Phòng", value = alias.ifEmpty { "-" })
        SummaryRow(label = "Loại cuộc gọi", value = if (isVideoCall) "Gọi video" else "Gọi thoại")

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Blue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp),
            interactionSource = closeInteraction,
            modifier = Modifier
                .width(140.dp)
                .height(44.dp)
                .focusRequester(closeFocus)
                .then(
                    if (isCloseFocused) Modifier.border(4.dp, Color.Cyan, RoundedCornerShape(20.dp))
                    else Modifier
                )
        ) {
            Text("Đóng")
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Lý do SDK gửi kèm onEndConference -> câu hiển thị cho người dùng. */
private fun endReasonText(reason: String?): String = when (reason) {
    null, "" -> "Bạn đã rời cuộc gọi"
    "HOST_END" -> "Chủ phòng đã kết thúc cuộc gọi"
    "KICKED" -> "Bạn đã bị mời ra khỏi cuộc gọi"
    "NETWORK" -> "Cuộc gọi bị ngắt do mất kết nối mạng"
    "MICROPHONE_PERMISSION_DENIED" -> "Không vào được cuộc gọi vì chưa cấp quyền micro"
    else -> "Cuộc gọi đã kết thúc ($reason)"
}

/** 0 ms (bên kia chưa kết nối) -> "00:00"; dưới 1 giờ -> "mm:ss"; còn lại "h:mm:ss". */
private fun formatCallDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}
