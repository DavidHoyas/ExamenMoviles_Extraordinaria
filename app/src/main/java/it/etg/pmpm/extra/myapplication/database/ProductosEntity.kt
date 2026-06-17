package it.etg.pmpm.extra.myapplication.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductosEntity(@PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val data: String
)
