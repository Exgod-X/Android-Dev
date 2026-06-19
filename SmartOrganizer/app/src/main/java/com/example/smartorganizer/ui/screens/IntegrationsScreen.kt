package com.example.smartorganizer.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smartorganizer.auth.GoogleAuthManager
import com.example.smartorganizer.ui.viewmodel.IntegrationsViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegrationsScreen(
    navController: NavController,
    viewModel: IntegrationsViewModel,
    googleAuthManager: GoogleAuthManager
) {
    val account by viewModel.signedInAccount.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                viewModel.setSignedInAccount(account)
            } catch (e: ApiException) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Integrations") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (account == null) {
                Button(
                    onClick = {
                        val client = googleAuthManager.getSignInClient()
                        launcher.launch(client.signInIntent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign in with Google")
                }
            } else {
                Text(
                    text = "Signed in as: ${account?.email}",
                    style = MaterialTheme.typography.bodyLarge
                )
                
                Button(
                    onClick = { viewModel.syncCalendar() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sync Calendar Events")
                }
                
                if (syncStatus.isNotEmpty()) {
                    Text(
                        text = syncStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = {
                        googleAuthManager.getSignInClient().signOut().addOnCompleteListener {
                            viewModel.setSignedInAccount(null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Sign out")
                }
            }
        }
    }
}
