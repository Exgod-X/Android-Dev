package com.example.smartorganizer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.smartorganizer.theme.AccentPrimary
import com.example.smartorganizer.theme.AccentSecondary
import com.example.smartorganizer.ui.components.PaymentItemCard
import com.example.smartorganizer.ui.components.TaskItemCard
import com.example.smartorganizer.ui.viewmodel.PaymentViewModel
import com.example.smartorganizer.ui.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    taskViewModel: TaskViewModel,
    paymentViewModel: PaymentViewModel
) {
    val activeTasks by taskViewModel.activeTasks.collectAsState()
    val upcomingPayments by paymentViewModel.upcomingPayments.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Organizer", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                SummaryCard(
                    taskCount = activeTasks.size,
                    paymentCount = upcomingPayments.size
                )
            }

            item {
                SectionHeader(title = "Actions")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ActionCard(
                        title = "Tasks",
                        subtitle = "${activeTasks.size} pending",
                        color = AccentPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("tasks") }
                    )
                    ActionCard(
                        title = "Payments",
                        subtitle = "${upcomingPayments.size} upcoming",
                        color = AccentSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("payments") }
                    )
                    ActionCard(
                        title = "Integrations",
                        subtitle = "Sync apps",
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("integrations") }
                    )
                }
            }

            item {
                SectionHeader(title = "Upcoming Payments")
                if (upcomingPayments.isEmpty()) {
                    Text("No upcoming payments.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                } else {
                    // Show top 3 payments
                    upcomingPayments.take(3).forEach { payment ->
                        PaymentItemCard(payment = payment)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            
            item {
                SectionHeader(title = "Today's Tasks")
                if (activeTasks.isEmpty()) {
                    Text("All caught up!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                } else {
                    activeTasks.take(3).forEach { task ->
                        TaskItemCard(task = task, onToggle = { taskViewModel.toggleTaskCompletion(it) })
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(taskCount: Int, paymentCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(AccentPrimary, AccentSecondary)
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(24.dp)
    ) {
        Column {
            Text("Overview", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("$taskCount", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text("Tasks", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$paymentCount", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text("Payments", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionCard(title: String, subtitle: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(120.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(12.dp).background(color, RoundedCornerShape(6.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), fontSize = 12.sp)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 16.dp),
        color = MaterialTheme.colorScheme.onBackground
    )
}
