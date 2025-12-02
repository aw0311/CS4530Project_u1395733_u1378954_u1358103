package com.example.drawingapplication.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drawingapplication.room.DrawingEntity
import com.example.drawingapplication.viewmodel.MainScreenViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import com.example.drawingapplication.authentication.AuthManager
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import com.example.drawingapplication.datamodels.CloudDrawing

@Composable
fun MainScreen(
    viewModel: MainScreenViewModel,
    onNewDrawing: () -> Unit,
    onDrawingClick: (String) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val authManager = remember { AuthManager() }
    val userDrawings by viewModel.userDrawings.collectAsState()
    val currentUser by authManager.currentUser.collectAsState()
    val cloudDrawings by viewModel.cloudDrawings.collectAsState()
    val isLoadingCloud by viewModel.isLoadingCloud.collectAsState()
    val cloudError by viewModel.cloudError.collectAsState()

    val sharedByMe by viewModel.sharedByMe.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var drawingToDelete by remember { mutableStateOf<DrawingEntity?>(null) }

    var showCloudDeleteDialog by remember { mutableStateOf(false) }
    var cloudDrawingToDelete by remember { mutableStateOf<CloudDrawing?>(null) }

    var showSharedDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            viewModel.refreshCloudDrawings()
            viewModel.loadSharedByMe(currentUser!!.uid)
            viewModel.loadSharedWithMe(currentUser!!.email!!)
        }
    }

    LaunchedEffect(sharedByMe) {
        sharedByMe.forEach { d ->
            Log.d("DEBUG", "SharedWithMe: id=${d.id} name='${d.name}' userEmail='${d.userEmail}'")
        }
    }

    LaunchedEffect(cloudError) {
        cloudError?.let { Log.e("MainScreen", "Cloud error: $it") }
    }

    // Local delete dialog
    if (showDeleteDialog && drawingToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Drawing") },
            text = { Text("Are you sure you want to delete \"${drawingToDelete!!.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteDrawing(drawingToDelete!!)
                    showDeleteDialog = false
                    drawingToDelete = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    drawingToDelete = null
                }) { Text("Cancel") }
            }
        )
    }

    // Cloud delete dialog
    if (showCloudDeleteDialog && cloudDrawingToDelete != null) {
        AlertDialog(
            onDismissRequest = { showCloudDeleteDialog = false },
            title = { Text("Delete Cloud Drawing") },
            text = { Text("Are you sure you want to delete \"${cloudDrawingToDelete!!.name}\" from the cloud?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCloudDrawing(cloudDrawingToDelete!!)
                    showCloudDeleteDialog = false
                    cloudDrawingToDelete = null
                }) { Text("Delete from Cloud", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCloudDeleteDialog = false
                    cloudDrawingToDelete = null
                }) { Text("Cancel") }
            }
        )
    }

    // Shared delete dialog
    if (showSharedDeleteDialog && cloudDrawingToDelete != null) {
        AlertDialog(
            onDismissRequest = { showSharedDeleteDialog = false },
            title = { Text("Delete Shared Drawing") },
            text = { Text("Are you sure you want to delete \"${cloudDrawingToDelete!!.name}\"? This will remove it for everyone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSharedDrawing(cloudDrawingToDelete!!)
                    showSharedDeleteDialog = false
                    cloudDrawingToDelete = null
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSharedDeleteDialog = false
                    cloudDrawingToDelete = null
                }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .padding(top = 110.dp, start = 10.dp, end = 10.dp)
            .fillMaxSize()
    ) {
        // User info and sign out
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = currentUser?.email ?: "Please sign in",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 15.dp)
                )
                if (currentUser != null) {
                    Text(
                        text = "${cloudDrawings.size} cloud drawings",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 15.dp, top = 2.dp)
                    )
                }
            }
            Button(onClick = {
                authManager.signOut()
                onSignOut()
            }, modifier = Modifier.padding(end = 15.dp)) {
                Text("Sign Out")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // New drawing button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(onClick = { onNewDrawing() }) { Text("Create New Drawing") }
        }

        if (currentUser != null) {
            CloudSyncSection(
                isLoadingCloud = isLoadingCloud,
                cloudError = cloudError,
                cloudDrawingsCount = cloudDrawings.size,
                onRefresh = { viewModel.refreshCloudDrawings() },
                onSyncAll = { viewModel.syncAllDrawings() },
                onClearError = { viewModel.clearCloudError() },
                modifier = Modifier.padding(top = 20.dp)
            )
        }

        if (currentUser != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 20.dp),
                contentPadding = PaddingValues(bottom = 50.dp)
            ) {
                item {
                    CloudDrawingsSection(
                        cloudDrawings = cloudDrawings,
                        isLoadingCloud = isLoadingCloud,
                        onEditClick = { onDrawingClick(it) },
                        onDeleteClick = { cloudDrawing ->
                            cloudDrawingToDelete = cloudDrawing
                            showCloudDeleteDialog = true
                        }
                    )
                }
                item {
                    LocalDrawingsSection(
                        userDrawings = userDrawings,
                        currentUser = currentUser,
                        cloudDrawings = cloudDrawings,
                        onEditClick = { onDrawingClick(it) },
                        onDeleteClick = { drawing ->
                            drawingToDelete = drawing
                            showDeleteDialog = true
                        }
                    )
                }
                item {
                    SharedByMeSection(
                        sharedByMe = viewModel.sharedByMe.collectAsState().value,
                        currentUser = currentUser,
                        onEditClick = { onDrawingClick(it) },
                        onDeleteClick = { drawing ->
                            cloudDrawingToDelete = drawing
                            showSharedDeleteDialog = true
                        }
                    )
                }
                item {
                    SharedWithMeSection(
                        currentUser = currentUser,
                        sharedWithMe = viewModel.sharedWithMe.collectAsState().value,
                        onEditClick = { onDrawingClick(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun CloudSyncSection(
    isLoadingCloud: Boolean,
    cloudError: String?,
    cloudDrawingsCount: Int,
    onRefresh: () -> Unit,
    onSyncAll: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (cloudError != null) Icons.Default.Error else Icons.Default.CloudSync,
                    contentDescription = "Cloud Sync",
                    tint = if (cloudError != null) Color.Red else Color(0xFF2E7D32),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cloud Backup",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    Text(
                        text = if (cloudError != null) "Sync error" else "$cloudDrawingsCount drawings in cloud",
                        fontSize = 12.sp,
                        color = if (cloudError != null) Color.Red else Color.Gray
                    )
                }

                if (isLoadingCloud) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Button(
                        onClick = onRefresh,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Refresh")
                    }
                }
            }

            if (cloudError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = cloudError,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onClearError,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear Error")
                }
            } else if (!isLoadingCloud) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onSyncAll,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync All Drawings")
                }
            }

            if (isLoadingCloud) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun CloudDrawingsSection(
    cloudDrawings: List<CloudDrawing>,
    isLoadingCloud: Boolean,
    onEditClick: (String) -> Unit,
    onDeleteClick: (CloudDrawing) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { isExpanded = !isExpanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "MY CLOUD DRAWINGS (${cloudDrawings.size})",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (isLoadingCloud && cloudDrawings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Loading cloud drawings...")
                    }
                }
            } else if (cloudDrawings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "No cloud drawings",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No cloud drawings yet",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Save drawings to cloud from the drawing screen",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(max = 400.dp), // Limit height when expanded
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cloudDrawings) { cloudDrawing ->
                        CloudDrawingItem(
                            cloudDrawing = cloudDrawing,
                            onEditClick = { onEditClick(cloudDrawing.name) },
                            onDeleteClick = { onDeleteClick(cloudDrawing) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocalDrawingsSection(
    userDrawings: List<DrawingEntity>,
    currentUser: Any?,
    cloudDrawings: List<CloudDrawing>,
    onEditClick: (String) -> Unit,
    onDeleteClick: (DrawingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { isExpanded = !isExpanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "MY LOCAL DRAWINGS (${userDrawings.size})",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (currentUser == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Please sign in",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please sign in to view your drawings",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else if (userDrawings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No drawings yet.",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Create a new drawing to get started!",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(max = 400.dp), // Limit height when expanded
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(userDrawings) { drawing ->
                        LocalDrawingItem(
                            drawing = drawing,
                            cloudDrawings = cloudDrawings,
                            onEditClick = { onEditClick(drawing.name) },
                            onDeleteClick = { onDeleteClick(drawing) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SharedByMeSection(
    sharedByMe: List<CloudDrawing>,
    currentUser: Any?,
    onEditClick: (String) -> Unit,
    onDeleteClick: (CloudDrawing) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }

    Column(modifier = modifier) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { isExpanded = !isExpanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "SHARED BY ME (${sharedByMe.size})",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            when {
                currentUser == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = "Please sign in",
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Please sign in to view your shared drawings",
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
                sharedByMe.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "You haven't shared any drawings yet.",
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "Share a drawing to get started!",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
                else -> {
                    // Show list of shared drawings
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(sharedByMe) { drawing ->
                            SharedByMeDrawingItem(
                                cloudDrawing = drawing,
                                onEditClick = { onEditClick(drawing.name) },
                                onDeleteClick = { onDeleteClick(drawing) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SharedWithMeSection(
    currentUser: Any?,
    sharedWithMe: List<CloudDrawing>,
    onEditClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { isExpanded = !isExpanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "SHARED WITH ME (${sharedWithMe.size})",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (currentUser == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Please sign in",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please sign in to view drawings shared with you",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else if (sharedWithMe.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No drawings have been shared with you yet.",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sharedWithMe) { cloudDrawing ->
                        SharedWithMeDrawingItem(
                            cloudDrawing = cloudDrawing,
                            onEditClick = { onEditClick(cloudDrawing.name) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SharedWithMeDrawingItem(cloudDrawing: CloudDrawing, onEditClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Cloud,
            contentDescription = "Cloud",
            tint = Color.Blue,
            modifier = Modifier.padding(end = 12.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cloudDrawing.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Shared by ${cloudDrawing.userEmail}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        Button(onClick = onEditClick, modifier = Modifier.height(36.dp)) {
            Text("Open")
        }
    }
}

@Composable
fun SharedByMeDrawingItem(
    cloudDrawing: CloudDrawing,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Cloud,
                contentDescription = "Cloud",
                tint = Color.Blue,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cloudDrawing.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Shared to ${cloudDrawing.userEmail}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEditClick, modifier = Modifier.height(36.dp)) {
                    Text("Open")
                }
                Button(
                    onClick = onDeleteClick,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
fun CloudDrawingItem(
    cloudDrawing: CloudDrawing,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Cloud,
                contentDescription = "Cloud",
                tint = Color.Blue,
                modifier = Modifier.padding(end = 12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = cloudDrawing.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cloud • ${java.text.SimpleDateFormat("MMM dd, yyyy").format(java.util.Date(cloudDrawing.timestamp))}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEditClick,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Open")
                }
                Button(
                    onClick = onDeleteClick,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
fun LocalDrawingItem(
    drawing: DrawingEntity,
    cloudDrawings: List<CloudDrawing>,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isInCloud = drawing.isSynced || cloudDrawings.any { it.localDrawingId == drawing.id }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isInCloud) Color(0xFFF0F8FF) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isInCloud) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "In Cloud",
                    tint = Color.Green,
                    modifier = Modifier.padding(end = 12.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Storage,
                    contentDescription = "Local Only",
                    tint = Color.Gray,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = drawing.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Local${if (isInCloud) " • Synced" else ""} • ${java.text.SimpleDateFormat("MMM dd, yyyy").format(java.util.Date(drawing.timestamp))}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEditClick,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Edit")
                }
                Button(
                    onClick = onDeleteClick,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            }
        }
    }
}