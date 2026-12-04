package com.example.klspaint.ui

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AttachEmail
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.klspaint.ui.theme.Background
import com.example.klspaint.ui.theme.onBackground
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.klspaint.model.KLSDrawing
import com.example.klspaint.ui.theme.Emphasis
import com.example.klspaint.ui.theme.Surface
import com.example.klspaint.ui.theme.onEmphasis
import com.example.klspaint.viewmodel.AuthViewModel
import com.example.klspaint.viewmodel.CloudViewModel
import com.example.klspaint.viewmodel.KLSViewModel
import androidx.compose.ui.platform.LocalContext


@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainWindow(
    klsViewModel: KLSViewModel,
    cloudViewModel: CloudViewModel,
    myNavController: NavHostController,
    authViewModel: AuthViewModel
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val options = listOf("Local", "Cloud", "Shared\nBy Me", "Shared\nWith Me")
    var showShareDialog by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var drawingToShareTitle by remember { mutableStateOf("") }
    var drawingToShareImagePath by remember { mutableStateOf("") }


    // display feedback for cloud operations
    val context = LocalContext.current
    LaunchedEffect(cloudViewModel.message) {
        android.util.Log.d("CloudFeedback", "Message: ${cloudViewModel.message}")


        if (cloudViewModel.message.isNotBlank()) {
            android.widget.Toast.makeText(
                context, cloudViewModel.message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    // get saved drawings from Room
    val drawings by klsViewModel.allDrawings.collectAsStateWithLifecycle()

    // opens media gallery to select an image
    val launcher = rememberLauncherForActivityResult(
        contract =
            ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            klsViewModel.importImage(it)
            myNavController.navigate("canvas")
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    Scaffold(
        containerColor = Surface,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background,
                    titleContentColor = onBackground,
                ),
                title = {
                    Text(
                        "KLSPaint",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 28.sp,
                        fontWeight = FontWeight(700)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (authViewModel.currentUser == null) {
                            DropdownMenuItem(
                                text = { Text( "Sign In / Sign Up") },
                                onClick = {
                                    menuExpanded = false
                                    myNavController.navigate("login")
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = {
                                    Text(authViewModel.currentUser?.email ?: "")
                                },
                                onClick = {},
                                enabled = false
                            )

                            DropdownMenuItem(
                                text = { Text("Sign Out") },
                                onClick = {
                                    authViewModel.signOut {cloudViewModel.resetState()}
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        klsViewModel.createNewDrawing()
                        myNavController.navigate("canvas")
                    }) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Create new drawing",
                            tint = onBackground
                        )
                    }
                    IconButton(onClick = {
                        launcher.launch("image/*")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Open gallery",
                            tint = onBackground,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
//        floatingActionButton = {
//            FloatingActionButton(onClick = { presses++ }) {
//                Icon(Icons.Default.Add, contentDescription = "Add")
//            }
//        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Surface)
                .padding(innerPadding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            Alignment.CenterHorizontally
            ) {
            Spacer(modifier = Modifier.height(20.dp))


            SingleChoiceSegmentedButtonRow(modifier = Modifier.height(IntrinsicSize.Max)) {
                options.forEachIndexed { index, label ->
                    SegmentedButton(
                        modifier = Modifier.fillMaxHeight(),
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size,
                        ),
                        onClick = { selectedIndex = index },
                        selected = index == selectedIndex,
                        label = { Text(label) },
                        // for custom styling
                        colors = SegmentedButtonColors(
                            activeContainerColor = Emphasis,
                            activeContentColor = onEmphasis,
                            activeBorderColor = onEmphasis,
                            inactiveContainerColor = Surface,
                            inactiveContentColor = Color.Black,
                            inactiveBorderColor = Color.Black,
                            disabledActiveContainerColor = Color.LightGray,
                            disabledActiveContentColor = Color.DarkGray,
                            disabledActiveBorderColor = Color.DarkGray,
                            disabledInactiveContainerColor = Color.LightGray,
                            disabledInactiveContentColor = Color.DarkGray,
                            disabledInactiveBorderColor = Color.DarkGray
                        )
                    )
                }
            }
            //Display local drawings
            if (selectedIndex == 0){
                for (drawing in drawings) {
                    if (drawing != null) {
                        Button(
                            onClick = {
                                klsViewModel.loadDrawing(drawing)
                                myNavController.navigate("canvas")
                            }, colors = ButtonDefaults.buttonColors(
                                containerColor = Background,
                                contentColor = onBackground
                            ), modifier = Modifier
                                .fillMaxWidth()
                                .semantics {
                                    contentDescription = "Drawing ${drawing.id}"
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(drawing.name, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            if (authViewModel.currentUser == null) {
                                                myNavController.navigate("login")
                                            } else {
                                                cloudViewModel.saveToCloud(drawing.name, drawing.imagePath)
                                                selectedIndex = 1
                                            }
                                        }, colors = ButtonDefaults.buttonColors(
                                            containerColor = Emphasis,
                                            contentColor = onEmphasis
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                                            .semantics {
                                                contentDescription = "Backup drawing ${drawing.id}"
                                            }
                                    ) {
                                        Text("Backup", fontSize = 14.sp)
                                    }
                                    Button(
                                        onClick = {
                                            if (authViewModel.currentUser == null) {
                                                myNavController.navigate("login")
                                            } else {
                                                drawingToShareTitle = drawing.name
                                                drawingToShareImagePath = drawing.imagePath
                                                showShareDialog = true
                                            }
                                        }, colors = ButtonDefaults.buttonColors(
                                            containerColor = Emphasis,
                                            contentColor = onEmphasis
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                                            .semantics {
                                                contentDescription = "Share drawing: ${drawing.id}"
                                            }
                                    ) {
                                        Text("Share", fontSize = 14.sp)
                                    }
                                    IconButton(onClick = {
                                        klsViewModel.shareDrawing(drawing)
                                    }) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "Share drawing to apps",
                                            tint = onBackground,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Display cloud drawings
            else if (selectedIndex == 1) {
                LaunchedEffect(selectedIndex) {
                    cloudViewModel.getCloudImages()
                }

                if (authViewModel.currentUser == null) {
                    myNavController.navigate("login")
                } else {
                    if (cloudViewModel.cloudSnapshot == null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator()
                    } else if (cloudViewModel.cloudSnapshot?.documents.isNullOrEmpty()) {
                        Text(text = cloudViewModel.dataString.ifEmpty { "No cloud drawings found" })
                    } else {
                        cloudViewModel.cloudSnapshot?.documents?.forEach { drawing ->
                            val title = drawing.getString("title") ?: "Untitled"
                            val imageId = drawing.id
                            // TODO: setup firebase storage to use this code
                            val imageUrl = drawing.getString("imageUrl") ?: ""
                            val cloudDrawing = KLSDrawing(
                                imagePath = imageUrl,
                                name = title
                            )

                            Button(
                                onClick = {
                                    klsViewModel.loadDrawingCloud(cloudDrawing)
                                    myNavController.navigate("canvas")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Background,
                                    contentColor = onBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        contentDescription = "Cloud drawing $title"
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(title, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                if (authViewModel.currentUser == null) {
                                                    myNavController.navigate("login")
                                                } else {
                                                    drawingToShareTitle = title
                                                    drawingToShareImagePath = imageUrl
                                                    showShareDialog = true
                                                }
                                            }, colors = ButtonDefaults.buttonColors(
                                                containerColor = Emphasis,
                                                contentColor = onEmphasis
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                                                .semantics {
                                                    contentDescription = "Share drawing: ${drawing.id}"
                                                }
                                        ) {
                                            Text("Share", fontSize = 14.sp)
                                        }
                                        IconButton(onClick = {
                                            klsViewModel.shareDrawing(KLSDrawing(name = title, imagePath = ""))
                                        }) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = "Share drawing to apps",
                                                tint = onBackground,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Shared By Me
            else if (selectedIndex == 2) {
                LaunchedEffect(selectedIndex) {
                    cloudViewModel.getSharedImages()
                }

                if (authViewModel.currentUser == null) {
                    myNavController.navigate("login")
                } else {
                    if (cloudViewModel.sharedBySnapshot == null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator()
                    } else if (cloudViewModel.sharedBySnapshot?.documents.isNullOrEmpty()) {
                        Text(text = cloudViewModel.dataString.ifEmpty { "No shared drawings found" })
                    } else {
                        cloudViewModel.sharedBySnapshot?.documents?.forEach { drawing ->
                            val title = drawing.getString("title") ?: "Untitled"
                            val receiverEmail = drawing.getString("receiverEmail")
                            val imageUrl = drawing.getString("imageUrl") ?: ""
                            val cloudDrawing = KLSDrawing(
                                imagePath = imageUrl,
                                name = title
                            )

                            Button(
                                onClick = {
                                    klsViewModel.loadDrawingCloud(cloudDrawing)
                                    myNavController.navigate("canvas")

                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Background,
                                    contentColor = onBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        contentDescription = "Shared drawing $title"
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(title, fontSize = 24.sp)
                                        Text("Shared to: $receiverEmail", fontSize = 12.sp, color = onBackground)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Button(
                                        onClick = {
                                            cloudViewModel.unshareDrawing(drawing.id)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Emphasis,
                                            contentColor = onEmphasis
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                                            .semantics {
                                                contentDescription = "Unshare drawing $title"
                                            }
                                    ) {
                                        Text("Unshare", fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Shared With Me
            else if (selectedIndex == 3) {
                LaunchedEffect(selectedIndex) {
                    cloudViewModel.getSharedImages()
                }

                if (authViewModel.currentUser == null) {
                    myNavController.navigate("login")
                } else {
                    if (cloudViewModel.sharedWithSnapshot == null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator()
                    } else if (cloudViewModel.sharedWithSnapshot?.documents.isNullOrEmpty()) {
                        Text(text = cloudViewModel.dataString.ifEmpty { "No shared drawings found" })
                    } else {
                        cloudViewModel.sharedWithSnapshot?.documents?.forEach { drawing ->
                            val title = drawing.getString("title") ?: "Untitled"
                            val senderEmail = drawing.getString("senderEmail")
                            val imageUrl = drawing.getString("imageUrl") ?: ""
                            val cloudDrawing = KLSDrawing(
                                imagePath = imageUrl,
                                name = title
                            )

                            Button(
                                onClick = {
                                    android.util.Log.d("CloudDrawing", "Shared drawing clicked")
                                    klsViewModel.loadDrawingCloud(cloudDrawing)
                                    myNavController.navigate("canvas")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Background,
                                    contentColor = onBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        contentDescription = "Shared drawing $title"
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(title, fontSize = 24.sp)
                                        Text("Shared by: $senderEmail", fontSize = 12.sp, color = onBackground)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Button(
                                        onClick = {
                                            klsViewModel.shareDrawing(KLSDrawing(name = title, imagePath = ""))
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Emphasis,
                                            contentColor = onEmphasis
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                                            .semantics {
                                                contentDescription = "Share drawing $title"
                                            }
                                    ) {
                                        Text("Share", fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("Share to Person (Email)") },
            containerColor = Background,
            text = {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("email@example.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (emailInput.isNotBlank()) {
                            val titleToShare = drawingToShareTitle.ifBlank { "Untitled" }
                            val pathToShare = drawingToShareImagePath
                            showShareDialog = false
                            cloudViewModel.shareToCloud(titleToShare, pathToShare, emailInput.trim())
                            emailInput = ""
                        }
                    },
                    enabled = emailInput.isNotBlank()
                ) {
                    Text("Done")
                }
            },
            dismissButton = {
                Button(onClick = { showShareDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
