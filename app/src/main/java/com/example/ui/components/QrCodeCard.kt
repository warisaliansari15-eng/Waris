package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenPrimaryContainer

@Composable
fun QrCodeCanvas(
    modifier: Modifier = Modifier,
    amount: Int? = null
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(3.dp, GreenPrimary, RoundedCornerShape(16.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val numCells = 21
            val cellSize = width / numCells

            // Outer quiet zone / background white
            drawRect(Color.White, size = size)

            // Draw deterministic QR pattern grid
            val pattern = arrayOf(
                intArrayOf(1,1,1,1,1,1,1,0,1,0,1,0,1,0,1,1,1,1,1,1,1),
                intArrayOf(1,0,0,0,0,0,1,0,0,1,0,1,0,0,1,0,0,0,0,0,1),
                intArrayOf(1,0,1,1,1,0,1,0,1,1,0,0,1,0,1,0,1,1,1,0,1),
                intArrayOf(1,0,1,1,1,0,1,0,0,0,1,1,0,0,1,0,1,1,1,0,1),
                intArrayOf(1,0,1,1,1,0,1,0,1,0,1,0,1,0,1,0,1,1,1,0,1),
                intArrayOf(1,0,0,0,0,0,1,0,0,1,0,0,0,0,1,0,0,0,0,0,1),
                intArrayOf(1,1,1,1,1,1,1,0,1,0,1,0,1,0,1,1,1,1,1,1,1),
                intArrayOf(0,0,0,0,0,0,0,0,1,1,0,1,0,0,0,0,0,0,0,0,0),
                intArrayOf(1,0,1,1,0,1,1,1,0,1,0,1,1,1,0,1,1,0,1,0,1),
                intArrayOf(0,1,0,0,1,0,0,1,1,0,0,0,0,1,1,0,0,1,0,1,0),
                intArrayOf(1,0,1,0,1,1,0,0,0,1,1,1,0,0,0,1,1,0,1,0,1),
                intArrayOf(0,1,0,1,0,0,1,1,0,0,1,0,1,1,0,0,1,1,0,1,0),
                intArrayOf(1,1,0,1,1,0,0,0,1,0,1,1,0,0,1,1,0,1,1,0,1),
                intArrayOf(0,0,0,0,0,0,0,0,1,1,0,0,1,0,1,0,0,0,0,0,0),
                intArrayOf(1,1,1,1,1,1,1,0,0,1,1,0,1,0,1,0,1,1,0,1,1),
                intArrayOf(1,0,0,0,0,0,1,0,1,0,0,1,0,1,0,0,0,1,1,0,0),
                intArrayOf(1,0,1,1,1,0,1,0,0,1,1,0,1,0,1,0,1,0,0,1,1),
                intArrayOf(1,0,1,1,1,0,1,0,1,0,0,1,0,1,1,1,0,1,1,0,0),
                intArrayOf(1,0,1,1,1,0,1,0,0,1,1,0,1,0,0,0,1,0,0,1,1),
                intArrayOf(1,0,0,0,0,0,1,0,1,0,0,1,0,1,1,1,0,0,1,0,1),
                intArrayOf(1,1,1,1,1,1,1,0,1,1,0,1,1,0,1,0,1,1,0,1,1)
            )

            val qrDark = Color(0xFF1B1B1B)
            for (row in 0 until numCells) {
                for (col in 0 until numCells) {
                    if (pattern[row][col] == 1) {
                        drawRect(
                            color = qrDark,
                            topLeft = Offset(col * cellSize, row * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f)
                        )
                    }
                }
            }

            // Draw center logo box (Green badge with AMS text)
            val centerBoxSize = cellSize * 5
            val centerX = (width - centerBoxSize) / 2
            val centerY = (height - centerBoxSize) / 2

            drawRect(
                color = Color.White,
                topLeft = Offset(centerX - 4, centerY - 4),
                size = Size(centerBoxSize + 8, centerBoxSize + 8)
            )

            drawRect(
                color = GreenPrimary,
                topLeft = Offset(centerX, centerY),
                size = Size(centerBoxSize, centerBoxSize)
            )
        }

        // Center overlay text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .size(60.dp)
                .background(GreenPrimary, RoundedCornerShape(8.dp))
                .border(2.dp, Color.White, RoundedCornerShape(8.dp))
        ) {
            Text(
                text = "AMS",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
            Text(
                text = "PAY",
                color = Color.Yellow,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun PaymentQrCard(
    amount: Int?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val upiId = "9621104700@paytm"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan QR",
                    tint = GreenPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ahmad Mobile Shop UPI QR",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }

            Text(
                text = "Scan with PhonePe, Google Pay, Paytm or BHIM",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            // Amount highlight badge
            if (amount != null && amount > 0) {
                Surface(
                    color = GreenPrimaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payable Amount: ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "₹$amount",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GreenPrimary
                        )
                    }
                }
            }

            // QR Code Graphic
            QrCodeCanvas(
                modifier = Modifier.size(220.dp),
                amount = amount
            )

            Spacer(modifier = Modifier.height(16.dp))

            // UPI ID box with copy button
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "UPI ID",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = upiId,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("UPI ID", upiId)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "UPI ID copied: $upiId", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            tint = GreenPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Verified",
                    tint = GreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Instant Payment Verification via WhatsApp",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
