package com.example.klspaint.ui

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import com.example.klspaint.viewmodel.KLSViewModel
import androidx.compose.runtime.getValue
import com.example.klspaint.viewmodel.AuthViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.example.klspaint.viewmodel.CloudViewModel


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
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background,
                    titleContentColor = onBackground,
                ),
                title = {
                    Text(
                        "My Drawings",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                                    authViewModel.signOut()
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
                            contentDescription = "Create new drawing"
                        )
                    }
                    IconButton(onClick = {
                        launcher.launch("image/*")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Open gallery",
                            tint = onBackground,
                            modifier = Modifier.size(48.dp)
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
            modifier = Modifier.fillMaxWidth()
                .padding(innerPadding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),

            ) {
            Spacer(modifier = Modifier.height(20.dp))

            //Display saved drawings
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
                            Button(
                                onClick = {
                                    if(authViewModel.currentUser == null) {
                                        myNavController.navigate("login")
                                    }
                                    else {
                                        cloudViewModel.saveToCloud(drawing.name, drawing.imagePath)
                                    }
                                }, colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black
                                ), modifier = Modifier
                                    .semantics {
                                        contentDescription = "Backup drawing ${drawing.id}"
                                    }
                            ) {
                                Text("Backup")
                            }
                            Button(
                                onClick = {
                                    klsViewModel.shareDrawing(drawing)
                                }, colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black
                                ), modifier = Modifier
                                    .semantics {
                                        contentDescription = "Share drawing ${drawing.id}"
                                    }
                            ) {
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }
    }
        }