package com.example.arisanku.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "members",
    foreignKeys = [ForeignKey(
        entity = Group::class,
        parentColumns = ["id"],
        childColumns = ["groupId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val name: String,
    val whatsapp: String,
    val isPaid: Boolean = false,
    val isWinner: Boolean = false, // BARU: penanda sedang menang
    val winCount: Int = 0 // BARU: berapa kali menang
)
