package com.example.forminput

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forminput.ui.theme.FormInputTheme

data class Mahasiswa(
    val id: Int,
    val nim: String,
    val nama: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FormInputTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Surface(color = Color(0xFF212121)) {
                            Text(
                                text = "UPH 24SI3",
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .statusBarsPadding(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                ) { innerPadding ->
                    FormScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun FormScreen(modifier: Modifier = Modifier) {
    var nim by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var isAscending by remember { mutableStateOf(true) }
    
    val mahasiswaList = remember { mutableStateListOf<Mahasiswa>() }
    var nextId by remember { mutableIntStateOf(1) }
    var selectedMahasiswa by remember { mutableStateOf<Mahasiswa?>(null) }

    val filteredList = mahasiswaList
        .filter { it.nama.contains(searchQuery, ignoreCase = true) || it.nim.contains(searchQuery) }
        .let { if (isAscending) it.sortedBy { m -> m.nama } else it.sortedByDescending { m -> m.nama } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form Input Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE1BEE7), RoundedCornerShape(8.dp))
                .background(Color(0xFFF3E5F5), RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = if (selectedMahasiswa == null) "Form Input Mahasiswa (Tambah Baru)" else "Form Input Mahasiswa (Update)",
                    color = Color(0xFF6A1B9A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = nim,
                    onValueChange = { 
                        nim = it
                        val existing = mahasiswaList.find { m -> m.nim == it }
                        if (existing != null) {
                            selectedMahasiswa = existing
                            nama = existing.nama
                        } else {
                            selectedMahasiswa = null
                        }
                    },
                    placeholder = { Text("Masukkan NIM (contoh: 0308122001)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent
                    )
                )
                TextField(
                    value = nama,
                    onValueChange = { 
                        nama = it 
                        // "keupdate sendiri" logic
                        selectedMahasiswa?.let { selected ->
                            val index = mahasiswaList.indexOfFirst { it.id == selected.id }
                            if (index != -1) {
                                mahasiswaList[index] = selected.copy(nama = it, nim = nim)
                            }
                        }
                    },
                    placeholder = { Text("Masukkan Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (nim.isNotBlank() && nama.isNotBlank() && selectedMahasiswa == null) {
                                mahasiswaList.add(Mahasiswa(nextId++, nim, nama))
                                nim = ""
                                nama = ""
                            }
                        },
                        enabled = selectedMahasiswa == null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0), contentColor = Color.Black)
                    ) {
                        Text("TAMBAH")
                    }
                    Button(
                        onClick = {
                            selectedMahasiswa?.let { selected ->
                                val index = mahasiswaList.indexOfFirst { it.id == selected.id }
                                if (index != -1) {
                                    mahasiswaList[index] = selected.copy(nim = nim, nama = nama)
                                    selectedMahasiswa = null
                                    nim = ""
                                    nama = ""
                                }
                            }
                        },
                        enabled = selectedMahasiswa != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE0E0E0), 
                            contentColor = Color.Black,
                            disabledContainerColor = Color(0xFFEEEEEE),
                            disabledContentColor = Color.LightGray
                        )
                    ) {
                        Text("UPDATE")
                    }
                    Button(
                        onClick = {
                            selectedMahasiswa?.let { selected ->
                                mahasiswaList.removeIf { it.id == selected.id }
                                selectedMahasiswa = null
                                nim = ""
                                nama = ""
                            }
                        },
                        enabled = selectedMahasiswa != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE0E0E0), 
                            contentColor = Color.Black,
                            disabledContainerColor = Color(0xFFEEEEEE),
                            disabledContentColor = Color.LightGray
                        )
                    ) {
                        Text("HAPUS")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search and Sort
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama atau NIM...") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { isAscending = !isAscending },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0), contentColor = Color.Black)
            ) {
                Text("SORT: ${if (isAscending) "ASC" else "DESC"}")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Daftar Mahasiswa (List)", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredList) { m ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedMahasiswa = m
                            nim = m.nim
                            nama = m.nama
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                    border = BorderStroke(1.dp, Color(0xFF90CAF9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = m.nama, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0), fontSize = 18.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "NIM: ${m.nim}", color = Color.Gray, fontSize = 14.sp)
                            Box(modifier = Modifier.padding(horizontal = 8.dp).width(1.dp).height(14.dp).background(Color.LightGray))
                            Text(text = "ID: ${m.id}", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { /* Kembali ke menu utama */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0), contentColor = Color.Black)
        ) {
            Text("KEMBALI KE MENU UTAMA")
        }
    }
}
