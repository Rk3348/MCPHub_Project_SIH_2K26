package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FarmerProfile
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight

@Composable
fun LoginScreen(
    onNavigate: (MCPHubScreen) -> Unit,
    onLoginSuccess: (FarmerProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var mobileNumber by remember { mutableStateOf("9876543210") }
    var otpOrPassword by remember { mutableStateOf("1234") }
    var useOtpMode by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Branding Logo
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ForestGreenDark),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🌾", fontSize = 32.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Welcome to MCPHub",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreenDark
        )

        Text(
            text = "AI Crop Price & Mandi Intelligence Portal",
            fontSize = 13.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Login Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Toggle Login Mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(4.dp)
                ) {
                    Surface(
                        onClick = { useOtpMode = true },
                        shape = RoundedCornerShape(8.dp),
                        color = if (useOtpMode) ForestGreenPrimary else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "OTP Login",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (useOtpMode) Color.White else Color(0xFF64748B)
                            )
                        }
                    }

                    Surface(
                        onClick = { useOtpMode = false },
                        shape = RoundedCornerShape(8.dp),
                        color = if (!useOtpMode) ForestGreenPrimary else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Password / PIN",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!useOtpMode) Color.White else Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Registered Mobile Number",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreenDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it },
                    leadingIcon = {
                        Text(
                            text = "+91 ",
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenPrimary,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    },
                    placeholder = { Text("Enter 10-digit mobile number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreenPrimary,
                        unfocusedBorderColor = CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_mobile_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (useOtpMode) "4-Digit OTP" else "Farmer PIN / Password",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreenDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = otpOrPassword,
                    onValueChange = { otpOrPassword = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = ForestGreenPrimary
                        )
                    },
                    visualTransformation = if (useOtpMode) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                    placeholder = { Text(if (useOtpMode) "Enter OTP (e.g. 1234)" else "Enter 4-digit PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreenPrimary,
                        unfocusedBorderColor = CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_otp_input")
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onLoginSuccess(
                            FarmerProfile(
                                name = "Ramesh Patel",
                                phone = "+91 $mobileNumber",
                                state = "Maharashtra",
                                district = "Nashik",
                                village = "Pimpalgaon",
                                landSizeAcres = 8.5,
                                primaryCrops = listOf("Red Onion", "Tomato", "Soybean", "Wheat"),
                                preferredMandi = "Lasalgaon Mandi"
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_submit_btn")
                ) {
                    Text(
                        text = "Login to MCPHub",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Demo Presets Section
        Text(
            text = "⚡ QUICK DEMO FARMER PROFILES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DemoFarmerChip(
                name = "Ramesh (Nashik)",
                crop = "Onion & Tomato",
                onClick = {
                    onLoginSuccess(
                        FarmerProfile(
                            name = "Ramesh Patel",
                            phone = "+91 98765 43210",
                            state = "Maharashtra",
                            district = "Nashik",
                            landSizeAcres = 8.5,
                            primaryCrops = listOf("Red Onion", "Tomato", "Soybean"),
                            preferredMandi = "Lasalgaon Mandi"
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            )

            DemoFarmerChip(
                name = "Gurpreet (Punjab)",
                crop = "Wheat & Rice",
                onClick = {
                    onLoginSuccess(
                        FarmerProfile(
                            name = "Gurpreet Singh",
                            phone = "+91 98123 76543",
                            state = "Punjab",
                            district = "Ludhiana",
                            landSizeAcres = 14.0,
                            primaryCrops = listOf("Wheat", "Basmati Rice", "Mustard"),
                            preferredMandi = "Khanna Grain Market"
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sign Up redirection
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "New to MCPHub?",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Create Account",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary,
                modifier = Modifier
                    .clickable { onNavigate(MCPHubScreen.SIGNUP) }
                    .testTag("login_to_signup_link")
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Security Assurance
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF1F5F9))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = ForestGreenPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Government Mandi Data Sync • SSL 256-Bit Encrypted",
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun DemoFarmerChip(
    name: String,
    crop: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
            Text(text = crop, fontSize = 10.sp, color = ForestGreenPrimary)
        }
    }
}
