package com.bt.owm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.bt.owm.models.FavouriteLocation
import com.google.android.gms.maps.model.LatLng

@Composable
fun AddLocationDialog (
    latLng: LatLng,
    existingLocation: FavouriteLocation?,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, rating: Float) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember { mutableStateOf(existingLocation?.title ?: "")}
    var desc by remember { mutableStateOf(existingLocation?.description ?: "")}
    var rating by remember { mutableStateOf(existingLocation?.rating?.toString()?: "")}

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if(existingLocation==null) "Add favourite" else "Edit favourite",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(value = title, onValueChange = { title = it}, label = { Text("Title")})
                OutlinedTextField(value = desc, onValueChange = { desc = it}, label = { Text("Description")})
                OutlinedTextField(value = rating, onValueChange = { rating = it}, label = { Text("Rating")})

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    if(existingLocation != null) {
                        Button(
                            onClick = onDelete,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text("Delete")
                        }
                    }

                    Button(onClick = onDismiss,
                        modifier = Modifier.padding(end = 8.dp)) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}