package com.example.incucare.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.incucare.R

@Composable
fun IncuCareLogo(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Icon(
        painter = painterResource(id = R.drawable.ic_incucare_logo),
        contentDescription = "Smart Egg Incubation Logo",
        tint = Color.Unspecified,
        modifier = modifier.size(size)
    )
}
