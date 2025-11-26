package com.example.proyecto.data.cache

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update


@Dao
interface CachedUserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUser(user: CachedUserEntity)

    @Query("SELECT * FROM cached_user_profile WHERE username = :username LIMIT 1")
    fun getUserByUsername(username: String?): CachedUserEntity?

    @Query("SELECT * FROM cached_user_profile WHERE username = :username LIMIT 1")
    fun getUserByUsernameLiveData(username: String): LiveData<CachedUserEntity?>

    @Query("SELECT * FROM cached_user_profile WHERE uid = :uid LIMIT 1")
    fun getUserByUid(uid: String): CachedUserEntity?

    @Update
    fun updateUser(user: CachedUserEntity): Int

    @Query("DELETE FROM cached_user_profile WHERE username = :username")
    fun deleteUserByUsername(username: String?)

    @Query("DELETE FROM cached_user_profile")
    fun clearCache()

    @Query("SELECT * FROM cached_user_profile WHERE username = :username LIMIT 1")
    fun getCachedUserByUsername(username: String?): CachedUserEntity?
}