package com.gestorplus.appgestor.presentation.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gestorplus.appgestor.data.datasource.FirebaseManager
import com.gestorplus.appgestor.presentation.booking.components.CalendarComponent
import com.gestorplus.appgestor.presentation.booking.components.TimeSlotSection
import com.gestorplus.appgestor.presentation.booking.theme.BookingTheme
import com.gestorplus.appgestor.presentation.booking.theme.SelectedBlue
import com.gestorplus.appgestor.presentation.booking.theme.TextSecondary
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    viewModel: BookingViewModel = androidx.lifecycle.viewmodel.compose.viewModel { BookingViewModel() },
    onOpenForm: () -> Unit = {},
    firebaseManager: FirebaseManager = koinInject()
) {
    val state by viewModel.state.collectAsState()
    
    // Obtenemos el título desde Firebase Remote Config
    // Cambiado de "welcome_message" a "welcome_text" según tu captura de Firebase
    var remoteTitle by remember { mutableStateOf("Select Date & Time") }

    LaunchedEffect(Unit) {
        if (firebaseManager.fetchAndActivate()) {
            val message = firebaseManager.getString("welcome_text")
            if (message.isNotEmpty()) {
                remoteTitle = message
            }
        }
    }

    BookingTheme {
        Scaffold(
            topBar = {
                BookingTopBar(
                    title = remoteTitle,
                    onBack = { viewModel.onEvent(BookingEvent.OnBackClicked) }
                )
            },
            bottomBar = {
                BookingBottomBar(
                    selectedDate = "Oct ${state.selectedDate}",
                    selectedTime = state.selectedTimeSlot,
                    onConfirm = { viewModel.onEvent(BookingEvent.OnConfirmBooking) }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onOpenForm,
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    text = { Text("Registrar Datos") },
                    containerColor = SelectedBlue,
                    contentColor = Color.White
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                
                ProgressIndicator()

                Spacer(modifier = Modifier.height(24.dp))

                CalendarComponent(
                    selectedDate = state.selectedDate,
                    month = state.selectedMonth,
                    onDateSelected = { viewModel.onEvent(BookingEvent.OnDateSelected(it)) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Available Time Slots",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Thursday, October 5",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                    
                    Surface(
                        color = SelectedBlue.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SelectedBlue)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("EST", color = SelectedBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TimeSlotSection(
                    title = "MORNING",
                    slots = state.timeSlotsMorning,
                    selectedSlot = state.selectedTimeSlot,
                    onSlotSelected = { viewModel.onEvent(BookingEvent.OnTimeSlotSelected(it)) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                TimeSlotSection(
                    title = "AFTERNOON",
                    slots = state.timeSlotsAfternoon,
                    selectedSlot = state.selectedTimeSlot,
                    onSlotSelected = { viewModel.onEvent(BookingEvent.OnTimeSlotSelected(it)) }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingTopBar(title: String, onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

@Composable
fun ProgressIndicator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val isActive = index == 1
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isActive) SelectedBlue else Color.White.copy(alpha = 0.2f))
            )
        }
    }
}

@Composable
fun BookingBottomBar(
    selectedDate: String,
    selectedTime: String?,
    onConfirm: () -> Unit
) {
    Surface(
        color = Color(0xFF0F172A),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Selected Slot", color = TextSecondary, fontSize = 12.sp)
                Text(
                    "$selectedDate, ${selectedTime ?: "Select a slot"}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = SelectedBlue),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Confirm Booking", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
