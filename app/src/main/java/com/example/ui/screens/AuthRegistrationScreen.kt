package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.RankBadge
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthRegistrationScreen(
    profile: PlayerProfileEntity,
    onSubmitRegistration: (firstName: String, surname: String, dob: String) -> Unit,
    onLoginExisting: () -> Unit
) {
    val accent = LocalSystemAccent.current
    var firstName by rememberSaveable { mutableStateOf(profile.firstName) }
    var surname by rememberSaveable { mutableStateOf(profile.surname) }
    var dateOfBirth by rememberSaveable { mutableStateOf(profile.dateOfBirth) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hunter_crest),
                contentDescription = "Hunter System Crest",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .border(2.dp, accent, CircleShape)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "[SYSTEM // V2.0 AWAKENING]",
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "HUNTER REGISTRATION",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (profile.level > 1 || profile.slCoins != 100) {
                    "Complete your V2.0 Hunter Awakening profile. Your existing Level, EXP, SL Coins, Inventory, and History will be preserved."
                } else {
                    "Initialize your personal Hunter profile to enter the System."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // If user already registered previously and logged out, show quick re-login card
            if (profile.isRegistered) {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GoldCoin.copy(alpha = 0.7f),
                    animateBorder = true,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RankBadge(rankCode = profile.currentRankCode, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SAVED HUNTER PROFILE", style = MaterialTheme.typography.labelSmall, color = GoldCoin)
                            Text(
                                text = "${profile.firstName} ${profile.surname}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Level ${profile.level} • ${profile.slCoins} SL Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    HoloPrimaryButton(
                        text = "LOGIN / AWAKEN",
                        onClick = onLoginExisting,
                        accentColor = GoldCoin,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "relogin_awaken_button"
                    )
                }
            } else {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accent.copy(alpha = 0.65f),
                    animateBorder = true,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = {
                            if (it.length <= 24) firstName = it
                            validationError = null
                        },
                        label = { Text("First Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = accent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = HoloBorderDim,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = accent,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_first_name_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = surname,
                        onValueChange = {
                            if (it.length <= 24) surname = it
                            validationError = null
                        },
                        label = { Text("Surname") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = accent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = HoloBorderDim,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = accent,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_surname_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = dateOfBirth,
                            onValueChange = {
                                if (it.length <= 10) dateOfBirth = it
                                validationError = null
                            },
                            label = { Text("Date of Birth (MM/DD/YYYY)") },
                            placeholder = { Text("e.g. 05/14/1998") },
                            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accent) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = HoloBorderDim,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = accent,
                                unfocusedLabelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("register_dob_input")
                        )

                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                .testTag("open_dob_picker_button")
                        ) {
                            Text("PICK", style = MaterialTheme.typography.labelMedium, color = accent)
                        }
                    }

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = PenaltyCrimson
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelNavyElevated)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Local Hunter Profile stored on this device. Your Date of Birth is masked and never shared publicly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    HoloPrimaryButton(
                        text = "LOGIN / AWAKEN",
                        onClick = {
                            val f = firstName.trim()
                            val s = surname.trim()
                            val d = dateOfBirth.trim()
                            when {
                                f.isEmpty() -> validationError = "Please enter your First Name."
                                s.isEmpty() -> validationError = "Please enter your Surname."
                                d.length < 6 -> validationError = "Please enter or pick a valid Date of Birth."
                                else -> onSubmitRegistration(f, s, d)
                            }
                        },
                        accentColor = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        testTag = "login_awaken_button"
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("MM/dd/yyyy", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            dateOfBirth = fmt.format(Date(millis))
                            validationError = null
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("CONFIRM", color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
