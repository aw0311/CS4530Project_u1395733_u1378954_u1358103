package com.example.drawingapplication.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drawingapplication.room.DrawingEntity
import com.example.drawingapplication.viewmodel.MainScreenViewModel

@Composable
fun MainScreen(viewModel: MainScreenViewModel, onNewDrawing: () -> Unit, drawings: List<DrawingEntity>, onDrawingClick: (String) -> Unit = {},) {
    Column(
        modifier = Modifier
            .padding(top = 90.dp, end = 10.dp)
            .fillMaxSize()
    ) {
        Row (
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = { onNewDrawing() }) { Text("Create New Drawing") }
        }

        Text(
            text = "SAVED DRAWINGS",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
            .padding(top = 20.dp)
            .align(Alignment.CenterHorizontally)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(drawings) { drawing ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(16.dp)
                        .clickable { onDrawingClick(drawing.name) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = drawing.name,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

