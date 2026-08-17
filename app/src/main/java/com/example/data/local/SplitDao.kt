package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction as RoomTransaction
import com.example.data.model.GroupMember
import com.example.data.model.MemberPaymentStatus
import com.example.data.model.SplitGroup
import com.example.data.model.SplitStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitDao {
    @Query("SELECT * FROM split_groups ORDER BY createdTimestamp DESC")
    fun getAllGroups(): Flow<List<SplitGroup>>

    @Query("SELECT * FROM split_groups WHERE id = :groupId LIMIT 1")
    suspend fun getGroupById(groupId: String): SplitGroup?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: SplitGroup)

    @Query("UPDATE split_groups SET status = :status WHERE id = :groupId")
    suspend fun updateGroupStatus(groupId: String, status: SplitStatus)

    @Query("SELECT * FROM group_members WHERE groupId = :groupId")
    fun getMembersForGroup(groupId: String): Flow<List<GroupMember>>

    @Query("SELECT * FROM group_members WHERE groupId = :groupId")
    suspend fun getMembersForGroupOnce(groupId: String): List<GroupMember>

    @Query("SELECT * FROM group_members")
    fun getAllMembers(): Flow<List<GroupMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: GroupMember)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<GroupMember>)

    @Query("UPDATE group_members SET paymentStatus = :status, paidTimestamp = :timestamp WHERE id = :memberId")
    suspend fun updateMemberPaymentStatus(memberId: String, status: MemberPaymentStatus, timestamp: Long?)

    @Query("UPDATE group_members SET remindersSent = remindersSent + 1 WHERE id = :memberId")
    suspend fun incrementReminder(memberId: String)

    @Query("DELETE FROM split_groups")
    suspend fun clearGroups()

    @Query("DELETE FROM group_members")
    suspend fun clearMembers()
}
