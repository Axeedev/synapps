package com.example.synapps.presentation.screens.fragments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.synapps.R

@Composable
fun LostConnectionScreen(
    modifier: Modifier = Modifier,
    mainText: String = "Потеряно соединение с интернетом",
    secondText: String = "Возможно включен VPN. Выключите его и повторите попытку",
    iconId: Int = R.drawable.ic_lost_connection,
    button1Text: String = "Повторить",
    button2Text: String? = null

) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.size(136.dp))
        Text(
            modifier = Modifier.padding(16.dp),
            text = mainText,
            lineHeight = 32.sp,
            fontSize = 27.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 64.dp),
            fontSize = 14.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            text = secondText,
            color = Color(0xFF949494)
        )
        Icon(
            painter = painterResource(iconId),
            tint = Color(0xffD3D3D3),
            contentDescription = "lost connection"
        )

        Spacer(Modifier.size(104.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary),
            onClick = {}
        ) {
            Text(
                text = button1Text,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        button2Text?.let {
            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary),
                onClick = {}
            ) {
                Text(
                    text = it,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }


}