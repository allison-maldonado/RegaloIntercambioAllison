package mx.edu.utez.regalodeallison.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EtiquetaRegaloModal(
    de: String,
    para: String,
    onAceptar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        containerColor = Color(0xFFFFFFFF),
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "¡Tienes un regalo!",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B33B6)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFFEB3B), RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "De: $de",
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = Color.Black
                )
                HorizontalDivider(color = Color(0xFFFF5722))
                Text(
                    text = "Para: $para",
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Instrucciones: Agita tu teléfono sin detenerte durante 10 segundos para romper la envoltura. ¡Si te detienes, perderás progreso!",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAceptar,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF09165E))
            ) {
                Text("¡Intentar abrir!", color = Color.White)
            }
        }
    )
}