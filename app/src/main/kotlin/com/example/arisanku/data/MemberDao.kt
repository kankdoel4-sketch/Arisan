package com.example.arisanku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Insert
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    @Query("SELECT * FROM members WHERE groupId = :groupId ORDER BY id ASC")
    fun getMembersByGroupId(groupId: Long): Flow<List<Member>>

    // BARU: Reset status pemenang semua anggota di grup
    @Query("UPDATE members SET isWinner = 0 WHERE groupId = :groupId")
    suspend fun resetAllWinners(groupId: Long)

    // BARU: Tambah jumlah kemenangan anggota
    @Query("UPDATE members SET winCount = winCount + 1, isWinner = 1 WHERE id = :memberId")
    suspend fun setAsWinner(memberId: Long)

    // BARU: Ambil daftar yang pernah menang
    @Query("SELECT * FROM members WHERE groupId = :groupId AND winCount > 0 ORDER BY winCount DESC")
    fun getWinnersHistory(groupId: Long): Flow<List<Member>>
}
