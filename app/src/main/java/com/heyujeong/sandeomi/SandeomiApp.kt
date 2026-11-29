package com.heyujeong.sandeomi

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** 앱의 최상위 화면: 권한, 화면 전환을 담당한다. */
@Composable
fun SandeomiApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current

    var hasAccess by remember { mutableStateOf(hasMediaAccess(context)) }
    var partialOnly by remember { mutableStateOf(hasOnlyPartialAccess(context)) }

    fun updateAccess() {
        hasAccess = hasMediaAccess(context)
        partialOnly = hasOnlyPartialAccess(context)
        if (hasAccess) vm.refresh()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { updateAccess() }

    LaunchedEffect(Unit) {
        if (!hasAccess) permissionLauncher.launch(requiredPermissions())
    }
    // 앱으로 돌아올 때마다 새 캡쳐 반영
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { updateAccess() }

    val session by vm.session.collectAsStateWithLifecycle()
    val viewer by vm.viewer.collectAsStateWithLifecycle()
    val showManage by vm.showManage.collectAsStateWithLifecycle()
    val route by vm.route.collectAsStateWithLifecycle()

    when {
        session != null -> SortingScreen(vm)
        viewer != null -> ViewerScreen(vm)
        showManage -> CategoryManageScreen(vm)
        !hasAccess -> PermissionScreen(
            onRequest = { permissionLauncher.launch(requiredPermissions()) },
            onOpenSettings = { openAppSettings(context) },
        )
        route == Route.Browse -> BrowseScreen(vm, partialOnly)
        else -> HomeScreen(vm, partialOnly)
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit, onOpenSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("산더미", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            "쌓인 캡쳐를 정리하려면 사진 접근 권한이 필요해요.\n사진은 기기 안에서만 처리하고 밖으로 보내지 않아요.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRequest) { Text("권한 허용") }
        TextButton(onClick = onOpenSettings) { Text("설정에서 직접 허용") }
    }
}
