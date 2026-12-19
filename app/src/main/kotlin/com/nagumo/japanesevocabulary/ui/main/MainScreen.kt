
package com.nagumo.japanesevocabulary.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101A35)
private val CardNavy = Color(0xFF1C2948)
private val Pink = Color(0xFFFF91B8)
private val SoftWhite = Color(0xFFF5F5FA)
private val Muted = Color(0xFFABB5CC)

@Composable
fun MainScreen(
    onItemClick: (androidx.navigation3.runtime.NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    var isKnown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "TODAY'S JAPANESE",
            color = Pink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Vocabulary card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardNavy, RoundedCornerShape(28.dp))
                .padding(22.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Temporary mascot
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(
                            Color(0xFF344466),
                            RoundedCornerShape(22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🌊", fontSize = 42.sp)
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "海",
                        color = SoftWhite,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "うみ",
                        color = Pink,
                        fontSize = 22.sp
                    )

                    Text(
                        text = "Umi",
                        color = Muted,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "OCEAN · SEA",
                color = Muted,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp
            )

            Text(
                text = "Sea",
                color = SoftWhite,
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider(color = Color(0xFF3A4661))

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("NEXT WORD IN", color = Muted, fontSize = 10.sp)
                    Text("30:00", color = SoftWhite, fontSize = 22.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("REVIEW", color = Muted, fontSize = 10.sp)
                    Text("12", color = SoftWhite, fontSize = 20.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("DUE", color = Muted, fontSize = 10.sp)
                    Text("5", color = Pink, fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { isKnown = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Pink,
                        contentColor = Navy
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Again", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { isKnown = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9AE6C0),
                        contentColor = Navy
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Known", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
